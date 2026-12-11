package com.example.gamebooster

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

class DndController(private val context: Context) {

    private val nm = context.getSystemService(NotificationManager::class.java)
    private val prefs = context.getSharedPreferences("boost", Context.MODE_PRIVATE)

    fun hasAccess() = nm.isNotificationPolicyAccessGranted

    fun settingsIntent() = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Activa solo alarmas/prioridad y guarda el filtro anterior para restaurarlo. */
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
