package dev.okhsunrog.crownremap

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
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
        root.addView(TextView(this).apply {
            text = "Enable accessibility service to activate"
            textSize = 11f
        })
        root.addView(Button(this).apply {
            text = "Open Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })
        setContentView(root)
    }
}
