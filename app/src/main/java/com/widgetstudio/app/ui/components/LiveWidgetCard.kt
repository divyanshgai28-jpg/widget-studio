package com.widgetstudio.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.data.DeviceTelemetryManager
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import kotlinx.coroutines.delay

@Composable
fun LiveWidgetCard(
    blueprint: WidgetBlueprint,
    modifier: Modifier = Modifier,
    tasks: List<TaskItem> = emptyList(),
    timerState: FocusTimerState = FocusTimerState(),
    dashboardState: DeviceDashboardState = DeviceDashboardState(),
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)? = null,
    onToggleTask: (String) -> Unit = {},
    onToggleTimer: () -> Unit = {},
    onResetTimer: () -> Unit = {},
    onRefreshDashboard: () -> Unit = {},
    onRefreshLiveMetric: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val isGlass = blueprint.surfaceStyle.equals("GLASS", ignoreCase = true)
    val isWide = blueprint.size == WidgetSize.SIZE_4X2

    // Dynamic Material You Tone Resolution
    val accentColor = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> MaterialTheme.colorScheme.secondary
        "TERTIARY" -> MaterialTheme.colorScheme.tertiary
        "ERROR" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    val accentContainer = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> MaterialTheme.colorScheme.secondaryContainer
        "TERTIARY" -> MaterialTheme.colorScheme.tertiaryContainer
        "ERROR" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    val onAccentContainer = when (blueprint.accentTone.uppercase()) {
        "SECONDARY" -> MaterialTheme.colorScheme.onSecondaryContainer
        "TERTIARY" -> MaterialTheme.colorScheme.onTertiaryContainer
        "ERROR" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    val shape = RoundedCornerShape(blueprint.cornerRadiusDp.dp)

    // Solid Material You vs One UI Frosted Glass Surface
    val cardBackground: Brush = if (isGlass) {
        if (isDark) {
            Brush.verticalGradient(listOf(Color(0xCC261D19), Color(0xB31A1310)))
        } else {
            Brush.verticalGradient(listOf(Color(0xE6FFFFFF), Color(0xCCFBF2EC)))
        }
    } else {
        if (isDark) {
            Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.surfaceContainerLow))
        } else {
            Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.colorScheme.surfaceContainerLow))
        }
    }

    val borderStroke = if (isGlass) {
        BorderStroke(
            1.dp,
            if (isDark) Color(0x40FFFFFF) else Color(0x80FFFFFF)
        )
    } else {
        BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    }

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (isGlass) 12.dp else 6.dp,
                shape = shape,
                spotColor = accentColor.copy(alpha = 0.25f)
            ),
        shape = shape,
        color = Color.Transparent,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardBackground)
                .padding(14.dp)
        ) {
            when (blueprint.archetype) {
                WidgetArchetype.CHECKLIST -> ChecklistContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    accentColor = accentColor,
                    accentContainer = accentContainer,
                    onAccentContainer = onAccentContainer,
                    onUpdate = onBlueprintUpdate
                )
                WidgetArchetype.TIMER -> TimerContent(
                    blueprint = blueprint,
                    accentColor = accentColor,
                    accentContainer = accentContainer,
                    onAccentContainer = onAccentContainer,
                    onUpdate = onBlueprintUpdate
                )
                WidgetArchetype.COUNTER -> CounterContent(
                    blueprint = blueprint,
                    accentColor = accentColor,
                    accentContainer = accentContainer,
                    onAccentContainer = onAccentContainer,
                    onUpdate = onBlueprintUpdate
                )
                WidgetArchetype.DEVICE_STATS -> DeviceStatsContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    accentColor = accentColor,
                    accentContainer = accentContainer,
                    onAccentContainer = onAccentContainer,
                    onRefresh = { onRefreshDashboard() }
                )
                WidgetArchetype.QUOTE -> QuoteContent(
                    blueprint = blueprint,
                    accentColor = accentColor,
                    accentContainer = accentContainer,
                    onAccentContainer = onAccentContainer,
                    onRefresh = onRefreshLiveMetric
                )
                WidgetArchetype.LIVE_METRIC -> LiveMetricContent(
                    blueprint = blueprint,
                    accentColor = accentColor,
                    accentContainer = accentContainer,
                    onAccentContainer = onAccentContainer,
                    onRefresh = onRefreshLiveMetric
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 1. CHECKLIST CONTENT (Strictly capped items to prevent clipping)
// -----------------------------------------------------------------------------
@Composable
private fun ChecklistContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    accentColor: Color,
    accentContainer: Color,
    onAccentContainer: Color,
    onUpdate: ((WidgetBlueprint) -> Unit)?
) {
    // Max 3 items on 4x2, max 2 items on 2x2 to prevent vertical clipping
    val maxRows = if (isWide) 3 else 2
    val visibleItems = blueprint.items.take(maxRows)
    val overflowCount = maxOf(0, blueprint.items.size - maxRows)
    val doneCount = blueprint.checkedStates.count { it }
    val progress = if (blueprint.items.isNotEmpty()) doneCount.toFloat() / blueprint.items.size.toFloat() else 0f

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = blueprint.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = accentContainer
            ) {
                Text(
                    text = "$doneCount/${blueprint.items.size} Done",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = onAccentContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Checklist Rows
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            visibleItems.forEachIndexed { idx, itemText ->
                val checked = blueprint.checkedStates.getOrElse(idx) { false }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .clickable {
                            val newStates = blueprint.checkedStates.toMutableList()
                            while (newStates.size < blueprint.items.size) newStates.add(false)
                            newStates[idx] = !newStates[idx]
                            val newDone = newStates.count { it }
                            onUpdate?.invoke(
                                blueprint.copy(
                                    checkedStates = newStates,
                                    primaryMetric = "$newDone/${blueprint.items.size} Done",
                                    progress = if (blueprint.items.isNotEmpty()) newDone.toFloat() / blueprint.items.size.toFloat() else 0f
                                )
                            )
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(
                                1.5.dp,
                                if (checked) accentColor else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(4.dp)
                            )
                            .background(if (checked) accentColor else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        if (checked) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = itemText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Progress Bar & Overflow Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = accentContainer,
                strokeCap = StrokeCap.Round
            )
            if (overflowCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "+$overflowCount more",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 2. TIMER CONTENT (Interactive Countdown Ticker with Start/Pause/Reset)
// -----------------------------------------------------------------------------
@Composable
private fun TimerContent(
    blueprint: WidgetBlueprint,
    accentColor: Color,
    accentContainer: Color,
    onAccentContainer: Color,
    onUpdate: ((WidgetBlueprint) -> Unit)?
) {
    var isRunning by remember(blueprint.id) { mutableStateOf(blueprint.timerRunning) }
    var secondsLeft by remember(blueprint.id) { mutableIntStateOf(blueprint.timerRemaining) }

    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            val min = secondsLeft / 60
            val sec = secondsLeft % 60
            val metric = "%02d:%02d".format(min, sec)
            val totalSec = blueprint.timerSeconds ?: 1500
            val prog = secondsLeft.toFloat() / maxOf(1, totalSec).toFloat()
            onUpdate?.invoke(
                blueprint.copy(
                    timerRemaining = secondsLeft,
                    timerRunning = true,
                    primaryMetric = metric,
                    progress = prog
                )
            )
        } else if (secondsLeft == 0 && isRunning) {
            isRunning = false
            onUpdate?.invoke(blueprint.copy(timerRunning = false, progress = 0f))
        }
    }

    val totalSec = blueprint.timerSeconds ?: 1500
    val progress = secondsLeft.toFloat() / maxOf(1, totalSec).toFloat()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = blueprint.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(shape = CircleShape, color = accentContainer) {
                Text(
                    text = if (isRunning) "RUNNING" else "PAUSED",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = onAccentContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Focal Timer Clock
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val min = secondsLeft / 60
            val sec = secondsLeft % 60
            val displayClock = "%02d:%02d".format(min, sec)

            Text(
                text = displayClock,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = accentContainer,
                strokeCap = StrokeCap.Round
            )
        }

        // Action Buttons: Play/Pause and Reset
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier
                    .size(38.dp)
                    .clickable {
                        isRunning = !isRunning
                        onUpdate?.invoke(blueprint.copy(timerRunning = isRunning))
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(38.dp)
                    .clickable {
                        isRunning = false
                        secondsLeft = blueprint.timerSeconds ?: 1500
                        val min = secondsLeft / 60
                        val sec = secondsLeft % 60
                        onUpdate?.invoke(
                            blueprint.copy(
                                timerRemaining = secondsLeft,
                                timerRunning = false,
                                primaryMetric = "%02d:%02d".format(min, sec),
                                progress = 1f
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. COUNTER CONTENT (Interactive + / − buttons and Goal Progress)
// -----------------------------------------------------------------------------
@Composable
private fun CounterContent(
    blueprint: WidgetBlueprint,
    accentColor: Color,
    accentContainer: Color,
    onAccentContainer: Color,
    onUpdate: ((WidgetBlueprint) -> Unit)?
) {
    val count = blueprint.counterValue
    val target = maxOf(1, blueprint.counterTarget)
    val progress = (count.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val pct = (progress * 100).toInt()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = blueprint.subtitle.ifBlank { "Daily Goal" },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(shape = CircleShape, color = accentContainer) {
                Text(
                    text = "$pct%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = onAccentContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Primary Metric
        Column {
            Text(
                text = "$count / $target ${blueprint.counterUnit}",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = accentContainer,
                strokeCap = StrokeCap.Round
            )
        }

        // Interactive + and − buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clickable {
                        val newCount = maxOf(0, count - 1)
                        val newProg = (newCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                        onUpdate?.invoke(
                            blueprint.copy(
                                counterValue = newCount,
                                progress = newProg,
                                primaryMetric = "$newCount / $target ${blueprint.counterUnit}"
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier
                    .weight(1.5f)
                    .height(34.dp)
                    .clickable {
                        val newCount = count + 1
                        val newProg = (newCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                        onUpdate?.invoke(
                            blueprint.copy(
                                counterValue = newCount,
                                progress = newProg,
                                primaryMetric = "$newCount / $target ${blueprint.counterUnit}"
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 4. DEVICE STATS CONTENT (Real BatteryManager, StatFs, ConnectivityManager)
// -----------------------------------------------------------------------------
@Composable
private fun DeviceStatsContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    accentColor: Color,
    accentContainer: Color,
    onAccentContainer: Color,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    var telemetry by remember { mutableStateOf(DeviceTelemetryManager.readRealTelemetry(context)) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = blueprint.subtitle.ifBlank { "Real Device Telemetry" },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = {
                    telemetry = DeviceTelemetryManager.readRealTelemetry(context)
                    onRefresh()
                },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Telemetry Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("BATTERY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${telemetry.batteryPercent}%", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
                    Text(telemetry.batteryStatusNote, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("STORAGE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${telemetry.storagePercent}%", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(telemetry.storageStatusNote, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (isWide) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("NETWORK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(telemetry.networkLabel, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(if (telemetry.wifiConnected) "Connected" else "Offline", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 5. QUOTE CONTENT
// -----------------------------------------------------------------------------
@Composable
private fun QuoteContent(
    blueprint: WidgetBlueprint,
    accentColor: Color,
    accentContainer: Color,
    onAccentContainer: Color,
    onRefresh: (() -> Unit)?
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = blueprint.title.uppercase(),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = accentColor,
                letterSpacing = 1.sp
            )
            if (onRefresh != null) {
                IconButton(onClick = onRefresh, modifier = Modifier.size(26.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Text(
            text = "“${blueprint.primaryMetric}”",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = "— ${blueprint.quoteAuthor ?: blueprint.subtitle.ifBlank { "Studio Wisdom" }}",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.End),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// -----------------------------------------------------------------------------
// 6. LIVE METRIC CONTENT (Public JSON API with live refresh)
// -----------------------------------------------------------------------------
@Composable
private fun LiveMetricContent(
    blueprint: WidgetBlueprint,
    accentColor: Color,
    accentContainer: Color,
    onAccentContainer: Color,
    onRefresh: (() -> Unit)?
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = blueprint.subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onRefresh != null) {
                IconButton(onClick = onRefresh, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh JSON",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Big Metric
        Text(
            text = blueprint.primaryMetric,
            fontSize = if (blueprint.primaryMetric.length > 10) 24.sp else 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (blueprint.apiUrl != null) "Live JSON • ${blueprint.lastUpdated}" else "Updated ${blueprint.lastUpdated}",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(shape = CircleShape, color = accentContainer) {
                Text(
                    text = "Slot ${blueprint.slot}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = onAccentContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
