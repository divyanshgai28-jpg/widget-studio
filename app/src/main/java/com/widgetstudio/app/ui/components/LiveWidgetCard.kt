package com.widgetstudio.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.data.DeviceTelemetryManager
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.ui.theme.LocalStudioPalette
import com.widgetstudio.app.ui.theme.ToneCoralContainerDark
import com.widgetstudio.app.ui.theme.ToneCoralContainerLight
import com.widgetstudio.app.ui.theme.ToneCoralDark
import com.widgetstudio.app.ui.theme.ToneCoralLight
import kotlinx.coroutines.delay
import java.util.Locale

private data class ResolvedWidgetTones(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
    val cardBg: Color,
    val tileBg: Color
)

@Composable
private fun resolveWidgetTones(accentTone: String): ResolvedWidgetTones {
    val cs = MaterialTheme.colorScheme
    val palette = LocalStudioPalette.current
    val isDark = palette.isDark

    val cardBg = if (isDark) cs.surfaceContainer else Color.White
    val tileBg = if (isDark) cs.surfaceContainerHigh else cs.surfaceContainerHigh.copy(alpha = 0.65f)

    return when (accentTone.uppercase()) {
        "SECONDARY" -> ResolvedWidgetTones(
            accent = palette.toneSecondary,
            container = cs.secondaryContainer,
            onContainer = cs.onSecondaryContainer,
            cardBg = cardBg,
            tileBg = tileBg
        )
        "TERTIARY" -> ResolvedWidgetTones(
            accent = palette.toneTertiary,
            container = cs.tertiaryContainer,
            onContainer = cs.onTertiaryContainer,
            cardBg = cardBg,
            tileBg = tileBg
        )
        "ERROR", "CORAL" -> ResolvedWidgetTones(
            accent = if (isDark) ToneCoralDark else ToneCoralLight,
            container = if (isDark) ToneCoralContainerDark else ToneCoralContainerLight,
            onContainer = if (isDark) Color(0xFFFFDADE) else Color(0xFF4C0A11),
            cardBg = cardBg,
            tileBg = tileBg
        )
        else -> ResolvedWidgetTones(
            accent = palette.tonePrimary,
            container = cs.primaryContainer,
            onContainer = cs.onPrimaryContainer,
            cardBg = cardBg,
            tileBg = tileBg
        )
    }
}

/**
 * Museum-grade Material 3 Expressive widget preview card.
 * Zero glass hacks, zero clipping, crisp tabular numerals, live interactions.
 */
