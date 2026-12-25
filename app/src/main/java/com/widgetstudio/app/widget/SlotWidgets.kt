package com.widgetstudio.app.widget

import android.content.Context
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
import androidx.glance.appwidget.updateAll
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

/**
 * Pure Solid Material You Glance Widget Card.
 * Uses strictly GlanceTheme.colors with zero glass, blur, or contrast bugs.
 */
@androidx.compose.runtime.Composable
private fun UniversalGlanceCard(
    context: Context,
    blueprint: WidgetBlueprint,
    slotNum: Int,
    glanceId: GlanceId
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(16.dp)
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Top
        ) {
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
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (blueprint.subtitle.isNotBlank()) {
                        Text(
                            text = blueprint.subtitle,
                            maxLines = 1,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Text(
                    text = "Slot $slotNum",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.sp,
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
                    val doneCount = blueprint.checkedStates.take(visibleItems.size).count { it }

                    Text(
                        text = "$doneCount/${visibleItems.size} Done",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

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
                                    color = if (checked) GlanceTheme.colors.onSurfaceVariant else GlanceTheme.colors.onSurface,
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
                            color = GlanceTheme.colors.primary,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "Focus Session",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }

                WidgetArchetype.QUOTE -> {
                    Text(
                        text = "“${blueprint.primaryMetric}”",
                        maxLines = if (blueprint.size == WidgetSize.SIZE_4X2) 3 else 2,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 12.sp
                        )
                    )
                    blueprint.quoteAuthor?.let { author ->
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = "— $author",
                            maxLines = 1,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                WidgetArchetype.DEVICE_STATS -> {
                    val telemetry = DeviceTelemetryManager.readRealTelemetry(context)
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ ${telemetry.batteryPercent}% Battery",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.width(12.dp))
                        Text(
                            text = "💾 ${telemetry.storagePercent}% Storage",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 12.sp
                            )
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "📶 ${telemetry.networkLabel} • Galaxy Tab",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    )
                }

                WidgetArchetype.COUNTER -> {
                    Text(
                        text = blueprint.primaryMetric.ifBlank { "${blueprint.counterValue} / ${blueprint.counterTarget} ${blueprint.counterUnit}" },
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "Daily Habit Tracker",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    )
                }

                WidgetArchetype.LIVE_METRIC -> {
                    Text(
                        text = blueprint.primaryMetric,
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "Live API Metric • Updated ${blueprint.lastUpdated}",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * Action Callback to toggle checklist items directly from the home screen widget.
 */
class SlotToggleChecklistCallback : ActionCallback {

    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_key")
        val IndexKey = ActionParameters.Key<Int>("index_key")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val slotNum = parameters[SlotKey] ?: 1
        val index = parameters[IndexKey] ?: 0

        val currentBp = WidgetStudioDataStore.getSlotBlueprint(context, slotNum).first()
        val nextChecked = currentBp.checkedStates.toMutableList()
        while (nextChecked.size <= index) nextChecked.add(false)
        nextChecked[index] = !nextChecked[index]

        val doneCount = nextChecked.count { it }
        val updatedBp = currentBp.copy(
            checkedStates = nextChecked,
            primaryMetric = "$doneCount/${currentBp.items.size} Done",
            progress = if (currentBp.items.isNotEmpty()) doneCount.toFloat() / currentBp.items.size else 0f
        )

        WidgetStudioDataStore.saveSlotBlueprint(context, slotNum, updatedBp)

        when (slotNum) {
            2 -> Slot2Widget().updateAll(context)
            3 -> Slot3Widget().updateAll(context)
            else -> Slot1Widget().updateAll(context)
        }
    }
}
