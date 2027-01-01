package com.widgetstudio.app.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class AppThemeMode(val label: String, val subtitle: String) {
    AURORA("Aurora", "Signature iris pearl & obsidian"),
    PEACH("Peach", "Warm Google expressive peach"),
    DYNAMIC("Monet", "Matches system wallpaper")
}

@Serializable
enum class WidgetArchetype(val displayName: String, val shortDesc: String, val iconSymbol: String) {
    CHECKLIST("Tasks", "Interactive checklist", "✓"),
    TIMER("Focus", "Countdown sprint timer", "⏱"),
    QUOTE("Quote", "Daily reflection card", "❝"),
    DEVICE_STATS("Device", "Battery, storage & Wi-Fi", "⚡"),
    COUNTER("Habit", "Tap + / − progress", "◎"),
    LIVE_METRIC("Live", "Real-time public JSON", "✦")
}

@Serializable
enum class WidgetSize(val label: String, val cellsText: String, val widthDp: Int, val heightDp: Int) {
    SIZE_2X2("Compact", "2×2", 180, 176),
    SIZE_4X2("Wide", "4×2", 340, 176)
}

@Serializable
enum class WidgetStyle(val label: String, val description: String) {
    SOLID_MATERIAL_YOU("Solid Material You", "Clean dynamic surface with Material You Monet tint"),
    ONE_UI_FROSTED_GLASS("One UI Frosted Glass", "Translucent glass blur tailored for Samsung One UI")
}

@Serializable
enum class AccentPalette(val label: String, val primaryHex: String, val containerHex: String) {
    EXPRESSIVE_PEACH("Primary Peach", "#F96A4A", "#FFDBCF"),
    WARM_CORAL("Warm Coral", "#FF686B", "#FFE5E6"),
    APRICOT_CREAM("Apricot Cream", "#FA8C68", "#FFF0EA"),
    EMERALD_MINT("Mint Sage", "#0D7A5F", "#D5F5EA"),
    LAVENDER_DREAM("Lavender", "#5B43D6", "#EBE6FF"),
    MIDNIGHT_SLATE("Warm Slate", "#1A162B", "#ECE9F5")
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
    val formattedDate: String = "Friday, Jan 1",
    val formattedTime: String = "10:00",
    val storagePercent: Int = 41,
    val wifiConnected: Boolean = true,
    val networkLabel: String = "Wi-Fi 6",
    val batteryStatusNote: String = "Optimal",
    val storageStatusNote: String = "Free"
)

@Serializable
data class ChatEntry(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val modelTag: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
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
    val timerTargetEndMillis: Long = 0L,
    val counterValue: Int = 4,
    val counterTarget: Int = 8,
    val counterUnit: String = "cups",
    val progress: Float? = null,
    val items: List<String> = emptyList(),
    val checkedStates: List<Boolean> = emptyList(),
    val accentTone: String = "PRIMARY", // PRIMARY, SECONDARY, TERTIARY, ERROR
    val surfaceStyle: String = "SOLID",
    val size: WidgetSize = WidgetSize.SIZE_4X2,
    val cornerRadiusDp: Int = 26,
    val customText: String = "",
    val apiUrl: String? = null,
    val apiJsonPath: String? = null,
    val apiUnit: String? = null,
    val lastPrompt: String = "",
    val lastUpdated: String = "Just now",
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
    val generatedBy: String = ""
) {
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
        get() = WidgetStyle.SOLID_MATERIAL_YOU

    val accent: AccentPalette
        get() = when (accentTone.uppercase()) {
            "SECONDARY" -> AccentPalette.MIDNIGHT_SLATE
            "TERTIARY" -> AccentPalette.EMERALD_MINT
            "ERROR" -> AccentPalette.WARM_CORAL
            else -> AccentPalette.EXPRESSIVE_PEACH
        }

    fun effectiveTimerRemaining(nowMillis: Long = System.currentTimeMillis()): Int {
        return if (timerRunning && timerTargetEndMillis > 0L) {
            ((timerTargetEndMillis - nowMillis) / 1000L).toInt().coerceAtLeast(0)
        } else {
            timerRemaining.takeIf { it >= 0 } ?: (timerSeconds?.takeIf { it > 0 } ?: 1500)
        }
    }
}

data class WidgetThemeColors(
    val bgColor: Color,
    val cardSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color
)
