package com.focus.reelspause

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.content.SharedPreferences
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.ArrayDeque

class ReelsGuardService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var blockerView: LinearLayout? = null
    private var suppressUntil = 0L
    private val settingsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == MainActivity.PREF_BLOCK_REELS && !isBlockingEnabled()) hideBlocker()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
            .registerOnSharedPreferenceChangeListener(settingsListener)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isBlockingEnabled()) {
            hideBlocker()
            return
        }
        if (event == null || event.packageName?.toString() != INSTAGRAM_PACKAGE) {
            hideBlocker()
            return
        }
        val root = rootInActiveWindow ?: return
        if (isReelsScreen(root)) {
            if (SystemClock.elapsedRealtime() >= suppressUntil) showBlocker()
        } else {
            suppressUntil = 0L
            hideBlocker()
        }
    }

    private fun isReelsScreen(root: AccessibilityNodeInfo): Boolean {
        var hasSelectedReelsTab = false
        var hasViewerResource = false
        var hasViewerAction = false
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var inspected = 0
        while (queue.isNotEmpty() && inspected < MAX_NODES) {
            val node = queue.removeFirst()
            inspected++
            val text = listOfNotNull(node.text?.toString(), node.contentDescription?.toString()).joinToString(" ").lowercase()
            val resource = node.viewIdResourceName.orEmpty().lowercase()
            if ((text == "reels" || text.contains("reels tab")) && node.isSelected) hasSelectedReelsTab = true
            if (resource.contains("clips_viewer") || resource.contains("reel_viewer")) hasViewerResource = true
            if (text.contains("like") || text.contains("comment") || text.contains("share") || text.contains("audio") || text.contains("follow")) hasViewerAction = true
            for (index in 0 until node.childCount) node.getChild(index)?.let(queue::add)
        }
        return (hasSelectedReelsTab || hasViewerResource) && hasViewerAction
    }

    private fun showBlocker() {
        if (blockerView != null) return
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(36), dp(32), dp(32))
            setBackgroundColor(Color.rgb(245, 247, 244))
        }
        card.addView(TextView(this).apply {
            text = "Take a breath.\nYou came here for a reason."
            textSize = 26f
            setTextColor(Color.rgb(27, 43, 40))
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            setLineSpacing(dp(5).toFloat(), 1f)
        })
        card.addView(TextView(this).apply {
            text = "Reels are paused. Go back to the part of Instagram you meant to use."
            textSize = 16f
            setTextColor(Color.rgb(81, 98, 92))
            gravity = Gravity.CENTER
            setLineSpacing(dp(4).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) }
        })
        card.addView(Button(this).apply {
            text = "Back to Instagram"
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(23, 125, 114))
            setOnClickListener {
                suppressUntil = SystemClock.elapsedRealtime() + RETURN_GRACE_MS
                hideBlocker()
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(22) }
        })
        val params = WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START }
        try {
            windowManager?.addView(card, params)
            blockerView = card
        } catch (_: WindowManager.BadTokenException) {
            blockerView = null
        }
    }

    private fun hideBlocker() {
        blockerView?.let { view ->
            try { windowManager?.removeView(view) } catch (_: IllegalArgumentException) { }
        }
        blockerView = null
    }

    override fun onInterrupt() = hideBlocker()

    override fun onDestroy() {
        getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
            .unregisterOnSharedPreferenceChangeListener(settingsListener)
        hideBlocker()
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun isBlockingEnabled(): Boolean = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
        .getBoolean(MainActivity.PREF_BLOCK_REELS, true)

    companion object {
        private const val INSTAGRAM_PACKAGE = "com.instagram.android"
        private const val MAX_NODES = 350
        private const val RETURN_GRACE_MS = 2_000L
    }
}
