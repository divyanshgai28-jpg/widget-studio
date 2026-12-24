package com.widgetstudio.app.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.model.WidgetType
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.widget.DashboardWidgetReceiver
import com.widgetstudio.app.widget.FocusTimerWidgetReceiver
import com.widgetstudio.app.widget.QuoteWidgetReceiver
import com.widgetstudio.app.widget.TaskWidgetReceiver

@Composable
fun HomeGridSimulatorScreen(
    currentBlueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onToggleTask: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRefreshDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedWallpaperIndex by remember { mutableStateOf(0) }

    val wallpapers = listOf(
        "One UI Nebula" to Brush.verticalGradient(listOf(Color(0xFF1E2846), Color(0xFF0F1424))),
        "Sunset Amber" to Brush.verticalGradient(listOf(Color(0xFF3E1F30), Color(0xFF140D1E))),
        "Midnight Slate" to Brush.verticalGradient(listOf(Color(0xFF1F242F), Color(0xFF0D0F13))),
        "Galaxy Mint" to Brush.verticalGradient(listOf(Color(0xFF17332D), Color(0xFF0B1714)))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Toolbar: Wallpaper selector & Pin action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                wallpapers.forEachIndexed { idx, pair ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selectedWallpaperIndex == idx) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { selectedWallpaperIndex = idx }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = pair.first,
                            fontSize = 11.sp,
                            fontWeight = if (selectedWallpaperIndex == idx) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedWallpaperIndex == idx) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = { pinWidgetToHomeScreen(context, currentBlueprint) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Pin to Galaxy Launcher", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tablet Simulation Frame (Galaxy Tab S10 FE bezel & screen)
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(3.dp, Color(0xFF2C3240))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(wallpapers[selectedWallpaperIndex].second)
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Simulated Galaxy Tab Status Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dashboardState.formattedTime,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "5G", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(text = "Wi-Fi 6", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                text = "${dashboardState.batteryPercent}% 🔋",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Simulated Tablet Desktop Space
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Main Widget Slot on Home Grid
                        val widgetWidthModifier = when (currentBlueprint.size) {
                            WidgetSize.SIZE_4X2 -> Modifier.weight(1.5f)
                            WidgetSize.SIZE_2X2 -> Modifier.weight(1f)
                        }

                        LiveWidgetCard(
                            blueprint = currentBlueprint,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onToggleTask = onToggleTask,
                            onToggleTimer = onToggleTimer,
                            onResetTimer = onResetTimer,
                            onRefreshDashboard = onRefreshDashboard,
                            modifier = widgetWidthModifier.height(170.dp)
                        )

                        // Secondary Grid App Icons & Widgets
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(170.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                AppIconItem("Samsung Notes", Color(0xFFF97316))
                                AppIconItem("Galaxy Store", Color(0xFF0381FE))
                                AppIconItem("Gallery", Color(0xFFEF4444))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                AppIconItem("S Pen Tools", Color(0xFF7B68EE))
                                AppIconItem("SmartThings", Color(0xFF10B981))
                                AppIconItem("Settings", Color(0xFF64748B))
                            }
                        }
                    }

                    // Simulated Tablet App Dock at Bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .padding(vertical = 8.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconItem("Phone", Color(0xFF10B981), size = 36.dp)
                            AppIconItem("Messages", Color(0xFF0381FE), size = 36.dp)
                            AppIconItem("Samsung Internet", Color(0xFF8B5CF6), size = 36.dp)
                            AppIconItem("Camera", Color(0xFFEF4444), size = 36.dp)
                            AppIconItem("Files", Color(0xFFF59E0B), size = 36.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconItem(
    name: String,
    tint: Color,
    size: androidx.compose.ui.unit.Dp = 42.dp
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.first().toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = name,
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
    }
}

fun pinWidgetToHomeScreen(context: Context, blueprint: WidgetBlueprint) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
        val receiverClass = when (blueprint.type) {
            WidgetType.TASKS -> TaskWidgetReceiver::class.java
            WidgetType.FOCUS_TIMER -> FocusTimerWidgetReceiver::class.java
            WidgetType.DEVICE_DASHBOARD -> DashboardWidgetReceiver::class.java
            WidgetType.DAILY_QUOTE -> QuoteWidgetReceiver::class.java
        }
        val provider = ComponentName(context, receiverClass)

        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
            Toast.makeText(context, "Pinning request sent to Launcher!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                context,
                "Launcher widget pinning not supported. Add '${blueprint.title}' from home screen widget menu.",
                Toast.LENGTH_LONG
            ).show()
        }
    } else {
        Toast.makeText(
            context,
            "Touch and hold home screen to place '${blueprint.title}'.",
            Toast.LENGTH_LONG
        ).show()
    }
}
