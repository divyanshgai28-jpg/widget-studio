package com.widgetstudio.app.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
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
import com.widgetstudio.app.MainActivity
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.data.DeviceTelemetryManager
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import kotlinx.coroutines.flow.first
import java.util.Locale

class Slot1Widget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSlotBlueprint(context, 1).first()
        provideContent {
            GlanceTheme {
                UniversalGlanceCard(context, blueprint, 1)
            }
        }
    }
}

class Slot2Widget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSlotBlueprint(context, 2).first()
        provideContent {
            GlanceTheme {
                UniversalGlanceCard(context, blueprint, 2)
            }
        }
    }
}

class Slot3Widget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSlotBlueprint(context, 3).first()
        provideContent {
            GlanceTheme {
                UniversalGlanceCard(context, blueprint, 3)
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

private suspend fun updateSlotWidget(context: Context, slotNum: Int) {
    when (slotNum) {
        2 -> Slot2Widget().updateAll(context)
        3 -> Slot3Widget().updateAll(context)
        else -> Slot1Widget().updateAll(context)
    }
}

/**
 * Clean, native Material You home screen widget built with Jetpack Glance.
 * Adapts automatically to system wallpaper Monet colors and Light/Dark mode.
 */
@androidx.compose.runtime.Composable
private fun UniversalGlanceCard(
    context: Context,
    blueprint: WidgetBlueprint,
    slotNum: Int
) {
    val isWide = blueprint.size == WidgetSize.SIZE_4X2
    val accentColor = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> GlanceTheme.colors.secondary
        "TERTIARY" -> GlanceTheme.colors.tertiary
        else -> GlanceTheme.colors.primary
    }
    val badgeBg = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> GlanceTheme.colors.secondaryContainer
        "TERTIARY" -> GlanceTheme.colors.tertiaryContainer
        else -> GlanceTheme.colors.primaryContainer
    }
    val badgeFg = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> GlanceTheme.colors.onSecondaryContainer
        "TERTIARY" -> GlanceTheme.colors.onTertiaryContainer
        else -> GlanceTheme.colors.onPrimaryContainer
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(26.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(16.dp)
    ) {
        when (blueprint.archetype) {
            WidgetArchetype.CHECKLIST -> {
                val maxItems = if (isWide) 3 else 2
                val totalItems = blueprint.items.size
                val visibleItems = blueprint.items.take(maxItems)
                val doneCount = (0 until totalItems).count { blueprint.checkedStates.getOrElse(it) { false } }
                val extraCount = (totalItems - visibleItems.size).coerceAtLeast(0)
                val progress = if (totalItems > 0) doneCount.toFloat() / totalItems else 0f

                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()),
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
                            if (blueprint.subtitle.isNotBlank() && isWide) {
                                Text(
                                    text = blueprint.subtitle,
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(50.dp)
                                .background(badgeBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$doneCount/$totalItems",
                                style = TextStyle(
                                    color = badgeFg,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = progress,
                        modifier = GlanceModifier.fillMaxWidth().height(4.dp),
                        color = accentColor,
                        backgroundColor = GlanceTheme.colors.surfaceVariant
                    )

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    visibleItems.forEachIndexed { idx, itemText ->
                        val checked = blueprint.checkedStates.getOrElse(idx) { false }
                        val action = actionRunCallback<SlotToggleChecklistCallback>(
                            actionParametersOf(
                                SlotToggleChecklistCallback.SlotKey to slotNum,
                                SlotToggleChecklistCallback.IndexKey to idx
                            )
                        )
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable(action),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CheckBox(
                                checked = checked,
                                onCheckedChange = action
                            )
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Text(
                                text = itemText,
                                maxLines = 1,
                                style = TextStyle(
                                    color = if (checked) GlanceTheme.colors.onSurfaceVariant else GlanceTheme.colors.onSurface,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    if (extraCount > 0) {
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = "+$extraCount more",
                            style = TextStyle(
                                color = accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            WidgetArchetype.TIMER -> {
                val remaining = blueprint.effectiveTimerRemaining()
                val displayTime = String.format(Locale.US, "%02d:%02d", remaining / 60, remaining % 60)

                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = blueprint.title,
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight(),
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(50.dp)
                                .background(badgeBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (blueprint.timerRunning) "Active" else "Ready",
                                style = TextStyle(
                                    color = badgeFg,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    Text(
                        text = displayTime,
                        style = TextStyle(
                            color = accentColor,
                            fontSize = if (isWide) 36.sp else 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(50.dp)
                                .background(accentColor)
                                .clickable(
                                    actionRunCallback<SlotTimerActionCallback>(
                                        actionParametersOf(
                                            SlotTimerActionCallback.SlotKey to slotNum,
                                            SlotTimerActionCallback.ActionKey to "toggle"
                                        )
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (blueprint.timerRunning) "Pause" else "Start",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(8.dp))

                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(50.dp)
                                .background(GlanceTheme.colors.surfaceVariant)
                                .clickable(
                                    actionRunCallback<SlotTimerActionCallback>(
                                        actionParametersOf(
                                            SlotTimerActionCallback.SlotKey to slotNum,
                                            SlotTimerActionCallback.ActionKey to "reset"
                                        )
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Reset",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            WidgetArchetype.QUOTE -> {
                Column(
                    modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = blueprint.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = "“${blueprint.primaryMetric.trim('"', '“', '”')}”",
                        maxLines = if (isWide) 3 else 4,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = if (isWide) 14.sp else 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    val author = blueprint.quoteAuthor?.takeIf { it.isNotBlank() } ?: blueprint.subtitle
                    if (author.isNotBlank()) {
                        Spacer(modifier = GlanceModifier.height(6.dp))
                        Text(
                            text = "— $author",
                            maxLines = 1,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            WidgetArchetype.DEVICE_STATS -> {
                val telemetry = DeviceTelemetryManager.readRealTelemetry(context)
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = blueprint.title,
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity<MainActivity>()),
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(50.dp)
                                .background(badgeBg)
                                .clickable(
                                    actionRunCallback<SlotRefreshTelemetryCallback>(
                                        actionParametersOf(SlotRefreshTelemetryCallback.SlotKey to slotNum)
                                    )
                                )
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "↻",
                                style = TextStyle(
                                    color = badgeFg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(10.dp))

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .cornerRadius(14.dp)
                                .background(GlanceTheme.colors.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                style = TextStyle(color = accentColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (telemetry.isCharging) "Charging" else "Battery",
                                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 10.sp)
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(6.dp))

                        Column(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .cornerRadius(14.dp)
                                .background(GlanceTheme.colors.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${telemetry.storagePercent}%",
                                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = telemetry.storageStatusNote,
                                maxLines = 1,
                                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 10.sp)
                            )
                        }

                        if (isWide) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Column(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .cornerRadius(14.dp)
                                    .background(GlanceTheme.colors.surfaceVariant)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = telemetry.networkLabel,
                                    maxLines = 1,
                                    style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Network",
                                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 10.sp)
                                )
                            }
                        }
                    }
                }
            }

            WidgetArchetype.COUNTER -> {
                val target = blueprint.counterTarget.coerceAtLeast(1)
                val unit = blueprint.counterUnit.ifBlank { "items" }
                val progress = (blueprint.counterValue.toFloat() / target).coerceIn(0f, 1f)

                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = blueprint.title,
                        maxLines = 1,
                        modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "${blueprint.counterValue} / $target $unit",
                        style = TextStyle(
                            color = accentColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                        color = accentColor,
                        backgroundColor = GlanceTheme.colors.surfaceVariant
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .cornerRadius(50.dp)
                                .background(GlanceTheme.colors.surfaceVariant)
                                .clickable(
                                    actionRunCallback<SlotCounterActionCallback>(
                                        actionParametersOf(
                                            SlotCounterActionCallback.SlotKey to slotNum,
                                            SlotCounterActionCallback.DeltaKey to -1
                                        )
                                    )
                                )
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "−",
                                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .cornerRadius(50.dp)
                                .background(accentColor)
                                .clickable(
                                    actionRunCallback<SlotCounterActionCallback>(
                                        actionParametersOf(
                                            SlotCounterActionCallback.SlotKey to slotNum,
                                            SlotCounterActionCallback.DeltaKey to 1
                                        )
                                    )
                                )
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                style = TextStyle(color = GlanceTheme.colors.onPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            WidgetArchetype.LIVE_METRIC -> {
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity<MainActivity>())
                        ) {
                            Text(
                                text = blueprint.title,
                                maxLines = 1,
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            if (blueprint.subtitle.isNotBlank()) {
                                Text(
                                    text = blueprint.subtitle,
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(50.dp)
                                .background(badgeBg)
                                .clickable(
                                    actionRunCallback<SlotRefreshLiveMetricCallback>(
                                        actionParametersOf(SlotRefreshLiveMetricCallback.SlotKey to slotNum)
                                    )
                                )
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "↻",
                                style = TextStyle(
                                    color = badgeFg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    val metric = blueprint.primaryMetric.ifBlank { "—" }
                    Text(
                        text = metric,
                        maxLines = 2,
                        style = TextStyle(
                            color = accentColor,
                            fontSize = if (metric.length > 16) 15.sp else if (isWide) 34.sp else 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    Text(
                        text = "Live · ${blueprint.lastUpdated}",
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

class SlotToggleChecklistCallback : ActionCallback {
    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_key")
        val IndexKey = ActionParameters.Key<Int>("index_key")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val slotNum = parameters[SlotKey] ?: 1
        val index = parameters[IndexKey] ?: 0
        val current = WidgetStudioDataStore.getSlotBlueprint(context, slotNum).first()
        val nextChecked = current.checkedStates.toMutableList()
        while (nextChecked.size < current.items.size) nextChecked.add(false)
        if (index in nextChecked.indices) {
            nextChecked[index] = !nextChecked[index]
        }
        val done = nextChecked.count { it }
        WidgetStudioDataStore.saveSlotBlueprint(
            context,
            slotNum,
            current.copy(
                checkedStates = nextChecked,
                primaryMetric = "$done/${current.items.size} Done",
                progress = if (current.items.isNotEmpty()) done.toFloat() / current.items.size else 0f
            )
        )
        updateSlotWidget(context, slotNum)
    }
}

class SlotCounterActionCallback : ActionCallback {
    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_key")
        val DeltaKey = ActionParameters.Key<Int>("delta_key")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val slotNum = parameters[SlotKey] ?: 1
        val delta = parameters[DeltaKey] ?: 1
        val current = WidgetStudioDataStore.getSlotBlueprint(context, slotNum).first()
        val nextVal = (current.counterValue + delta).coerceAtLeast(0)
        val target = current.counterTarget.coerceAtLeast(1)
        val unit = current.counterUnit.ifBlank { "items" }
        WidgetStudioDataStore.saveSlotBlueprint(
            context,
            slotNum,
            current.copy(
                counterValue = nextVal,
                primaryMetric = "$nextVal / $target $unit",
                progress = (nextVal.toFloat() / target).coerceIn(0f, 1f)
            )
        )
        updateSlotWidget(context, slotNum)
    }
}

class SlotTimerActionCallback : ActionCallback {
    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_key")
        val ActionKey = ActionParameters.Key<String>("action_key")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val slotNum = parameters[SlotKey] ?: 1
        val action = parameters[ActionKey] ?: "toggle"
        val current = WidgetStudioDataStore.getSlotBlueprint(context, slotNum).first()
        val total = (current.timerSeconds?.takeIf { it > 0 }) ?: 1500
        val updated = if (action == "reset") {
            val formatted = String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
            current.copy(
                timerRunning = false,
                timerRemaining = total,
                timerTargetEndMillis = 0L,
                primaryMetric = formatted
            )
        } else {
            val now = System.currentTimeMillis()
            val rem = current.effectiveTimerRemaining(now)
            val nextRunning = !current.timerRunning
            val nextTarget = if (nextRunning) now + rem * 1000L else 0L
            val formatted = String.format(Locale.US, "%02d:%02d", rem / 60, rem % 60)
            current.copy(
                timerRunning = nextRunning,
                timerRemaining = rem,
                timerTargetEndMillis = nextTarget,
                primaryMetric = formatted
            )
        }
        WidgetStudioDataStore.saveSlotBlueprint(context, slotNum, updated)
        updateSlotWidget(context, slotNum)
    }
}

class SlotRefreshTelemetryCallback : ActionCallback {
    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_key")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val slotNum = parameters[SlotKey] ?: 1
        updateSlotWidget(context, slotNum)
    }
}

class SlotRefreshLiveMetricCallback : ActionCallback {
    companion object {
        val SlotKey = ActionParameters.Key<Int>("slot_key")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val slotNum = parameters[SlotKey] ?: 1
        val current = WidgetStudioDataStore.getSlotBlueprint(context, slotNum).first()
        if (!current.apiUrl.isNullOrBlank()) {
            val fresh = AiWidgetEngine.fetchLiveApiMetric(current.apiUrl, current.apiJsonPath, current.apiUnit)
            if (fresh != null) {
                WidgetStudioDataStore.saveSlotBlueprint(
                    context,
                    slotNum,
                    current.copy(
                        primaryMetric = fresh,
                        lastUpdated = AiWidgetEngine.currentTimeLabel(),
                        lastUpdatedMillis = System.currentTimeMillis()
                    )
                )
            }
        }
        updateSlotWidget(context, slotNum)
    }
}
