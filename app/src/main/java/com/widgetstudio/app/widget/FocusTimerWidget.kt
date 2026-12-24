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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetThemeColors
import kotlinx.coroutines.flow.first

class FocusTimerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val timerState = WidgetStudioDataStore.getTimerState(context).first()
        val blueprint = WidgetStudioDataStore.getSelectedBlueprint(context).first()

        provideContent {
            GlanceTheme {
                val mins = timerState.remainingSeconds / 60
                val secs = timerState.remainingSeconds % 60
                val formattedTime = String.format("%02d:%02d", mins, secs)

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
                        modifier = GlanceModifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title + Status
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = blueprint.title.ifBlank { "Focus Session" },
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(textPrimary),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = GlanceModifier.defaultWeight()
                            )

                            val statusPillBg = if (timerState.isRunning) Color(0x3310B981) else cardGlass
                            val statusPillColor = if (timerState.isRunning) Color(0xFF34D399) else textSecondary

                            Box(
                                modifier = GlanceModifier
                                    .cornerRadius(8.dp)
                                    .background(statusPillBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (timerState.isRunning) "ACTIVE" else "PAUSED",
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(statusPillColor),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.defaultWeight())

                        // Big Countdown Display
                        Text(
                            text = formattedTime,
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(primaryAccent),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )

                        Text(
                            text = if (timerState.isRunning) "Deep focus in progress" else "Ready to start",
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(textSecondary),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(modifier = GlanceModifier.defaultWeight())

                        // Action Controls: Start/Pause, Reset, +5m
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                text = if (timerState.isRunning) "Pause" else "Start",
                                onClick = actionRunCallback<ToggleTimerActionCallback>(),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = androidx.glance.unit.ColorProvider(primaryAccent),
                                    contentColor = androidx.glance.unit.ColorProvider(Color.White)
                                ),
                                modifier = GlanceModifier.height(36.dp).defaultWeight()
                            )

                            Spacer(modifier = GlanceModifier.width(6.dp))

                            Button(
                                text = "Reset",
                                onClick = actionRunCallback<ResetTimerActionCallback>(),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = androidx.glance.unit.ColorProvider(cardGlass),
                                    contentColor = androidx.glance.unit.ColorProvider(Color.White)
                                ),
                                modifier = GlanceModifier.height(36.dp).defaultWeight()
                            )

                            Spacer(modifier = GlanceModifier.width(6.dp))

                            Button(
                                text = "+5m",
                                onClick = actionRunCallback<AddFiveMinutesActionCallback>(),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = androidx.glance.unit.ColorProvider(cardGlass),
                                    contentColor = androidx.glance.unit.ColorProvider(Color(0xFFD4CCFF))
                                ),
                                modifier = GlanceModifier.height(36.dp).width(50.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

class ToggleTimerActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WidgetStudioDataStore.toggleTimerRunning(context)
        FocusTimerWidget().update(context, glanceId)
    }
}

class ResetTimerActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WidgetStudioDataStore.resetTimer(context)
        FocusTimerWidget().update(context, glanceId)
    }
}

class AddFiveMinutesActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val current = WidgetStudioDataStore.getTimerState(context).first()
        val updated = current.copy(remainingSeconds = current.remainingSeconds + 300)
        WidgetStudioDataStore.saveTimerState(context, updated)
        FocusTimerWidget().update(context, glanceId)
    }
}

class FocusTimerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FocusTimerWidget()
}
