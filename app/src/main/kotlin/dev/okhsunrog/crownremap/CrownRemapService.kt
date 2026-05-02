package dev.okhsunrog.crownremap

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.getSystemService
import kotlinx.coroutines.*
import rikka.shizuku.Shizuku

class CrownRemapService : AccessibilityService() {

    private companion object {
        const val TAG = "CrownRemapService"
        const val TARGET_PKG = "com.yandex.bank"
        const val TARGET_CLS = "com.yb.presentation.MainActivity"
        val PATTERN = Regex("powerPress.*count=2")
    }

    private var watcher: Job? = null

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

        startWatcher()
    }

    private fun startWatcher() {
        Log.i(TAG, "starting Shizuku logcat watcher")
        watcher = GlobalScope.launch(Dispatchers.IO) {
            try {
                val newProcess = Shizuku::class.java.getDeclaredMethod(
                    "newProcess",
                    Array<String>::class.java,
                    Array<String>::class.java,
                    String::class.java
                ).apply { isAccessible = true }
                val proc = newProcess.invoke(
                    null,
                    arrayOf("logcat", "-T", "1", "-b", "system"),
                    null,
                    null
                ) as Process
                proc.inputStream.bufferedReader().use { reader ->
                    reader.lineSequence().forEach { line ->
                        if (PATTERN.containsMatchIn(line)) {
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
        runBlocking { watcher?.cancelAndJoin() }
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
