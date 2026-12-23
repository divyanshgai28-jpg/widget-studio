package com.widgetstudio.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class WidgetSize(val label: String, val cellsText: String, val widthDp: Int, val heightDp: Int) {
    SIZE_2X2("Compact", "2x2", 160, 160),
    SIZE_4X2("Wide Tablet", "4x2", 340, 160)
}

@Serializable
enum class WidgetStyle(val label: String, val description: String) {
    SOLID_MATERIAL_YOU("Material You", "Dynamic tonal surface adhering to system Material 3"),
    ONE_UI_FROSTED_GLASS("One UI Frosted Glass", "Translucent glass effect tailored for Samsung Galaxy tablets")
}

@Serializable
enum class AccentPalette(val label: String, val primaryHex: String, val containerHex: String) {
    DYNAMIC("System Dynamic", "#2E6BE6", "#DCE5FD"),
    ONE_UI_BLUE("Samsung Blue", "#0381FE", "#D9ECFF"),
    LAVENDER_SUNSET("One UI Violet", "#7B68EE", "#ECE9FD"),
    MINT_EMERALD("Emerald Mint", "#059669", "#D1FAE5"),
    CORAL_PEACH("Sunset Amber", "#F97316", "#FFEDD5"),
    MIDNIGHT_SLATE("Midnight Slate", "#475569", "#F1F5F9")
}

@Serializable
enum class WidgetType(val displayName: String, val defaultSize: WidgetSize, val defaultTitle: String) {
    TASKS("Tasks & Daily Goals", WidgetSize.SIZE_4X2, "Daily Priorities"),
    FOCUS_TIMER("Pomodoro Focus Timer", WidgetSize.SIZE_2X2, "Focus Session"),
    DEVICE_DASHBOARD("Galaxy Device Status", WidgetSize.SIZE_4X2, "Galaxy Tab S10 FE"),
    DAILY_QUOTE("Quote & Formula", WidgetSize.SIZE_2X2, "Daily Inspiration")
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
    val formattedDate: String = "Wednesday, Dec 23",
    val formattedTime: String = "16:45",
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
    val style: WidgetStyle = WidgetStyle.ONE_UI_FROSTED_GLASS,
    val accent: AccentPalette = AccentPalette.ONE_UI_BLUE,
    val cornerRadiusDp: Int = 26,
    val customText: String = "",
    val showRefreshButton: Boolean = true,
    val showBatteryBadge: Boolean = true,
    val opacityPercent: Int = 85,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)
