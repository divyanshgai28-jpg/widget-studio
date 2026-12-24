package com.widgetstudio.app.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class WidgetArchetype(val displayName: String, val shortDesc: String, val iconSymbol: String) {
    CHECKLIST("Tasks & Goals", "Interactive Checklist", "✓"),
    TIMER("Focus & Flow", "Pomodoro & Timers", "⏱"),
    QUOTE("Daily Brief", "Quotes & Affirmations", "❝"),
    DEVICE_STATS("Device Glance", "Battery & System", "⚡"),
    COUNTER("Habit Counter", "Tap + / − Goals", "💧"),
    LIVE_METRIC("Live API Metric", "Weather & Markets", "🌐")
}

@Serializable
enum class WidgetSize(val label: String, val cellsText: String, val widthDp: Int, val heightDp: Int) {
    SIZE_2X2("Compact", "2x2", 160, 160),
    SIZE_4X2("Wide", "4x2", 340, 160)
}

@Serializable
enum class WidgetStyle(val label: String, val description: String) {
    SOLID_MATERIAL_YOU("Solid Material You", "Clean dynamic surface with Material You Monet tint"),
    ONE_UI_FROSTED_GLASS("One UI Frosted Glass", "Translucent glass blur tailored for Samsung One UI")
}

@Serializable
enum class AccentPalette(val label: String, val primaryHex: String, val containerHex: String) {
    EXPRESSIVE_PEACH("Primary Peach", "#F96A4A", "#FFDBCF"),
    WARM_CORAL("Warm Coral", "#FF7A59", "#FFE4DC"),
    APRICOT_CREAM("Apricot Cream", "#FA8C68", "#FFF0EA"),
    EMERALD_MINT("Mint Sage", "#059669", "#D1FAE5"),
    LAVENDER_DREAM("Lavender", "#8B5CF6", "#EDE9FE"),
    MIDNIGHT_SLATE("Warm Slate", "#4E3E39", "#F5EBE6")
}

@Serializable
enum class WidgetType(val displayName: String, val defaultSize: WidgetSize, val defaultTitle: String) {
    TASKS("Tasks & Goals", WidgetSize.SIZE_4X2, "Daily Priorities"),
    FOCUS_TIMER("Focus Timer", WidgetSize.SIZE_2X2, "Focus Session"),
    DEVICE_DASHBOARD("Galaxy Device Status", WidgetSize.SIZE_4X2, "Galaxy Tab S10 FE"),
    DAILY_QUOTE("Daily Brief & Quote", WidgetSize.SIZE_2X2, "Daily Inspiration")
}

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val isCompleted: Boolean = false,
    val category: String = "General"
)

@Serializable
data class FocusTimerState(
    val totalDurationMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val sessionType: String = "Focus",
    val completedSessions: Int = 3
)

@Serializable
data class DeviceDashboardState(
    val batteryPercent: Int = 82,
    val isCharging: Boolean = false,
    val greeting: String = "Good afternoon",
    val formattedDate: String = "Thursday, Dec 24",
    val formattedTime: String = "16:40",
    val storagePercent: Int = 41,
    val wifiConnected: Boolean = true,
    val networkLabel: String = "Wi-Fi 6",
    val batteryStatusNote: String = "Optimal",
    val storageStatusNote: String = "Fast UFS"
)

@Serializable
data class WidgetBlueprint(
    val id: String = UUID.randomUUID().toString(),
    val slot: Int = 1,
    val archetype: WidgetArchetype = WidgetArchetype.CHECKLIST,
    val title: String,
    val subtitle: String = "",
    val primaryMetric: String = "",
    val quoteAuthor: String? = null,
    val timerSeconds: Int? = 1500,
    val timerRemaining: Int = 1500,
    val timerRunning: Boolean = false,
    val counterValue: Int = 4,
    val counterTarget: Int = 8,
    val counterUnit: String = "cups",
    val progress: Float? = null,
    val items: List<String> = emptyList(),
    val checkedStates: List<Boolean> = emptyList(),
    val accentTone: String = "PRIMARY", // PRIMARY, SECONDARY, TERTIARY, ERROR
    val surfaceStyle: String = "SOLID", // SOLID, GLASS
    val size: WidgetSize = WidgetSize.SIZE_4X2,
    val cornerRadiusDp: Int = 28,
    val customText: String = "",
    val apiUrl: String? = null,
    val apiJsonPath: String? = null,
    val apiUnit: String? = null,
    val lastPrompt: String = "",
    val lastUpdated: String = "Just now",
    val lastUpdatedMillis: Long = System.currentTimeMillis()
) {
    // Backwards-compatibility helpers for existing widgets
    val type: WidgetType
        get() = when (archetype) {
            WidgetArchetype.CHECKLIST -> WidgetType.TASKS
            WidgetArchetype.TIMER -> WidgetType.FOCUS_TIMER
            WidgetArchetype.DEVICE_STATS -> WidgetType.DEVICE_DASHBOARD
            WidgetArchetype.QUOTE -> WidgetType.DAILY_QUOTE
            WidgetArchetype.COUNTER -> WidgetType.TASKS
            WidgetArchetype.LIVE_METRIC -> WidgetType.DEVICE_DASHBOARD
        }

    val style: WidgetStyle
        get() = if (surfaceStyle.equals("GLASS", ignoreCase = true)) {
            WidgetStyle.ONE_UI_FROSTED_GLASS
        } else {
            WidgetStyle.SOLID_MATERIAL_YOU
        }

    val accent: AccentPalette
        get() = when (accentTone.uppercase()) {
            "SECONDARY" -> AccentPalette.MIDNIGHT_SLATE
            "TERTIARY" -> AccentPalette.EMERALD_MINT
            "ERROR" -> AccentPalette.WARM_CORAL
            else -> AccentPalette.EXPRESSIVE_PEACH
        }
}

data class WidgetThemeColors(
    val bgColor: Color,
    val cardSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color
)
