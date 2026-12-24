package com.widgetstudio.app.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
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
import com.widgetstudio.app.data.DeviceTelemetryManager
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import kotlinx.coroutines.flow.first

class Slot1Widget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSlotBlueprint(context, 1).first()
        provideContent {
            GlanceTheme {
                UniversalGlanceCard(context, blueprint, 1, id)
            }
        }
    }
}

class Slot2Widget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSlotBlueprint(context, 2).first()
        provideContent {
            GlanceTheme {
                UniversalGlanceCard(context, blueprint, 2, id)
            }
        }
    }
}

class Slot3Widget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSlotBlueprint(context, 3).first()
        provideContent {
            GlanceTheme {
                UniversalGlanceCard(context, blueprint, 3, id)
            }
        }
    }
}

class Slot1WidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Slot1Widget()
}

class Slot2WidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Slot2Widget()
}

class Slot3WidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Slot3Widget()
}

@androidx.compose.runtime.Composable
private fun UniversalGlanceCard(
    context: Context,
    blueprint: WidgetBlueprint,
    slotNum: Int,
    glanceId: GlanceId
) {
    val isGlass = blueprint.surfaceStyle.equals("GLASS", ignoreCase = true)
    val bgColor = if (isGlass) Color(0xF2FFFFFF) else Color(0xFFFFF0EA)
    val textColor = Color(0xFF24150E)
    val subtextColor = Color(0xFF6B4B3F)
    val primaryColor = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> Color(0xFF4E3E39)
        "TERTIARY" -> Color(0xFF059669)
        "ERROR" -> Color(0xFFE53935)
        else -> Color(0xFFF96A4A)
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(blueprint.cornerRadiusDp.dp)
            .background(bgColor)
            .padding(14.dp)
    ) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Header Row: Title & Subtitle / Slot
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = blueprint.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(textColor),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (blueprint.subtitle.isNotBlank()) {
                        Text(
                            text = blueprint.subtitle,
                            maxLines = 1,
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(subtextColor),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Slot Badge
                Text(
                    text = "Slot $slotNum",
                    style = TextStyle(
                        color = androidx.glance.unit.ColorProvider(primaryColor),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Body based on archetype
            when (blueprint.archetype) {
                WidgetArchetype.CHECKLIST -> {
                    val maxItems = if (blueprint.size == WidgetSize.SIZE_4X2) 3 else 2
                    val visibleItems = blueprint.items.take(maxItems)
                    val doneCount = blueprint.checkedStates.count { it }

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$doneCount/${blueprint.items.size} Done",
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(primaryColor),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    visibleItems.forEachIndexed { idx, itemText ->
                        val checked = blueprint.checkedStates.getOrElse(idx) { false }
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable(
                                    actionRunCallback<SlotToggleChecklistCallback>(
                                        actionParametersOf(
                                            SlotToggleChecklistCallback.SlotKey to slotNum,
                                            SlotToggleChecklistCallback.IndexKey to idx
                                        )
                                    )
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CheckBox(
                                checked = checked,
                                onCheckedChange = actionRunCallback<SlotToggleChecklistCallback>(
                                    actionParametersOf(
                                        SlotToggleChecklistCallback.SlotKey to slotNum,
                                        SlotToggleChecklistCallback.IndexKey to idx
                                    )
                                )
                            )
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Text(
                                text = itemText,
                                maxLines = 1,
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(if (checked) subtextColor else textColor),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
                WidgetArchetype.TIMER -> {
                    Text(
                        text = blueprint.primaryMetric.ifBlank { "25:00" },
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(primaryColor),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = if (blueprint.timerRunning) "Running • Tap in app" else "Paused • Tap in app",
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(subtextColor),
                            fontSize = 11.sp
                        )
                    )
                }
                WidgetArchetype.QUOTE -> {
                    Text(
                        text = "“${blueprint.primaryMetric}”",
                        maxLines = 3,
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(textColor),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    if (!blueprint.quoteAuthor.isNullOrBlank()) {
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = "— ${blueprint.quoteAuthor}",
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(subtextColor),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
                WidgetArchetype.COUNTER -> {
                    Text(
                        text = blueprint.primaryMetric.ifBlank { "${blueprint.counterValue} / ${blueprint.counterTarget} ${blueprint.counterUnit}" },
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(primaryColor),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Text(
                            text = "Target: ${blueprint.counterTarget} ${blueprint.counterUnit}",
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(subtextColor),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                WidgetArchetype.DEVICE_STATS -> {
                    val stats = DeviceTelemetryManager.readRealTelemetry(context)
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "Battery",
                                style = TextStyle(color = androidx.glance.unit.ColorProvider(subtextColor), fontSize = 10.sp)
                            )
                            Text(
                                text = "${stats.batteryPercent}%",
                                style = TextStyle(color = androidx.glance.unit.ColorProvider(primaryColor), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "Storage",
                                style = TextStyle(color = androidx.glance.unit.ColorProvider(subtextColor), fontSize = 10.sp)
                            )
                            Text(
                                text = "${stats.storagePercent}%",
                                style = TextStyle(color = androidx.glance.unit.ColorProvider(textColor), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "Network",
                                style = TextStyle(color = androidx.glance.unit.ColorProvider(subtextColor), fontSize = 10.sp)
                            )
                            Text(
                                text = stats.networkLabel,
                                style = TextStyle(color = androidx.glance.unit.ColorProvider(textColor), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                WidgetArchetype.LIVE_METRIC -> {
                    Text(
                        text = blueprint.primaryMetric,
                        maxLines = 2,
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(primaryColor),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = if (blueprint.apiUrl != null) "Live JSON • ${blueprint.lastUpdated}" else "Updated ${blueprint.lastUpdated}",
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(subtextColor),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

class SlotToggleChecklistCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val slotNum = parameters[SlotKey] ?: 1
        val idx = parameters[IndexKey] ?: 0
        val currentBp = WidgetStudioDataStore.getSlotBlueprint(context, slotNum).first()
        val currentStates = currentBp.checkedStates.toMutableList()
        while (currentStates.size < currentBp.items.size) {
            currentStates.add(false)
        }
        if (idx in currentStates.indices) {
            currentStates[idx] = !currentStates[idx]
            val done = currentStates.count { it }
            val updated = currentBp.copy(
                checkedStates = currentStates,
                primaryMetric = "$done/${currentBp.items.size} Done",
                progress = if (currentBp.items.isNotEmpty()) done.toFloat() / currentBp.items.size.toFloat() else 0f
            )
            WidgetStudioDataStore.saveSlotBlueprint(context, slotNum, updated)
            when (slotNum) {
                1 -> Slot1Widget().update(context, glanceId)
                2 -> Slot2Widget().update(context, glanceId)
                3 -> Slot3Widget().update(context, glanceId)
            }
        }
    }

    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_num")
        val IndexKey = ActionParameters.Key<Int>("item_idx")
    }
}
