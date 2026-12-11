package com.example.gamebooster

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable

data class GameApp(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isGame: Boolean
)

class GameRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("boost", Context.MODE_PRIVATE)

    fun loadApps(): List<GameApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val result = ArrayList<GameApp>()
        val seen = HashSet<String>()
        for (resolve in pm.queryIntentActivities(intent, 0)) {
            val info = resolve.activityInfo.applicationInfo
            if (info.packageName == context.packageName) continue
            if (!seen.add(info.packageName)) continue
            result.add(
                GameApp(
                    info.packageName,
                    info.loadLabel(pm).toString(),
                    info.loadIcon(pm),
                    info.category == ApplicationInfo.CATEGORY_GAME
                )
            )
        }
        return result.sortedWith(
            compareByDescending<GameApp> { it.isGame }.thenBy { it.label.lowercase() }
        )
    }

    fun boostedPackages(): Set<String> {
        return prefs.getStringSet("games", emptySet()) ?: emptySet()
    }

    fun setBoosted(pkg: String, enabled: Boolean) {
        val set = HashSet(boostedPackages())
        if (enabled) set.add(pkg) else set.remove(pkg)
        prefs.edit().putStringSet("games", set).apply()
    }

    fun launch(pkg: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
