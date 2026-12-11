package com.example.gamebooster

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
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
        startAsForeground()
        handler.post(poll)
    }

    private fun checkForeground() {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 10000, now)
        val event = UsageEvents.Event()
        var current = lastForeground
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                current = event.packageName
            }
        }
        if (current == lastForeground) return
        lastForeground = current
        if (current != null && repo.boostedPackages().contains(current)) {
            dnd.enable()
        } else {
            dnd.restore()
        }
    }

    private fun startAsForeground() {
        val channelId = "boost"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Game Booster", NotificationManager.IMPORTANCE_LOW)
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Game Booster activo")
            .setContentText("Vigilando tus juegos")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notification)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(poll)
        dnd.restore()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
