package com.example.gamebooster

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

class DndController(context: Context) {

    private val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val prefs = context.getSharedPreferences("boost", Context.MODE_PRIVATE)

    fun hasAccess(): Boolean = nm.isNotificationPolicyAccessGranted

    fun settingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    }

    fun enable() {
        if (!hasAccess() || prefs.contains("prev_filter")) return
        prefs.edit().putInt("prev_filter", nm.currentInterruptionFilter).apply()
        nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS)
    }

    fun restore() {
        if (!hasAccess() || !prefs.contains("prev_filter")) return
        val prev = prefs.getInt("prev_filter", NotificationManager.INTERRUPTION_FILTER_ALL)
        nm.setInterruptionFilter(prev)
        prefs.edit().remove("prev_filter").apply()
    }
}
