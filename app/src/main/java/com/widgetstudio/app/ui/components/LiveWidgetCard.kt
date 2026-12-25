package com.widgetstudio.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Wifi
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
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

/**
 * Clean, solid Material You widget preview card.
 * Uses strictly native MaterialTheme.colorScheme tokens with zero glass, blur, or transparency bugs.
 */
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
    val isWide = blueprint.size == WidgetSize.SIZE_4X2

    // Pure Solid Material You Surface
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when (blueprint.archetype) {
                WidgetArchetype.CHECKLIST -> ChecklistLayout(
                    blueprint = blueprint,
                    isWide = isWide,
                    onBlueprintUpdate = onBlueprintUpdate
                )
                WidgetArchetype.TIMER -> TimerLayout(
                    blueprint = blueprint,
                    isWide = isWide,
                    onBlueprintUpdate = onBlueprintUpdate
                )
                WidgetArchetype.QUOTE -> QuoteLayout(
                    blueprint = blueprint,
                    isWide = isWide
                )
                WidgetArchetype.DEVICE_STATS -> DeviceStatsLayout(
                    blueprint = blueprint,
                    isWide = isWide
                )
                WidgetArchetype.COUNTER -> CounterLayout(
                    blueprint = blueprint,
                    isWide = isWide,
                    onBlueprintUpdate = onBlueprintUpdate
                )
                WidgetArchetype.LIVE_METRIC -> LiveMetricLayout(
                    blueprint = blueprint,
                    isWide = isWide,
                    onRefresh = onRefreshLiveMetric
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 1. CHECKLIST (Zero Text Clipping: Max 3 items on 4x2, Max 2 on 2x2)
// -----------------------------------------------------------------------------
@Composable
private fun ChecklistLayout(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)?
) {
    val maxItems = if (isWide) 3 else 2
    val visibleItems = blueprint.items.take(maxItems)
    val totalItems = blueprint.items.size
    val remainingCount = totalItems - visibleItems.size

    val checkedCount = blueprint.checkedStates.take(visibleItems.size).count { it }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (blueprint.subtitle.isNotBlank()) {
                    Text(
                        text = blueprint.subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$checkedCount/${visibleItems.size} Done",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Checklist Items (capped to avoid clipping)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            visibleItems.forEachIndexed { index, taskText ->
                val isChecked = blueprint.checkedStates.getOrElse(index) { false }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val nextChecked = blueprint.checkedStates.toMutableList()
                            while (nextChecked.size <= index) nextChecked.add(false)
                            nextChecked[index] = !isChecked
                            val nextDone = nextChecked.count { it }
                            onBlueprintUpdate?.invoke(
                                blueprint.copy(
                                    checkedStates = nextChecked,
                                    primaryMetric = "$nextDone/${blueprint.items.size} Done",
                                    progress = if (blueprint.items.isNotEmpty()) nextDone.toFloat() / blueprint.items.size else 0f
                                )
                            )
                        }
                        .padding(vertical = 3.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(
                                if (isChecked) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                            .then(
                                if (!isChecked) Modifier.background(
                                    Color.Transparent,
                                    CircleShape
                                ) else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = taskText,
                        fontSize = 12.sp,
                        fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Medium,
                        color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Remaining Items pill if more exist
        if (remainingCount > 0) {
            Text(
                text = "+$remainingCount more items",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 2. FOCUS TIMER (Countdown with Play/Pause & Reset)
// -----------------------------------------------------------------------------
@Composable
private fun TimerLayout(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)?
) {
    var isRunning by remember { mutableStateOf(blueprint.timerRunning) }
    var secondsLeft by remember { mutableIntStateOf(blueprint.timerRemaining.takeIf { it > 0 } ?: (blueprint.timerSeconds?.takeIf { it > 0 }) ?: 1500) }

    LaunchedEffect(isRunning) {
        while (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0) isRunning = false
    }

    val minutes = secondsLeft / 60
    val secs = secondsLeft % 60
    val formattedTime = String.format("%02d:%02d", minutes, secs)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = blueprint.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (blueprint.subtitle.isNotBlank()) {
                    Text(
                        text = blueprint.subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = if (isRunning) "Active" else "Paused",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Countdown Display
        Text(
            text = formattedTime,
            fontSize = if (isWide) 34.sp else 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Actions: Play/Pause and Reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(36.dp)
                    .clickable {
                        isRunning = !isRunning
                        onBlueprintUpdate?.invoke(
                            blueprint.copy(
                                timerRunning = isRunning,
                                timerRemaining = secondsLeft,
                                primaryMetric = formattedTime
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .size(36.dp)
                    .clickable {
                        isRunning = false
                        secondsLeft = (blueprint.timerSeconds?.takeIf { it > 0 }) ?: 1500
                        val resetFormatted = String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60)
                        onBlueprintUpdate?.invoke(
                            blueprint.copy(
                                timerRunning = false,
                                timerRemaining = secondsLeft,
                                primaryMetric = resetFormatted
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. QUOTE / DAILY BRIEF (Clean Editorial Quote)
// -----------------------------------------------------------------------------
@Composable
private fun QuoteLayout(
    blueprint: WidgetBlueprint,
    isWide: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = blueprint.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Quote",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "“${blueprint.primaryMetric}”",
            fontSize = if (isWide) 14.sp else 13.sp,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (isWide) 3 else 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )

        blueprint.quoteAuthor?.let { author ->
            Text(
                text = "— $author",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 4. DEVICE STATS (Hardware Telemetry: Battery, Storage, Wi-Fi)
// -----------------------------------------------------------------------------
@Composable
private fun DeviceStatsLayout(
    blueprint: WidgetBlueprint,
    isWide: Boolean
) {
    val context = LocalContext.current
    val telemetry = remember { DeviceTelemetryManager.readRealTelemetry(context) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = blueprint.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "System",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Battery
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${telemetry.batteryPercent}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Battery",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Storage
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${telemetry.storagePercent}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = telemetry.storageStatusNote,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Wi-Fi
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = telemetry.networkLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Network",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = "Galaxy Tab • One UI Optimized",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

// -----------------------------------------------------------------------------
// 5. COUNTER (Habit / Water Tracker with - and +)
// -----------------------------------------------------------------------------
@Composable
private fun CounterLayout(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)?
) {
    var count by remember { mutableIntStateOf(blueprint.counterValue) }
    val target = blueprint.counterTarget.coerceAtLeast(1)
    val progress = (count.toFloat() / target).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = blueprint.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "$count / $target ${blueprint.counterUnit}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            strokeCap = StrokeCap.Round
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .size(34.dp)
                    .clickable {
                        if (count > 0) {
                            count -= 1
                            onBlueprintUpdate?.invoke(
                                blueprint.copy(
                                    counterValue = count,
                                    primaryMetric = "$count / $target ${blueprint.counterUnit}",
                                    progress = count.toFloat() / target
                                )
                            )
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrement",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(20.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(34.dp)
                    .clickable {
                        count += 1
                        onBlueprintUpdate?.invoke(
                            blueprint.copy(
                                counterValue = count,
                                primaryMetric = "$count / $target ${blueprint.counterUnit}",
                                progress = (count.toFloat() / target).coerceIn(0f, 1f)
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increment",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 6. LIVE METRIC (Weather, Crypto, Stock API with ↻ Refresh)
// -----------------------------------------------------------------------------
@Composable
private fun LiveMetricLayout(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    onRefresh: (() -> Unit)?
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = blueprint.subtitle.ifBlank { "Live API Data" },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onRefresh != null) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh live metric",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Text(
            text = blueprint.primaryMetric,
            fontSize = if (isWide) 34.sp else 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = "Updated: ${blueprint.lastUpdated}",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
