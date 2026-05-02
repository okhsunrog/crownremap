package dev.okhsunrog.crownremap

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import rikka.shizuku.Shizuku

class MainActivity : Activity() {

    private companion object {
        const val SHIZUKU_REQUEST = 1
    }

    private lateinit var status: TextView

    private val permListener = Shizuku.OnRequestPermissionResultListener { _, _ ->
        refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            gravity = android.view.Gravity.CENTER
        }
        root.addView(TextView(this).apply {
            text = "Crown Remap"
            textSize = 16f
        })
        status = TextView(this).apply { textSize = 10f }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Grant Shizuku"
            setOnClickListener {
                if (Shizuku.pingBinder() &&
                    Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED
                ) {
                    Shizuku.requestPermission(SHIZUKU_REQUEST)
                }
            }
        })
        root.addView(Button(this).apply {
            text = "Open Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })
        val prefs = getSharedPreferences(
            CrownRemapService.PREFS, Context.MODE_PRIVATE
        )
        root.addView(Switch(this).apply {
            text = "Low-latency match"
            textSize = 10f
            isChecked = prefs.getBoolean(CrownRemapService.PREF_LOW_LATENCY, false)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(CrownRemapService.PREF_LOW_LATENCY, checked).apply()
            }
        })
        root.addView(TextView(this).apply {
            text = "On: ~5ms reaction, more battery use.\n" +
                   "Off: ~500ms (still fits NFC tap window).\n" +
                   "Toggle accessibility off/on after change."
            textSize = 9f
        })
        setContentView(root)

        Shizuku.addRequestPermissionResultListener(permListener)
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(permListener)
    }

    private fun refreshStatus() {
        val running = try { Shizuku.pingBinder() } catch (_: Throwable) { false }
        val granted = running && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        status.text = "Shizuku: ${if (running) "running" else "off"}, " +
                      "perm: ${if (granted) "granted" else "no"}"
    }
}
