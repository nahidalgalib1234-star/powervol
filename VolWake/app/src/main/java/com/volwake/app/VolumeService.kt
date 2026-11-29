package com.volwake.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var upDown = false
    private var downDown = false
    private var lastPressTime = 0L
    private val lockRunnable = Runnable {
        if (upDown && downDown) performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) return false

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val prefs = getSharedPreferences("p", MODE_PRIVATE)

        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            if (!pm.isInteractive) {
                // Screen off: wake korbo
                val single = prefs.getBoolean("single", false)
                val now = System.currentTimeMillis()
                if (single || now - lastPressTime < 700) {
                    wakeScreen(pm)
                    lastPressTime = 0
                } else {
                    lastPressTime = now
                }
            } else {
                // Screen on: Up+Down ekshathe 1 sec chepe rakhle lock
                if (code == KeyEvent.KEYCODE_VOLUME_UP) upDown = true else downDown = true
                if (upDown && downDown) handler.postDelayed(lockRunnable, 1000)
            }
        } else if (event.action == KeyEvent.ACTION_UP) {
            if (code == KeyEvent.KEYCODE_VOLUME_UP) upDown = false else downDown = false
            handler.removeCallbacks(lockRunnable)
        }
        // false = key pass hobe, tai volume normal-i kaj korbe
        return false
    }

    @Suppress("DEPRECATION")
    private fun wakeScreen(pm: PowerManager) {
        val wl = pm.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                PowerManager.ACQUIRE_CAUSES_WAKEUP or
                PowerManager.ON_AFTER_RELEASE,
            "volwake:wake"
        )
        wl.acquire(5000)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
