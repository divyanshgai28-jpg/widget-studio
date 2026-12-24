package com.widgetstudio.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.model.AccentPalette
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetType

@Composable
fun LiveWidgetCard(
    blueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    modifier: Modifier = Modifier,
    onToggleTask: (String) -> Unit = {},
    onToggleTimer: () -> Unit = {},
    onResetTimer: () -> Unit = {},
    onRefreshDashboard: () -> Unit = {}
) {
    val cornerRadius = blueprint.cornerRadiusDp.dp
    val shape = RoundedCornerShape(cornerRadius)

    val primaryColor = try {
        Color(android.graphics.Color.parseColor(blueprint.accent.primaryHex))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()

    val (cardBg, borderStroke, contentColor) = when (blueprint.style) {
        WidgetStyle.SOLID_MATERIAL_YOU -> {
            val bgBrush = if (isDark) {
                Brush.verticalGradient(listOf(Color(0xFF2D1F1A), Color(0xFF231612)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFFFF2EC), Color(0xFFFCE5DB)))
            }
            Triple(
                bgBrush,
                BorderStroke(
                    1.5.dp,
                    if (isDark) Color(0xFF5A392F) else Color(0xFFFFCCBA)
                ),
                if (isDark) Color(0xFFFCECE6) else Color(0xFF3E150A)
            )
        }
        WidgetStyle.ONE_UI_FROSTED_GLASS -> {
            val glassBrush = if (isDark) {
                Brush.verticalGradient(listOf(Color(0xE62A1B16), Color(0xCC1A100C)))
            } else {
                Brush.verticalGradient(listOf(Color(0xF2FFFFFF), Color(0xEBFFF0EA)))
            }
            Triple(
                glassBrush,
                BorderStroke(
                    1.dp,
                    if (isDark) Color(0x40FFB59D) else Color(0x99FFDBCF)
                ),
                if (isDark) Color(0xFFFCECE6) else Color(0xFF2F1208)
            )
        }
    }

    Surface(
        modifier = modifier
            .shadow(elevation = 10.dp, shape = shape, spotColor = primaryColor.copy(alpha = 0.25f)),
        shape = shape,
        color = Color.Transparent,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    when (cardBg) {
                        is Color -> Modifier.background(cardBg)
                        is Brush -> Modifier.background(cardBg)
                        else -> Modifier.background(Color(0xFF1E222D))
                    }
                )
                .padding(14.dp)
        ) {
            when (blueprint.type) {
                WidgetType.TASKS -> TasksWidgetContent(
                    blueprint = blueprint,
                    tasks = tasks,
                    primaryColor = primaryColor,
                    contentColor = contentColor,
                    onToggleTask = onToggleTask
                )
                WidgetType.FOCUS_TIMER -> FocusTimerWidgetContent(
                    blueprint = blueprint,
                    timerState = timerState,
                    primaryColor = primaryColor,
                    contentColor = contentColor,
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer
                )
                WidgetType.DEVICE_DASHBOARD -> DeviceDashboardWidgetContent(
                    blueprint = blueprint,
                    dashboardState = dashboardState,
                    primaryColor = primaryColor,
                    contentColor = contentColor,
                    onRefreshDashboard = onRefreshDashboard
                )
                WidgetType.DAILY_QUOTE -> DailyQuoteWidgetContent(
                    blueprint = blueprint,
                    primaryColor = primaryColor,
                    contentColor = contentColor
                )
            }
        }
    }
}

@Composable
private fun TasksWidgetContent(
    blueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    primaryColor: Color,
    contentColor: Color,
    onToggleTask: (String) -> Unit
) {
    val completedCount = tasks.count { it.isCompleted }
    val isWide = blueprint.size == WidgetSize.SIZE_4X2
    val maxItems = if (isWide) 4 else 2

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = blueprint.title.ifBlank { "Daily Priorities" },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(primaryColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$completedCount/${tasks.size} Done",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tasks.take(maxItems).forEach { task ->
                val rowBg = if (task.isCompleted) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.10f)
                val taskTextColor by animateColorAsState(
                    targetValue = if (task.isCompleted) contentColor.copy(alpha = 0.5f) else contentColor,
                    label = "task_text_color"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(rowBg)
                        .clickable { onToggleTask(task.id) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { onToggleTask(task.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = primaryColor,
                            uncheckedColor = contentColor.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = task.title,
                        fontSize = 12.sp,
                        fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                        color = taskTextColor,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusTimerWidgetContent(
    blueprint: WidgetBlueprint,
    timerState: FocusTimerState,
    primaryColor: Color,
    contentColor: Color,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit
) {
    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", mins, secs)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = blueprint.title.ifBlank { "Focus Session" },
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (timerState.isRunning) Color(0xFF10B981).copy(alpha = 0.2f)
                        else Color.White.copy(alpha = 0.12f)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (timerState.isRunning) "ACTIVE" else "IDLE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (timerState.isRunning) Color(0xFF34D399) else contentColor.copy(alpha = 0.7f)
                )
            }
        }

        Text(
            text = timeFormatted,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleTimer,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
            ) {
                Icon(
                    imageVector = if (timerState.isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = "Toggle Timer",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onResetTimer,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Timer",
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun DeviceDashboardWidgetContent(
    blueprint: WidgetBlueprint,
    dashboardState: DeviceDashboardState,
    primaryColor: Color,
    contentColor: Color,
    onRefreshDashboard: () -> Unit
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
            Column {
                Text(
                    text = blueprint.title.ifBlank { "Galaxy Tab S10 FE" },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = "${dashboardState.greeting} • ${dashboardState.formattedDate}",
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.7f)
                )
            }

            IconButton(
                onClick = onRefreshDashboard,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Device Metrics",
                    tint = primaryColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                title = "BATTERY",
                value = "${dashboardState.batteryPercent}%",
                badge = if (dashboardState.isCharging) "⚡ Charging" else "Optimal",
                accent = if (dashboardState.batteryPercent > 20) Color(0xFF10B981) else Color(0xFFEF4444),
                contentColor = contentColor,
                modifier = Modifier.weight(1f)
            )

            MetricTile(
                title = "STORAGE",
                value = "${dashboardState.storagePercent}%",
                badge = "Fast UFS",
                accent = primaryColor,
                contentColor = contentColor,
                modifier = Modifier.weight(1f)
            )

            MetricTile(
                title = "NETWORK",
                value = if (dashboardState.wifiConnected) "Wi-Fi 6" else "Offline",
                badge = "5 GHz",
                accent = primaryColor,
                contentColor = contentColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    badge: String,
    accent: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor.copy(alpha = 0.5f)
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = badge,
                fontSize = 9.sp,
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun DailyQuoteWidgetContent(
    blueprint: WidgetBlueprint,
    primaryColor: Color,
    contentColor: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = blueprint.title.ifBlank { "Daily Formula" },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor
        )

        Text(
            text = blueprint.customText.ifBlank {
                "“Simplicity is the ultimate sophistication. Master the craft before seeking complexity.”"
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = contentColor,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = "— Studio Wisdom",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.End)
        )
    }
}
