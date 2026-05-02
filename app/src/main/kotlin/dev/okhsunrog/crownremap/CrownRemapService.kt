package dev.okhsunrog.crownremap

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Intent
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.getSystemService

class CrownRemapService : AccessibilityService() {

    private companion object {
        const val TAG = "CrownRemapService"
        const val SOURCE_PKG = "com.google.android.apps.walletnfcrel"
        const val SOURCE_CLS = "com.google.commerce.tapandpay.wear.cardlist.WalletThemedWearCardListActivity"
        const val TARGET_PKG = "com.yandex.bank"
        const val TARGET_CLS = "com.yb.presentation.MainActivity"
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()
        val cls = event.className?.toString()
        if (pkg == SOURCE_PKG && cls == SOURCE_CLS) {
            Log.d(TAG, "match: $pkg/$cls")
            launchTarget()
        }
    }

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
