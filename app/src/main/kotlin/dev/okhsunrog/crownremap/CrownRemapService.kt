package dev.okhsunrog.crownremap

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.getSystemService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

class CrownRemapService : AccessibilityService() {

    companion object {
        const val TAG = "CrownRemapService"
        const val PATTERN = "powerPress.*count=2"
        const val TARGET_PKG = "com.yandex.bank"
        const val TARGET_CLS = "com.yb.presentation.MainActivity"
        const val PREFS = "crownremap"
        const val PREF_LOW_LATENCY = "low_latency"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "service connected")

        if (!Shizuku.pingBinder()) {
            Log.w(TAG, "Shizuku service not running — start it via adb")
            return
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Shizuku permission not granted — grant via MainActivity")
            return
        }

        scope.coroutineContext.cancelChildren()
        startWatcher()
    }

    private fun startWatcher() {
        val lowLatency = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(PREF_LOW_LATENCY, false)
        val args = if (lowLatency) {
            arrayOf("logcat", "-T", "1", "-b", "system")
        } else {
            arrayOf("logcat", "-T", "1", "-b", "system", "-e", PATTERN)
        }
        val regex = Regex(PATTERN)
        Log.i(TAG, "starting Shizuku logcat watcher (lowLatency=$lowLatency)")

        scope.launch {
            try {
                val newProcess = Shizuku::class.java.getDeclaredMethod(
                    "newProcess",
                    Array<String>::class.java,
                    Array<String>::class.java,
                    String::class.java
                ).apply { isAccessible = true }
                val proc = newProcess.invoke(null, args, null, null) as Process
                proc.inputStream.bufferedReader().use { reader ->
                    reader.lineSequence().forEach { line ->
                        if (regex.containsMatchIn(line)) {
                            Log.d(TAG, "match: $line")
                            launchTarget()
                        }
                    }
                }
            } catch (t: Throwable) {
                Log.e(TAG, "logcat watcher failed", t)
            }
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        scope.cancel()
        Log.i(TAG, "service disconnected")
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {}
    override fun onInterrupt() {}

    private fun launchTarget() {
        getSystemService<Vibrator>()?.vibrate(
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
        )
        try {
            val intent = Intent().apply {
                component = ComponentName(TARGET_PKG, TARGET_CLS)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        } catch (t: Throwable) {
            Log.w(TAG, "failed to launch target", t)
        }
    }
}
