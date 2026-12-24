package com.widgetstudio.app.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetThemeColors
import com.widgetstudio.app.worker.WidgetUpdateWorker
import kotlinx.coroutines.flow.first

class DashboardWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dashboardState = WidgetStudioDataStore.getDashboardState(context).first()
        val blueprint = WidgetStudioDataStore.getSelectedBlueprint(context).first()

        provideContent {
            GlanceTheme {
                val primaryAccent = try {
                    Color(android.graphics.Color.parseColor(blueprint.accent.primaryHex))
                } catch (e: Exception) {
                    Color(0xFFF96A4A) // Expressive Peach
                }

                val themeColors = when (blueprint.style) {
                    WidgetStyle.SOLID_MATERIAL_YOU -> WidgetThemeColors(
                        bgColor = Color(0xFFFFF0EA), // Soft Peach Cloud
                        cardSurface = Color(0xFFFFDBCF), // Peach Container
                        textPrimary = Color(0xFF3E150A), // Deep Terracotta
                        textSecondary = Color(0xFF7A4A3C) // Warm Subtitle
                    )
                    WidgetStyle.ONE_UI_FROSTED_GLASS -> WidgetThemeColors(
                        bgColor = Color(0xF2FFFFFF), // Frosted Glass
                        cardSurface = Color(0x33FFCCBA), // Warm Peach Highlight
                        textPrimary = Color(0xFF2E1309),
                        textSecondary = Color(0xFF6B3D30)
                    )
                }

                val cardGlass = themeColors.cardSurface
                val textPrimary = themeColors.textPrimary
                val textSecondary = themeColors.textSecondary

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(24.dp)
                        .background(themeColors.bgColor)
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize()
                    ) {
                        // Header: Title / Greeting and Refresh button
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = GlanceModifier.defaultWeight()) {
                                Text(
                                    text = blueprint.title.ifBlank { "Galaxy Tab S10 FE" },
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(textPrimary),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${dashboardState.greeting} • ${dashboardState.formattedDate}",
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(textSecondary),
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            // Tap-to-refresh button backed by WorkManager
                            Box(
                                modifier = GlanceModifier
                                    .cornerRadius(12.dp)
                                    .background(cardGlass)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .clickable(actionRunCallback<RefreshDashboardActionCallback>()),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sync ↺",
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(primaryAccent),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.height(10.dp))

                        // Metric Cards Row
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Battery Card
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .cornerRadius(14.dp)
                                    .background(cardGlass)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "BATTERY",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(textSecondary),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = GlanceModifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${dashboardState.batteryPercent}%",
                                            style = TextStyle(
                                                color = androidx.glance.unit.ColorProvider(
                                                    if (dashboardState.batteryPercent > 20) Color(0xFF34D399) else Color(0xFFF87171)
                                                ),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        if (dashboardState.isCharging) {
                                            Spacer(modifier = GlanceModifier.width(4.dp))
                                            Text(
                                                text = "⚡",
                                                style = TextStyle(
                                                    color = androidx.glance.unit.ColorProvider(Color(0xFFFBBF24)),
                                                    fontSize = 12.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = GlanceModifier.width(8.dp))

                            // Storage Card
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .cornerRadius(14.dp)
                                    .background(cardGlass)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "STORAGE",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(textSecondary),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = GlanceModifier.height(2.dp))
                                    Text(
                                        text = "${dashboardState.storagePercent}% Used",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(textPrimary),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = GlanceModifier.width(8.dp))

                            // Status Pill
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .cornerRadius(14.dp)
                                    .background(cardGlass)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "NETWORK",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(textSecondary),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = GlanceModifier.height(2.dp))
                                    Text(
                                        text = if (dashboardState.wifiConnected) "Wi-Fi 6" else "Offline",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(primaryAccent),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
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

class RefreshDashboardActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WidgetUpdateWorker.enqueueImmediateSync(context)
        DashboardWidget().update(context, glanceId)
    }
}

class DashboardWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DashboardWidget()
}
