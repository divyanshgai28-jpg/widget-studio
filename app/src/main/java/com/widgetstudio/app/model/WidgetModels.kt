package com.widgetstudio.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class WidgetSize(val label: String, val cellsText: String, val widthDp: Int, val heightDp: Int) {
    SIZE_2X2("Compact", "2x2", 160, 160),
    SIZE_4X2("Wide", "4x2", 340, 160)
}

@Serializable
enum class WidgetStyle(val label: String, val description: String) {
    SOLID_MATERIAL_YOU("Expressive Peach Solid", "Warm pastel peach surface with Material 3 Expressive tint"),
    ONE_UI_FROSTED_GLASS("Peach Frosted Glass", "Translucent glass effect with warm peach highlights")
}

@Serializable
enum class AccentPalette(val label: String, val primaryHex: String, val containerHex: String) {
    EXPRESSIVE_PEACH("Expressive Peach", "#F96A4A", "#FFDBCF"),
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
    val batteryPercent: Int = 88,
    val isCharging: Boolean = false,
    val greeting: String = "Good afternoon",
    val formattedDate: String = "Thursday, Dec 24",
    val formattedTime: String = "14:50",
    val storagePercent: Int = 42,
    val wifiConnected: Boolean = true
)

@Serializable
data class WidgetBlueprint(
    val id: String,
    val type: WidgetType,
    val title: String,
    val subtitle: String = "",
    val size: WidgetSize = type.defaultSize,
    val style: WidgetStyle = WidgetStyle.SOLID_MATERIAL_YOU,
    val accent: AccentPalette = AccentPalette.EXPRESSIVE_PEACH,
    val cornerRadiusDp: Int = 28,
    val customText: String = "",
    val showRefreshButton: Boolean = true,
    val showBatteryBadge: Boolean = true,
    val opacityPercent: Int = 85,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

data class WidgetThemeColors(
    val bgColor: androidx.compose.ui.graphics.Color,
    val cardSurface: androidx.compose.ui.graphics.Color,
    val textPrimary: androidx.compose.ui.graphics.Color,
    val textSecondary: androidx.compose.ui.graphics.Color
)
