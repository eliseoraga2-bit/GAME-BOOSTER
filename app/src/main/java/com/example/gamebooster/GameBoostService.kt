package com.example.gamebooster

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class GameBoostService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var repo: GameRepository
    private lateinit var dnd: DndController
    private var lastForeground: String? = null

    private val poll = object : Runnable {
        override fun run() {
            checkForeground()
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        repo = GameRepository(this)
        dnd = DndController(this)
        startForegroundCompat()
        handler.post(poll)
    }

    private fun checkForeground() {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 10_000, now)
        val e = UsageEvents.Event()
        var current = lastForeground
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) current = e.packageName
        }
        if (current == lastForeground) return
        lastForeground = current
        if (current != null && current in repo.boostedPackages()) dnd.enable() else dnd.restore()
    }

    private fun startForegroundCompat() {
        val channelId = "boost"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Game Booster", NotificationManager.IMPORTANCE_LOW)
        )
        val notif = Notification.Builder(this, channelId)
            .setContentTitle("Game Booster activo")
            .setContentText("Vigilando tus juegos")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notif)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(poll)
        dnd.restore()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
