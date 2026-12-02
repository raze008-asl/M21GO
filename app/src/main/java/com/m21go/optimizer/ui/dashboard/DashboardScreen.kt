package com.m21go.optimizer.ui.dashboard

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m21go.optimizer.data.DeviceMonitor
import com.m21go.optimizer.model.DeviceStatus
import com.m21go.optimizer.ui.theme.Background
import com.m21go.optimizer.ui.theme.NeonGreen
import com.m21go.optimizer.ui.theme.Surface as CardSurface
import com.m21go.optimizer.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private const val PUBG_PACKAGE = "com.tencent.ig"

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val monitor = remember { DeviceMonitor(context) }
    var status by remember { mutableStateOf<DeviceStatus?>(null) }
    var lastUpdated by remember { mutableStateOf("Reading device…") }

    LaunchedEffect(Unit) {
        while (true) {
            status = runCatching { monitor.readStatus() }.getOrNull()
            lastUpdated = "Live device snapshot"
            delay(2500)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("M21", color = NeonGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("GAMING OPTIMIZER", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                        Text("DEVICE CONTROL CENTER", color = TextSecondary, fontSize = 10.sp, letterSpacing = 2.sp)
                    }
                    Surface(shape = RoundedCornerShape(50), color = NeonGreen.copy(alpha = 0.12f)) {
                        Text("NO ROOT", color = NeonGreen, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("PERFORMANCE OVERVIEW", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }

            item {
                val s = status
                if (s == null) {
                    CardPanel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = NeonGreen, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Text(" Reading device metrics…", color = TextSecondary)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(
                            title = "MEMORY",
                            value = "${s.ramUsagePercent}%",
                            detail = "${s.availableRamMb} MB available / ${s.totalRamMb} MB total",
                            icon = { Icon(Icons.Default.Memory, contentDescription = null, tint = NeonGreen) },
                            progress = s.ramUsagePercent / 100f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SmallMetricCard(
                                modifier = Modifier.weight(1f),
                                title = "BATTERY",
                                value = s.batteryPercent?.let { "$it%" } ?: "N/A",
                                detail = "Current level",
                                icon = { Icon(Icons.Default.BatteryFull, contentDescription = null, tint = NeonGreen) }
                            )
                            SmallMetricCard(
                                modifier = Modifier.weight(1f),
                                title = "BATTERY TEMP",
                                value = s.batteryTemperatureC?.let { "%.1f°C".format(it) } ?: "N/A",
                                detail = "Battery sensor",
                                icon = { Icon(Icons.Default.Thermostat, contentDescription = null, tint = NeonGreen) }
                            )
                        }
                        CardPanel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Thermostat, contentDescription = null, tint = NeonGreen)
                                Column(Modifier.padding(start = 10.dp)) {
                                    Text("THERMAL STATUS", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(s.thermalLabel, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Android thermal status is a system-level severity indicator, not an exact CPU/GPU temperature.", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }

            item {
                Text("GAMING PROFILE", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                CardPanel {
                    Text("PUBG MOBILE", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Profile setup foundation. No game files are modified.", color = TextSecondary, fontSize = 12.sp)
                    Button(
                        onClick = { launchPubg(context.packageManager, context) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Background),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text("  OPEN PUBG MOBILE", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Text(lastUpdated, color = TextSecondary, fontSize = 10.sp)
                Text("M21 GO  •  BUILD 0.1.0", color = TextSecondary.copy(alpha = 0.65f), fontSize = 10.sp)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    detail: String,
    icon: @Composable () -> Unit,
    progress: Float
) {
    CardPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(value, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                Text(detail, color = TextSecondary, fontSize = 11.sp)
            }
            icon()
        }
        androidx.compose.material3.LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = NeonGreen,
            trackColor = Color(0xFF30383A)
        )
    }
}

@Composable
private fun SmallMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    detail: String,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            icon()
            Text(title, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CardPanel(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

private fun launchPubg(packageManager: PackageManager, context: android.content.Context) {
    val launchIntent: Intent? = packageManager.getLaunchIntentForPackage(PUBG_PACKAGE)
    if (launchIntent != null) {
        context.startActivity(launchIntent)
    } else {
        // The app may use a different regional package or may not be installed.
        // We intentionally do not guess or modify any game package.
    }
}
