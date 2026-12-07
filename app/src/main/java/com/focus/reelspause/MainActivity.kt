package com.focus.reelspause

import android.app.Activity
import android.app.AlertDialog
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var blockSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(245, 247, 244)
        window.navigationBarColor = Color.rgb(245, 247, 244)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
    }

    private fun render() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(Color.rgb(245, 247, 244))
        }
        val scroll = ScrollView(this).apply { addView(page) }
        page.addView(label("FOCUS, ON YOUR TERMS", 13, Color.rgb(23, 125, 114), true))
        page.addView(label("Reels Pause", 34, Color.rgb(27, 43, 40), true).withTop(10))
        page.addView(label("Keep Instagram for messages and friends. Put a pause between you and the Reels scroll.", 17, Color.rgb(81, 98, 92), false).withTop(10))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(Color.WHITE)
        }.withTop(28)
        card.addView(label("How it works", 20, Color.rgb(27, 43, 40), true))
        card.addView(label("When Instagram shows a Reels screen, Reels Pause covers it with a reminder. Tap “Back to Instagram” to return to your previous screen.", 15, Color.rgb(81, 98, 92), false).withTop(8))
        card.addView(label("It reads visible screen labels on your phone to recognize Reels. It does not record, store, or send screen content.", 14, Color.rgb(81, 98, 92), false).withTop(12))
        page.addView(card)

        status = label("Checking blocker status…", 15, Color.rgb(27, 43, 40), true).withTop(24)
        page.addView(status)
        blockSwitch = Switch(this).apply {
            text = "Block Reels"
            textSize = 17f
            setTextColor(Color.rgb(27, 43, 40))
            setPadding(0, dp(12), 0, dp(12))
            setOnCheckedChangeListener { _, checked ->
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                    .putBoolean(PREF_BLOCK_REELS, checked).apply()
                updateStatus()
            }
        }.withTop(8)
        page.addView(blockSwitch)
        page.addView(label("Turn this off whenever you want to use Reels. Turn it back on here to resume blocking. Android Accessibility access must remain enabled for blocking to work.", 14, Color.rgb(81, 98, 92), false).withTop(2))
        page.addView(actionButton("Enable Reels blocker") {
            AlertDialog.Builder(this)
                .setTitle("Allow Reels Pause to recognize Reels?")
                .setMessage("Android Accessibility access lets Reels Pause inspect visible labels in Instagram so it can recognize the Reels screen and cover it with a reminder. Screen content stays on this phone and is never saved or sent. You can turn access off in Android Settings any time.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue to settings") { _, _ ->
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .show()
        }.withTop(12))
        page.addView(label("In Accessibility settings, open “Reels Pause blocker” and switch it on. Android will show a system confirmation before enabling screen access.", 14, Color.rgb(81, 98, 92), false).withTop(10))
        page.addView(label("This is an early version. Instagram changes its screens often, so Reels detection may need updates. The blocker only works while Instagram’s official app is installed.", 13, Color.rgb(111, 125, 119), false).withTop(22))
        setContentView(scroll)
        updateStatus()
    }

    private fun updateStatus() {
        val active = isServiceEnabled(this, ReelsGuardService::class.java)
        val blocking = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getBoolean(PREF_BLOCK_REELS, true)
        blockSwitch.isChecked = blocking
        blockSwitch.isEnabled = active
        status.text = when {
            !active -> "○  Accessibility access is off"
            blocking -> "●  Reels blocking is on"
            else -> "○  Reels blocking is paused"
        }
        status.setTextColor(if (active && blocking) Color.rgb(23, 125, 114) else Color.rgb(145, 101, 48))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setLineSpacing(dp(3).toFloat(), 1f)
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 16f
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(23, 125, 114))
        setOnClickListener { action() }
    }

    private fun <T : View> T.withTop(value: Int): T {
        val params = layoutParams as? LinearLayout.LayoutParams ?: LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(value)
        layoutParams = params
        return this
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val PREFS_NAME = "reels_pause_settings"
        const val PREF_BLOCK_REELS = "block_reels"

        fun isServiceEnabled(context: Context, service: Class<out AccessibilityService>): Boolean {
            val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).any { info ->
                info.resolveInfo.serviceInfo.let { it.packageName == context.packageName && it.name == service.name }
            }
        }
    }
}
