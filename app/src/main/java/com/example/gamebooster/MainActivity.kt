package com.example.gamebooster

import android.Manifest
import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var repo: GameRepository
    private lateinit var dnd: DndController
    private lateinit var btnDnd: Button
    private lateinit var btnUsage: Button
    private lateinit var btnStart: Button

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = GameRepository(this)
        dnd = DndController(this)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(16), dp(16), dp(16), dp(16))

        val title = TextView(this)
        title.text = "Game Booster"
        title.textSize = 22f
        root.addView(title)

        btnDnd = Button(this)
        btnDnd.text = "1. Permitir control de No molestar"
        btnDnd.setOnClickListener { startActivity(dnd.settingsIntent()) }
        root.addView(btnDnd)

        btnUsage = Button(this)
        btnUsage.text = "2. Permitir acceso de uso"
        btnUsage.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
        root.addView(btnUsage)

        btnStart = Button(this)
        btnStart.text = "Activar modo juego automático"
        btnStart.setOnClickListener {
            startForegroundService(Intent(this, GameBoostService::class.java))
        }
        root.addView(btnStart)

        val btnStop = Button(this)
        btnStop.text = "Desactivar"
        btnStop.setOnClickListener {
            stopService(Intent(this, GameBoostService::class.java))
        }
        root.addView(btnStop)

        val hint = TextView(this)
        hint.text = "Marca con el interruptor tus juegos. Toca uno para abrirlo."
        hint.setPadding(0, dp(12), 0, dp(4))
        root.addView(hint)

        val list = ListView(this)
        list.adapter = AppAdapter(repo.loadApps())
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        val dndOk = dnd.hasAccess()
        val usageOk = hasUsageAccess()
        btnDnd.visibility = if (dndOk) View.GONE else View.VISIBLE
        btnUsage.visibility = if (usageOk) View.GONE else View.VISIBLE
        btnStart.isEnabled = dndOk && usageOk
    }

    private fun hasUsageAccess(): Boolean {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun buildRow(): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(8), 0, dp(8))

        val icon = ImageView(this)
        icon.layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))

        val label = TextView(this)
        label.textSize = 16f
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        lp.leftMargin = dp(12)
        label.layoutParams = lp

        val sw = Switch(this)

        row.addView(icon)
        row.addView(label)
        row.addView(sw)
        return row
    }

    private inner class AppAdapter(private val apps: List<GameApp>) : BaseAdapter() {
        override fun getCount(): Int = apps.size
        override fun getItem(position: Int): Any = apps[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val app = apps[position]
            val row = (convertView as? LinearLayout) ?: buildRow()
            val icon = row.getChildAt(0) as ImageView
            val label = row.getChildAt(1) as TextView
            val sw = row.getChildAt(2) as Switch

            icon.setImageDrawable(app.icon)
            label.text = app.label
            sw.setOnCheckedChangeListener(null)
            sw.isChecked = repo.boostedPackages().contains(app.packageName)
            sw.setOnCheckedChangeListener { _, checked ->
                repo.setBoosted(app.packageName, checked)
            }
            row.setOnClickListener { repo.launch(app.packageName) }
            return row
        }
    }
}