@Composable
fun LiveWidgetCard(
    blueprint: WidgetBlueprint,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)? = null,
    onRefreshLiveMetric: (() -> Unit)? = null,
    onRefreshTelemetry: (() -> Unit)? = null
) {
    val palette = LocalStudioPalette.current
    val tones = resolveWidgetTones(blueprint.accentTone)
    val isWide = blueprint.size == WidgetSize.SIZE_4X2

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (palette.isDark) 0.dp else 10.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = tones.accent.copy(alpha = 0.14f)
            ),
        shape = RoundedCornerShape(26.dp),
        color = tones.cardBg,
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = if (palette.isDark) 0.7f else 0.85f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            when (blueprint.archetype) {
                WidgetArchetype.CHECKLIST -> ChecklistWidgetContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    tones = tones,
                    onBlueprintUpdate = onBlueprintUpdate
                )
                WidgetArchetype.TIMER -> TimerWidgetContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    tones = tones,
                    onBlueprintUpdate = onBlueprintUpdate
                )
                WidgetArchetype.QUOTE -> QuoteWidgetContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    tones = tones
                )
                WidgetArchetype.DEVICE_STATS -> DeviceStatsWidgetContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    tones = tones,
                    onRefreshTelemetry = onRefreshTelemetry
                )
                WidgetArchetype.COUNTER -> CounterWidgetContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    tones = tones,
                    onBlueprintUpdate = onBlueprintUpdate
                )
                WidgetArchetype.LIVE_METRIC -> LiveMetricWidgetContent(
                    blueprint = blueprint,
                    isWide = isWide,
                    tones = tones,
                    isRefreshing = isRefreshing,
                    onRefresh = onRefreshLiveMetric
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 1. CHECKLIST (Max 3 on 4x2, Max 2 on 2x2, +X more, live toggle + progress bar)
// -----------------------------------------------------------------------------
@Composable
private fun ChecklistWidgetContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    tones: ResolvedWidgetTones,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)?
) {
    val haptic = LocalHapticFeedback.current
    val maxItems = if (isWide) 3 else 2
    val visibleItems = blueprint.items.take(maxItems)
    val totalItems = blueprint.items.size
    val remainingCount = (totalItems - visibleItems.size).coerceAtLeast(0)
    val checkedCount = (0 until totalItems).count { blueprint.checkedStates.getOrElse(it) { false } }
    val targetProgress = if (totalItems > 0) checkedCount.toFloat() / totalItems else 0f
    val animProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
        label = "ChecklistProgress"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (blueprint.subtitle.isNotBlank() && isWide) {
                    Text(
                        text = blueprint.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = tones.container
            ) {
                Text(
                    text = "$checkedCount/$totalItems",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = tones.onContainer,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        // Thin expressive progress bar
        LinearProgressIndicator(
            progress = { animProgress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .height(4.dp)
                .clip(CircleShape),
            color = tones.accent,
            trackColor = tones.tileBg,
            strokeCap = StrokeCap.Round
        )

        // Task Rows
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
        ) {
            visibleItems.forEachIndexed { index, taskText ->
                val isChecked = blueprint.checkedStates.getOrElse(index) { false }
                val circleBg by animateColorAsState(
                    targetValue = if (isChecked) tones.accent else Color.Transparent,
                    label = "CheckBg"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isChecked) tones.tileBg.copy(alpha = 0.55f) else tones.tileBg)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = blueprint.checkedStates.toMutableList()
                            while (next.size < totalItems) next.add(false)
                            next[index] = !isChecked
                            val nextDone = next.count { it }
                            onBlueprintUpdate?.invoke(
                                blueprint.copy(
                                    checkedStates = next,
                                    primaryMetric = "$nextDone/$totalItems Done",
                                    progress = if (totalItems > 0) nextDone.toFloat() / totalItems else 0f
                                )
                            )
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .then(
                                if (!isChecked) {
                                    Modifier.border(1.5.dp, tones.accent.copy(alpha = 0.65f), CircleShape)
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = taskText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Medium,
                        color = if (isChecked) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        } else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (remainingCount > 0) {
            Text(
                text = "+$remainingCount more",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = tones.accent,
                modifier = Modifier.padding(top = 2.dp, start = 2.dp)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 2. FOCUS TIMER (Circular progress ring + tabular numerals + Play/Pause/Reset)
// -----------------------------------------------------------------------------
@Composable
private fun TimerWidgetContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    tones: ResolvedWidgetTones,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)?
) {
    val haptic = LocalHapticFeedback.current
    val totalSeconds = (blueprint.timerSeconds?.takeIf { it > 0 }) ?: 1500
    var isRunning by remember(blueprint.id, blueprint.timerRunning) { mutableStateOf(blueprint.timerRunning) }
    var secondsLeft by remember(blueprint.id, blueprint.timerRemaining, blueprint.timerTargetEndMillis) {
        mutableIntStateOf(blueprint.effectiveTimerRemaining())
    }

    LaunchedEffect(isRunning, blueprint.id) {
        while (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0 && isRunning) {
            isRunning = false
            onBlueprintUpdate?.invoke(
                blueprint.copy(
                    timerRunning = false,
                    timerRemaining = 0,
                    timerTargetEndMillis = 0L,
                    primaryMetric = "00:00"
                )
            )
        }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    val frac = (secondsLeft.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val sweep by animateFloatAsState(
        targetValue = frac * 360f,
        animationSpec = tween(durationMillis = 450),
        label = "TimerSweep"
    )

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Ring + Time
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 9.dp.toPx()
                    val pad = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    drawArc(
                        color = tones.tileBg,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = tones.accent,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = tones.container) {
                    Text(
                        text = if (isRunning) "Focusing" else "Ready",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tones.onContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = blueprint.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (blueprint.subtitle.isNotBlank()) {
                    Text(
                        text = blueprint.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimerControlButton(
                        isPlay = !isRunning,
                        accent = tones.accent,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextRun = !isRunning
                            val nextTarget = if (nextRun) System.currentTimeMillis() + secondsLeft * 1000L else 0L
                            isRunning = nextRun
                            onBlueprintUpdate?.invoke(
                                blueprint.copy(
                                    timerRunning = nextRun,
                                    timerRemaining = secondsLeft,
                                    timerTargetEndMillis = nextTarget,
                                    primaryMetric = formatted
                                )
                            )
                        }
                    )
                    Surface(
                        shape = CircleShape,
                        color = tones.tileBg,
                        modifier = Modifier
                            .size(36.dp)
                            .bounceClick {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isRunning = false
                                secondsLeft = totalSeconds
                                val resetTxt = String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
                                onBlueprintUpdate?.invoke(
                                    blueprint.copy(
                                        timerRunning = false,
                                        timerRemaining = totalSeconds,
                                        timerTargetEndMillis = 0L,
                                        primaryMetric = resetTxt
                                    )
                                )
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "Reset timer",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    } else {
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
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) tones.accent else tones.tileBg)
                )
            }

            // Central ring readout
            Box(
                modifier = Modifier.size(82.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 7.dp.toPx()
                    val pad = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    drawArc(
                        color = tones.tileBg,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = tones.accent,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                TimerControlButton(
                    isPlay = !isRunning,
                    accent = tones.accent,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val nextRun = !isRunning
                        val nextTarget = if (nextRun) System.currentTimeMillis() + secondsLeft * 1000L else 0L
                        isRunning = nextRun
                        onBlueprintUpdate?.invoke(
                            blueprint.copy(
                                timerRunning = nextRun,
                                timerRemaining = secondsLeft,
                                timerTargetEndMillis = nextTarget,
                                primaryMetric = formatted
                            )
                        )
                    }
                )
                Surface(
                    shape = CircleShape,
                    color = tones.tileBg,
                    modifier = Modifier
                        .size(34.dp)
                        .bounceClick {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isRunning = false
                            secondsLeft = totalSeconds
                            val resetTxt = String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
                            onBlueprintUpdate?.invoke(
                                blueprint.copy(
                                    timerRunning = false,
                                    timerRemaining = totalSeconds,
                                    timerTargetEndMillis = 0L,
                                    primaryMetric = resetTxt
                                )
                            )
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerControlButton(
    isPlay: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = accent,
        modifier = Modifier
            .size(34.dp)
            .bounceClick(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isPlay) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = if (isPlay) "Start" else "Pause",
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 3. QUOTE / DAILY BRIEF (Clean editorial quote card)
// -----------------------------------------------------------------------------
@Composable
private fun QuoteWidgetContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    tones: ResolvedWidgetTones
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(tones.container),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "“",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = tones.onContainer
                    )
                }
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = blueprint.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            text = blueprint.primaryMetric.trim('"', '“', '”'),
            style = if (isWide) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = if (isWide) 21.sp else 18.sp,
            maxLines = if (isWide) 3 else 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        val authorText = blueprint.quoteAuthor?.takeIf { it.isNotBlank() } ?: blueprint.subtitle
        if (authorText.isNotBlank()) {
            Text(
                text = "— $authorText",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tones.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 4. DEVICE STATS (3 clean pill tiles with real Battery, Storage & Wi-Fi)
// -----------------------------------------------------------------------------
@Composable
private fun DeviceStatsWidgetContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    tones: ResolvedWidgetTones,
    onRefreshTelemetry: (() -> Unit)?
) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val telemetry = remember(tick) { DeviceTelemetryManager.readRealTelemetry(context) }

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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = tones.tileBg,
                modifier = Modifier
                    .size(26.dp)
                    .bounceClick {
                        tick += 1
                        onRefreshTelemetry?.invoke()
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh telemetry",
                        tint = tones.accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(
                    icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    value = "${telemetry.batteryPercent}%",
                    label = if (telemetry.isCharging) "Charging" else "Battery",
                    tones = tones,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Rounded.Storage,
                    value = "${telemetry.storagePercent}%",
                    label = telemetry.storageStatusNote,
                    tones = tones,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = if (telemetry.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    value = telemetry.networkLabel,
                    label = "Network",
                    tones = tones,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(tones.tileBg)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = tones.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Battery", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(tones.tileBg)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = tones.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(telemetry.networkLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "${telemetry.storagePercent}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tones: ResolvedWidgetTones,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tones.tileBg)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tones.accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// -----------------------------------------------------------------------------
// 5. COUNTER (Habit Tracker with animated bar and - / + pills)
// -----------------------------------------------------------------------------
@Composable
private fun CounterWidgetContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    tones: ResolvedWidgetTones,
    onBlueprintUpdate: ((WidgetBlueprint) -> Unit)?
) {
    val haptic = LocalHapticFeedback.current
    var count by remember(blueprint.id, blueprint.counterValue) { mutableIntStateOf(blueprint.counterValue) }
    val target = blueprint.counterTarget.coerceAtLeast(1)
    val unit = blueprint.counterUnit.ifBlank { "items" }
    val animProgress by animateFloatAsState(
        targetValue = (count.toFloat() / target).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "CounterBar"
    )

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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(shape = CircleShape, color = tones.container) {
                Text(
                    text = "$unit",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tones.onContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                    fontSize = if (isWide) 34.sp else 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = " / $target",
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            LinearProgressIndicator(
                progress = { animProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = tones.accent,
                trackColor = tones.tileBg,
                strokeCap = StrokeCap.Round
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = tones.tileBg,
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .bounceClick {
                        if (count > 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            count -= 1
                            onBlueprintUpdate?.invoke(
                                blueprint.copy(
                                    counterValue = count,
                                    primaryMetric = "$count / $target $unit",
                                    progress = (count.toFloat() / target).coerceIn(0f, 1f)
                                )
                            )
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = tones.accent,
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .bounceClick {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        count += 1
                        onBlueprintUpdate?.invoke(
                            blueprint.copy(
                                counterValue = count,
                                primaryMetric = "$count / $target $unit",
                                progress = (count.toFloat() / target).coerceIn(0f, 1f)
                            )
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 6. LIVE METRIC (Weather, Crypto, Advice JSON API with spinning refresh)
// -----------------------------------------------------------------------------
@Composable
private fun LiveMetricWidgetContent(
    blueprint: WidgetBlueprint,
    isWide: Boolean,
    tones: ResolvedWidgetTones,
    isRefreshing: Boolean,
    onRefresh: (() -> Unit)?
) {
    val spinTransition = rememberInfiniteTransition(label = "LiveRefreshSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SpinAngle"
    )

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
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (blueprint.subtitle.isNotBlank()) {
                    Text(
                        text = blueprint.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onRefresh != null) {
                Surface(
                    shape = CircleShape,
                    color = tones.container,
                    modifier = Modifier
                        .size(28.dp)
                        .bounceClick(enabled = !isRefreshing, onClick = onRefresh)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh live metric",
                            tint = tones.onContainer,
                            modifier = Modifier
                                .size(15.dp)
                                .graphicsLayer {
                                    rotationZ = if (isRefreshing) spinAngle else 0f
                                }
                        )
                    }
                }
            }
        }

        val metric = blueprint.primaryMetric.ifBlank { "—" }
        val fontSize = when {
            metric.length > 26 -> 15.sp
            metric.length > 12 -> 24.sp
            isWide -> 42.sp
            else -> 32.sp
        }
        Text(
            text = metric,
            style = MaterialTheme.typography.displaySmall.copy(
                fontFeatureSettings = "tnum",
                fontSize = fontSize,
                lineHeight = fontSize * 1.12f
            ),
            fontWeight = FontWeight.Bold,
            color = tones.accent,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(tones.accent)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Live · ${blueprint.lastUpdated}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
