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
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetThemeColors
import kotlinx.coroutines.flow.first

class TaskWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val tasks = WidgetStudioDataStore.getTasks(context).first()
        val blueprint = WidgetStudioDataStore.getSelectedBlueprint(context).first()

        provideContent {
            GlanceTheme {
                val completedCount = tasks.count { it.isCompleted }
                val totalCount = tasks.size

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
                        // Header
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = blueprint.title.ifBlank { "Daily Priorities" },
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(themeColors.textPrimary),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = GlanceModifier.defaultWeight()
                            )

                            // Status Pill
                            Box(
                                modifier = GlanceModifier
                                    .cornerRadius(12.dp)
                                    .background(themeColors.cardSurface)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$completedCount/$totalCount done",
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(primaryAccent),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.height(8.dp))

                        // Task List (Interactive items)
                        val displayTasks = tasks.take(4)
                        for (task in displayTasks) {
                            TaskRowItem(
                                task = task,
                                onToggle = actionRunCallback<ToggleTaskActionCallback>(
                                    actionParametersOf(ToggleTaskActionCallback.TaskIdKey to task.id)
                                )
                            )
                            Spacer(modifier = GlanceModifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun TaskRowItem(
        task: TaskItem,
        onToggle: androidx.glance.action.Action
    ) {
        val rowBg = if (task.isCompleted) Color(0x1AFFFFFF) else Color(0x28FFFFFF)
        val titleColor = if (task.isCompleted) Color(0xFF8E95A5) else Color(0xFFFFFFFF)

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(12.dp)
                .background(rowBg)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clickable(onToggle),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CheckBox(
                checked = task.isCompleted,
                onCheckedChange = onToggle,
                modifier = GlanceModifier.size(20.dp)
            )

            Spacer(modifier = GlanceModifier.width(8.dp))

            Text(
                text = task.title,
                style = TextStyle(
                    color = androidx.glance.unit.ColorProvider(titleColor),
                    fontSize = 13.sp,
                    fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )

            // Category tag
            if (!task.isCompleted && task.category.isNotBlank()) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(6.dp)
                        .background(Color(0x330381FE))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = task.category,
                        style = TextStyle(
                            color = androidx.glance.unit.ColorProvider(Color(0xFF82B8FF)),
                            fontSize = 9.sp
                        )
                    )
                }
            }
        }
    }
}

class ToggleTaskActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdKey] ?: return
        WidgetStudioDataStore.toggleTask(context, taskId)
        TaskWidget().update(context, glanceId)
    }

    companion object {
        val TaskIdKey = ActionParameters.Key<String>("task_id")
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()
}
