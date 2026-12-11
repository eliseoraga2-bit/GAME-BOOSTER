package com.example.gamebooster

import android.app.AppOpsManager
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect

class MainActivity : ComponentActivity() {

    private lateinit var repo: GameRepository
    private lateinit var dnd: DndController

    private fun hasUsageAccess(): Boolean {
        val ops = getSystemService(AppOpsManager::class.java)
        return ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName
        ) == AppOpsManager.MODE_ALLOWED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = GameRepository(this)
        dnd = DndController(this)
        val apps = repo.loadApps()

        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    var dndOk by remember { mutableStateOf(dnd.hasAccess()) }
                    var usageOk by remember { mutableStateOf(hasUsageAccess()) }
                    var boosted by remember { mutableStateOf(repo.boostedPackages()) }

                    LifecycleResumeEffect(Unit) {
                        dndOk = dnd.hasAccess(); usageOk = hasUsageAccess()
                        onPauseOrDispose {}
                    }

                    Column(Modifier.padding(16.dp).statusBarsPadding()) {
                        Text("Game Booster", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))

                        if (!dndOk) OutlinedButton(onClick = { startActivity(dnd.settingsIntent()) }) {
                            Text("1. Permitir control de No molestar")
                        }
                        if (!usageOk) OutlinedButton(onClick = {
                            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }) { Text("2. Permitir acceso de uso") }

                        Button(
                            enabled = dndOk && usageOk,
                            onClick = {
                                startForegroundService(Intent(this@MainActivity, GameBoostService::class.java))
                            }
                        ) { Text("Activar modo juego automático") }
                        TextButton(onClick = {
                            stopService(Intent(this@MainActivity, GameBoostService::class.java))
                        }) { Text("Desactivar") }

                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        Text("Marca los juegos con el interruptor", style = MaterialTheme.typography.labelLarge)

                        LazyColumn {
                            items(apps, key = { it.packageName }) { app ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .clickable { repo.launch(app.packageName) }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        bitmap = app.icon.toBitmap(96, 96).asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(app.label, Modifier.weight(1f))
                                    Switch(
                                        checked = app.packageName in boosted,
                                        onCheckedChange = {
                                            repo.setBoosted(app.packageName, it)
                                            boosted = repo.boostedPackages()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
