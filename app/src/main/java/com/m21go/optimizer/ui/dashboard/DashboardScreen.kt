package com.m21go.optimizer.ui.dashboard

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m21go.optimizer.data.DeviceMonitor
import com.m21go.optimizer.data.GamePrepTools
import com.m21go.optimizer.model.DeviceStatus
import com.m21go.optimizer.overlay.FloatingHudService
import com.m21go.optimizer.ui.theme.Background
import com.m21go.optimizer.ui.theme.DangerRed
import com.m21go.optimizer.ui.theme.NeonGreen
import com.m21go.optimizer.ui.theme.Surface as CardSurface
import com.m21go.optimizer.ui.theme.SurfaceElevated
import com.m21go.optimizer.ui.theme.TextSecondary
import com.m21go.optimizer.ui.theme.WarningOrange
import kotlinx.coroutines.delay

private const val PUBG_FLASH_PACKAGE = "com.tencent.igfit"
private const val STATE_PREFS = "m21go_state"
private const val HUD_RUNNING_KEY = "hud_running"
private const val DASHBOARD_VISIBLE_KEY = "dashboard_visible"

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val monitor = remember { DeviceMonitor(context) }
    var status by remember { mutableStateOf<DeviceStatus?>(null) }
    var hudRunning by remember { mutableStateOf(false) }
    var overlayAllowed by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var showOptimizeDialog by remember { mutableStateOf(false) }
    var optimizeMessage by remember { mutableStateOf("Checking device status…") }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
        while (true) {
            // Do not keep refreshing the dashboard while PUBG or another app is foreground.
            if (prefs.getBoolean(DASHBOARD_VISIBLE_KEY, true)) {
                status = runCatching { monitor.readStatus() }.getOrNull()
                overlayAllowed = Settings.canDrawOverlays(context)
                hudRunning = prefs.getBoolean(HUD_RUNNING_KEY, false)
            }
            delay(5000)
        }
    }

    if (showOptimizeDialog) {
        AlertDialog(
            onDismissRequest = { showOptimizeDialog = false },
            containerColor = CardSurface,
            title = { Text("GAME PREP CHECK", color = NeonGreen, fontWeight = FontWeight.Black) },
            text = { Text(optimizeMessage, color = Color.White) },
            confirmButton = {
                TextButton(onClick = { showOptimizeDialog = false }) {
                    Text("GOT IT", color = NeonGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF111817), Background, Color(0xFF080A0B))))
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(46.dp).background(NeonGreen, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("M", color = Background, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text("M21 GO", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("GAMING CONTROL CENTER", color = TextSecondary, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = NeonGreen.copy(alpha = 0.13f), shape = CircleShape) {
                        Text("NO ROOT", color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF18231D)),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = NeonGreen, shape = CircleShape, modifier = Modifier.size(8.dp)) {}
                            Text("  SYSTEM MONITOR", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        }
                        Text("READY FOR\nYOUR NEXT MATCH?", color = Color.White, fontSize = 25.sp,
                            lineHeight = 28.sp, fontWeight = FontWeight.Black)
                        Text("Live device checks • floating HUD • PUBG MOBILE FLASH", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }

            item {
                SectionLabel("DEVICE TELEMETRY")
                val s = status
                if (s == null) {
                    Panel { Text("Reading device metrics…", color = TextSecondary) }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Memory, contentDescription = null, tint = NeonGreen)
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text("APPROX. RAM IN USE", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("${s.ramUsagePercent}%", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                                    Text("${s.availableRamMb} MB available / ${s.totalRamMb} MB total", color = TextSecondary, fontSize = 10.sp)
                                    Text(
                                        if (s.systemLowMemory) "ANDROID MEMORY PRESSURE: LOW" else "ANDROID MEMORY PRESSURE: NORMAL",
                                        color = if (s.systemLowMemory) WarningOrange else NeonGreen,
                                        fontSize = 9.sp, fontWeight = FontWeight.Bold
                                    )
                                }
                                Text("${(s.availableRamMb / 1024f).let { "%.1f".format(it) }} GB\nFREE", color = NeonGreen,
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { (s.ramUsagePercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = NeonGreen,
                                trackColor = SurfaceElevated
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile(Modifier.weight(1f), "BATTERY", s.batteryPercent?.let { "$it%" } ?: "N/A", "Charge level", Icons.Default.BatteryFull)
                            MetricTile(Modifier.weight(1f), "BATTERY TEMP", s.batteryTemperatureC?.let { "%.1f°C".format(it) } ?: "N/A", "Battery sensor", Icons.Default.Thermostat)
                        }
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Thermostat, tint = thermalColor(s), contentDescription = null)
                                Column(Modifier.padding(start = 10.dp)) {
                                    Text("THERMAL CONDITION", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text(s.thermalLabel.uppercase(), color = thermalColor(s), fontSize = 17.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Text("System thermal severity. This is not an exact CPU/GPU temperature.", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }

            item {
                SectionLabel("QUICK CONTROLS")
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, tint = NeonGreen, contentDescription = null)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("FLOATING PERFORMANCE HUD", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(if (hudRunning) "HUD is running above other apps" else "Draggable mini FPS-style widget", color = TextSecondary, fontSize = 10.sp)
                        }
                        Surface(color = if (hudRunning) NeonGreen.copy(alpha = 0.15f) else SurfaceElevated, shape = CircleShape) {
                            Text(if (hudRunning) "ON" else "OFF", color = if (hudRunning) NeonGreen else TextSecondary,
                                fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                        }
                    }
                    Button(
                        onClick = {
                            if (!Settings.canDrawOverlays(context)) {
                                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                context.startActivity(intent)
                            } else if (hudRunning) {
                                context.stopService(Intent(context, FloatingHudService::class.java))
                                hudRunning = false
                            } else {
                                val intent = Intent(context, FloatingHudService::class.java).setAction(FloatingHudService.ACTION_START)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
                                hudRunning = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = if (hudRunning) SurfaceElevated else NeonGreen,
                            contentColor = if (hudRunning) Color.White else Background),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(if (hudRunning) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null)
                        Text(if (!overlayAllowed) "  GRANT OVERLAY PERMISSION" else if (hudRunning) "  HIDE FLOATING HUD" else "  START FLOATING HUD",
                            fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                    if (!overlayAllowed) {
                        Text("Android needs permission to show the HUD over PUBG. Allow M21 GO in the next screen, then return and tap this button again.",
                            color = WarningOrange, fontSize = 10.sp)
                    }
                }

                Panel {
                    Text("EXTREME GAME PREP", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Text(
                        "Low-overhead prep: clear M21 GO's own temporary cache, re-check Android memory pressure, and open system app management for apps you choose to stop.",
                        color = TextSecondary, fontSize = 10.sp
                    )
                    Button(
                        onClick = {
                            val cacheBytes = runCatching { GamePrepTools.clearOwnCache(context) }.getOrDefault(0L)
                            val current = runCatching { monitor.readStatus() }.getOrNull()
                            status = current
                            val cacheMb = cacheBytes / (1024f * 1024f)
                            optimizeMessage = when {
                                current == null -> "M21 GO cache cleanup completed (${"%.2f".format(cacheMb)} MB). Device status could not be read. This cleanup only touches M21 GO files."
                                current.systemLowMemory -> "M21 GO temporary cache cleared: ${"%.2f".format(cacheMb)} MB. Android currently reports LOW MEMORY pressure (available ${current.availableRamMb} MB; system threshold ${current.lowMemoryThresholdMb} MB). Open App Manager and manually stop only apps you do not need. M21 GO cannot safely force-stop other apps."
                                else -> "M21 GO temporary cache cleared: ${"%.2f".format(cacheMb)} MB. Android reports NORMAL memory pressure (available ${current.availableRamMb} MB; low-memory threshold ${current.lowMemoryThresholdMb} MB). A high RAM percentage alone does not mean the system is running out of usable memory."
                            }
                            showOptimizeDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Background),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("⚡  RUN EXTREME GAME PREP", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)) }
                                .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("OPEN ANDROID APP MANAGER", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                    Text(
                        "No fake RAM cleaner: Android controls other apps' processes. Force-stopping everything can make apps restart and use more resources. Pick only non-essential apps in system settings.",
                        color = TextSecondary, fontSize = 9.sp
                    )
                }
            }

            item {
                SectionLabel("GAME LAUNCHER")
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("PUBG MOBILE FLASH", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                            Text("Official lightweight PUBG client", color = TextSecondary, fontSize = 10.sp)
                            Text("com.tencent.igfit", color = NeonGreen, fontSize = 9.sp)
                        }
                        Surface(color = NeonGreen.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(46.dp),
                            content = { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, tint = NeonGreen, contentDescription = null, modifier = Modifier.size(28.dp)) } })
                    }
                    Button(
                        onClick = { launchPubgFlash(context) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Background),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text("  LAUNCH PUBG FLASH", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }

            item {
                Panel {
                    Text("FPS ACCURACY", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("The floating widget reserves a live FPS field, but it currently shows -- until an FPS data source is connected. Display Hz is reported separately so it won't be mistaken for game FPS.",
                        color = TextSecondary, fontSize = 10.sp)
                }
                Text("M21 GO • STAGE 2.1 • BUILD 0.2.1", color = TextSecondary.copy(alpha = 0.65f), fontSize = 9.sp,
                    modifier = Modifier.padding(top = 5.dp, bottom = 24.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp,
        modifier = Modifier.padding(bottom = 8.dp, top = 2.dp))
}

@Composable
private fun Panel(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun MetricTile(modifier: Modifier, title: String, value: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = CardSurface), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(20.dp))
            Text(title, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(detail, color = TextSecondary, fontSize = 9.sp)
        }
    }
}

@Composable
private fun thermalColor(status: DeviceStatus): Color = when {
    (status.thermalStatus ?: 0) >= 4 -> DangerRed
    (status.thermalStatus ?: 0) >= 3 -> WarningOrange
    else -> NeonGreen
}

private fun launchPubgFlash(context: Context) {
    val packageManager: PackageManager = context.packageManager
    val launchIntent = packageManager.getLaunchIntentForPackage(PUBG_FLASH_PACKAGE)
    if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    } else {
        val storeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$PUBG_FLASH_PACKAGE"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(storeIntent) }
    }
}
