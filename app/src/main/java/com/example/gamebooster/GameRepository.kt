package com.example.gamebooster

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable

data class GameApp(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isGameCategory: Boolean
)

class GameRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("boost", Context.MODE_PRIVATE)

    /** Apps con launcher; las de categoría "juego" salen primero. */
    fun loadApps(): List<GameApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { it.activityInfo.applicationInfo }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .map {
                GameApp(
                    packageName = it.packageName,
                    label = it.loadLabel(pm).toString(),
                    icon = it.loadIcon(pm),
                    isGameCategory = it.category == ApplicationInfo.CATEGORY_GAME
                )
            }
            .sortedWith(compareByDescending<GameApp> { it.isGameCategory }.thenBy { it.label.lowercase() })
    }

    fun boostedPackages(): Set<String> = prefs.getStringSet("games", emptySet()) ?: emptySet()

    fun setBoosted(pkg: String, enabled: Boolean) {
        val set = boostedPackages().toMutableSet()
        if (enabled) set.add(pkg) else set.remove(pkg)
        prefs.edit().putStringSet("games", set).apply()
    }

    fun launch(pkg: String) {
        context.packageManager.getLaunchIntentForPackage(pkg)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
        }
    }
}
