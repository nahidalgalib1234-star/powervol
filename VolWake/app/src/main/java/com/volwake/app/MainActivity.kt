package com.volwake.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("p", MODE_PRIVATE)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }
        fun tv(t: String) = TextView(this).apply { text = t; textSize = 16f; setPadding(0, pad / 2, 0, pad / 2) }
        fun btn(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() } }

        root.addView(tv("Vol Wake\n\nScreen off thakle Volume button 2 bar chaple screen on hobe.\nScreen on thakle Volume Up + Down 1 second chepe rakhle screen lock hobe.\n\nSetup (ordhe ordhe korun):"))
        root.addView(btn("1. Accessibility on korun") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(btn("2. Battery unrestricted korun") {
            try {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:$packageName")))
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        })
        root.addView(btn("3. App info (Auto-launch + Battery > Allow background)") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })
        val sw = Switch(this).apply {
            text = "1 bar chaple-i screen on (pocket-e vul hote pare)"
            isChecked = prefs.getBoolean("single", false)
            setOnCheckedChangeListener { _, c -> prefs.edit().putBoolean("single", c).apply() }
        }
        root.addView(sw, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(tv("Tip: Recent apps e Vol Wake ke lock (pin) kore rakhun, tahole system kill korbe na."))
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
