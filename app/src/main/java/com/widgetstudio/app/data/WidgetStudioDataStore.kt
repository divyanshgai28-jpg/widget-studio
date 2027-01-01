package com.widgetstudio.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.widgetstudio.app.model.AppThemeMode
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore by preferencesDataStore(name = "widget_studio_prefs")

object WidgetStudioDataStore {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
        encodeDefaults = true
    }

    private val KEY_SLOT_1_JSON = stringPreferencesKey("slot_1_json")
    private val KEY_SLOT_2_JSON = stringPreferencesKey("slot_2_json")
    private val KEY_SLOT_3_JSON = stringPreferencesKey("slot_3_json")
    private val KEY_ACTIVE_SLOT = intPreferencesKey("active_slot_num")
    private val KEY_GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
    private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    private val KEY_RECENT_BLUEPRINTS_JSON = stringPreferencesKey("recent_blueprints_json")
    private val KEY_FAVORITES_JSON = stringPreferencesKey("favorites_json")

    // Legacy keys retained for backwards-compatibility with standalone widgets
    private val KEY_TASKS_JSON = stringPreferencesKey("tasks_json")
    private val KEY_TIMER_JSON = stringPreferencesKey("timer_json")
    private val KEY_SELECTED_BLUEPRINT_JSON = stringPreferencesKey("selected_blueprint_json")

    val DEFAULT_SLOT_1 = WidgetBlueprint(
        id = "slot_1_default",
        slot = 1,
        archetype = WidgetArchetype.CHECKLIST,
        title = "Daily Priorities",
        subtitle = "Tap to check off tasks",
        primaryMetric = "2/4 Done",
        progress = 0.5f,
        items = listOf(
            "Plan morning deep-work sprint",
            "Review notes for standup",
            "Evening walk & hydration",
            "Read 20 pages before sleep"
        ),
        checkedStates = listOf(true, true, false, false),
        accentTone = "PRIMARY",
        surfaceStyle = "SOLID",
        size = WidgetSize.SIZE_4X2,
        cornerRadiusDp = 26,
        lastPrompt = "Create a daily priorities checklist with 4 tasks",
        lastUpdated = "Ready"
    )

    val DEFAULT_SLOT_2 = WidgetBlueprint(
        id = "slot_2_default",
        slot = 2,
        archetype = WidgetArchetype.TIMER,
        title = "Focus Sprint",
        subtitle = "Deep work timer",
        primaryMetric = "25:00",
        timerSeconds = 1500,
        timerRemaining = 1500,
        timerRunning = false,
        progress = 1.0f,
        accentTone = "ERROR",
        surfaceStyle = "SOLID",
        size = WidgetSize.SIZE_2X2,
        cornerRadiusDp = 26,
        lastPrompt = "Create a 25-minute Pomodoro focus timer widget",
        lastUpdated = "Ready"
    )

    val DEFAULT_SLOT_3 = WidgetBlueprint(
        id = "slot_3_default",
        slot = 3,
        archetype = WidgetArchetype.DEVICE_STATS,
        title = "Device Glance",
        subtitle = "Battery, storage & Wi-Fi",
        primaryMetric = "Optimal",
        accentTone = "TERTIARY",
        surfaceStyle = "SOLID",
        size = WidgetSize.SIZE_4X2,
        cornerRadiusDp = 26,
        lastPrompt = "Create a live device status widget with battery, storage, and Wi-Fi",
        lastUpdated = "Live"
    )

    val STARTER_TEMPLATES = listOf(
        WidgetBlueprint(
            id = "starter_weather",
            archetype = WidgetArchetype.LIVE_METRIC,
            title = "Live Weather",
            subtitle = "New Delhi · Open-Meteo",
            primaryMetric = "24°C",
            accentTone = "PRIMARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 26,
            apiUrl = "https://api.open-meteo.com/v1/forecast?latitude=28.6139&longitude=77.2090&current_weather=true",
            apiJsonPath = "current_weather.temperature",
            apiUnit = "°C",
            lastPrompt = "Live weather temperature in New Delhi using Open-Meteo API",
            lastUpdated = "Tap ↻"
        ),
        WidgetBlueprint(
            id = "starter_checklist",
            archetype = WidgetArchetype.CHECKLIST,
            title = "Daily Priorities",
            subtitle = "Interactive task list",
            primaryMetric = "1/4 Done",
            progress = 0.25f,
            items = listOf(
                "Finish design review",
                "Reply to team messages",
                "30-minute workout",
                "Prepare tomorrow's list"
            ),
            checkedStates = listOf(true, false, false, false),
            accentTone = "PRIMARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_4X2,
            cornerRadiusDp = 26,
            lastPrompt = "Clean daily priorities checklist widget with 4 short tasks"
        ),
        WidgetBlueprint(
            id = "starter_timer",
            archetype = WidgetArchetype.TIMER,
            title = "Focus Sprint",
            subtitle = "25 min Pomodoro",
            primaryMetric = "25:00",
            timerSeconds = 1500,
            timerRemaining = 1500,
            timerRunning = false,
            progress = 1.0f,
            accentTone = "ERROR",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 26,
            lastPrompt = "Minimal 25-minute Pomodoro study timer widget"
        ),
        WidgetBlueprint(
            id = "starter_quote",
            archetype = WidgetArchetype.QUOTE,
            title = "Daily Stoic",
            subtitle = "Morning reflection",
            primaryMetric = "You have power over your mind — not outside events. Realize this, and you will find strength.",
            quoteAuthor = "Marcus Aurelius",
            accentTone = "SECONDARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_4X2,
            cornerRadiusDp = 26,
            lastPrompt = "Calm stoic quote widget featuring Marcus Aurelius"
        ),
        WidgetBlueprint(
            id = "starter_hydration",
            archetype = WidgetArchetype.COUNTER,
            title = "Hydration",
            subtitle = "Daily water goal",
            primaryMetric = "5 / 8 cups",
            counterValue = 5,
            counterTarget = 8,
            counterUnit = "cups",
            progress = 0.625f,
            accentTone = "TERTIARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 26,
            lastPrompt = "Daily water intake habit counter targeting 8 cups"
        ),
        WidgetBlueprint(
            id = "starter_device",
            archetype = WidgetArchetype.DEVICE_STATS,
            title = "Device Glance",
            subtitle = "Real-time hardware stats",
            primaryMetric = "Optimal",
            accentTone = "TERTIARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_4X2,
            cornerRadiusDp = 26,
            lastPrompt = "Real-time battery, storage, and Wi-Fi status widget"
        ),
        WidgetBlueprint(
            id = "starter_btc",
            archetype = WidgetArchetype.LIVE_METRIC,
            title = "Bitcoin Spot",
            subtitle = "CoinGecko live feed",
            primaryMetric = "$95,000",
            accentTone = "TERTIARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 26,
            apiUrl = "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd",
            apiJsonPath = "bitcoin.usd",
            apiUnit = "$",
            lastPrompt = "Live Bitcoin price widget in USD using CoinGecko",
            lastUpdated = "Tap ↻"
        )
    )

    val DEFAULT_BLUEPRINTS = STARTER_TEMPLATES
    val DEFAULT_TASKS = listOf(
        TaskItem("t1", "Plan morning deep-work sprint", isCompleted = true, category = "Focus"),
        TaskItem("t2", "Review notes for standup", isCompleted = true, category = "Work"),
        TaskItem("t3", "Verify home screen widgets", isCompleted = false, category = "Studio"),
        TaskItem("t4", "Evening walk & hydration", isCompleted = false, category = "Health")
    )

    fun getOnboardingDone(context: Context): Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_DONE] ?: false
    }

    suspend fun setOnboardingDone(context: Context, done: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_DONE] = done
        }
    }

    fun getThemeMode(context: Context): Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_THEME_MODE]
        try {
            if (raw.isNullOrBlank()) AppThemeMode.AURORA else AppThemeMode.valueOf(raw)
        } catch (_: Exception) {
            AppThemeMode.AURORA
        }
    }

    suspend fun setThemeMode(context: Context, mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    fun getSlotBlueprint(context: Context, slotNum: Int): Flow<WidgetBlueprint> = context.dataStore.data.map { prefs ->
        val key = slotKeyFor(slotNum)
        val defaultBp = defaultSlotFor(slotNum)
        val raw = prefs[key]
        if (raw.isNullOrBlank()) {
            defaultBp
        } else {
            try {
                json.decodeFromString<WidgetBlueprint>(raw).copy(slot = slotNum, surfaceStyle = "SOLID")
            } catch (_: Exception) {
                defaultBp
            }
        }
    }

    suspend fun saveSlotBlueprint(context: Context, slotNum: Int, blueprint: WidgetBlueprint) {
        val safeSlot = slotNum.coerceIn(1, 3)
        val key = slotKeyFor(safeSlot)
        val normalized = blueprint.copy(slot = safeSlot, surfaceStyle = "SOLID")
        context.dataStore.edit { prefs ->
            prefs[key] = json.encodeToString(normalized)
            prefs[KEY_SELECTED_BLUEPRINT_JSON] = json.encodeToString(normalized)
        }
    }

    fun getActiveSlot(context: Context): Flow<Int> = context.dataStore.data.map { prefs ->
        (prefs[KEY_ACTIVE_SLOT] ?: 1).coerceIn(1, 3)
    }

    suspend fun setActiveSlot(context: Context, slotNum: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACTIVE_SLOT] = slotNum.coerceIn(1, 3)
        }
    }

    suspend fun resetSlot(context: Context, slotNum: Int) {
        saveSlotBlueprint(context, slotNum, defaultSlotFor(slotNum))
    }

    fun getRecentBlueprints(context: Context): Flow<List<WidgetBlueprint>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_RECENT_BLUEPRINTS_JSON]
        if (raw.isNullOrBlank()) emptyList() else {
            try {
                json.decodeFromString<List<WidgetBlueprint>>(raw)
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    suspend fun recordRecentBlueprint(context: Context, blueprint: WidgetBlueprint) {
        context.dataStore.edit { prefs ->
            val current = decodeBlueprintList(prefs[KEY_RECENT_BLUEPRINTS_JSON])
            val updated = (listOf(blueprint) + current.filterNot { it.id == blueprint.id || (it.title == blueprint.title && it.archetype == blueprint.archetype && it.lastPrompt == blueprint.lastPrompt) })
                .take(12)
            prefs[KEY_RECENT_BLUEPRINTS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun clearRecentBlueprints(context: Context) {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_RECENT_BLUEPRINTS_JSON)
        }
    }

    fun getFavoriteBlueprints(context: Context): Flow<List<WidgetBlueprint>> = context.dataStore.data.map { prefs ->
        decodeBlueprintList(prefs[KEY_FAVORITES_JSON])
    }

    suspend fun toggleFavoriteBlueprint(context: Context, blueprint: WidgetBlueprint): Boolean {
        var isNowFavorite = false
        context.dataStore.edit { prefs ->
            val current = decodeBlueprintList(prefs[KEY_FAVORITES_JSON])
            val existing = current.any { it.id == blueprint.id }
            val updated = if (existing) {
                isNowFavorite = false
                current.filterNot { it.id == blueprint.id }
            } else {
                isNowFavorite = true
                (listOf(blueprint) + current).take(20)
            }
            prefs[KEY_FAVORITES_JSON] = json.encodeToString(updated)
        }
        return isNowFavorite
    }

    fun getGeminiApiKey(context: Context): Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_GEMINI_API_KEY] ?: ""
    }

    suspend fun saveGeminiApiKey(context: Context, key: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_GEMINI_API_KEY] = key.trim()
        }
    }

    fun exportBlueprintJson(blueprint: WidgetBlueprint): String = json.encodeToString(blueprint)

    // Legacy helpers
    fun getSelectedBlueprint(context: Context): Flow<WidgetBlueprint> = getSlotBlueprint(context, 1)

    suspend fun saveSelectedBlueprint(context: Context, blueprint: WidgetBlueprint) {
        saveSlotBlueprint(context, blueprint.slot.coerceIn(1, 3), blueprint)
    }

    fun getAllBlueprints(context: Context): Flow<List<WidgetBlueprint>> = context.dataStore.data.map {
        STARTER_TEMPLATES
    }

    fun getTasks(context: Context): Flow<List<TaskItem>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_TASKS_JSON]
        if (raw.isNullOrBlank()) DEFAULT_TASKS else {
            try { json.decodeFromString(raw) } catch (_: Exception) { DEFAULT_TASKS }
        }
    }

    suspend fun saveTasks(context: Context, tasks: List<TaskItem>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TASKS_JSON] = json.encodeToString(tasks)
        }
    }

    suspend fun toggleTask(context: Context, taskId: String) {
        context.dataStore.edit { prefs ->
            val raw = prefs[KEY_TASKS_JSON]
            val currentList: List<TaskItem> = if (raw.isNullOrBlank()) DEFAULT_TASKS else {
                try { json.decodeFromString(raw) } catch (_: Exception) { DEFAULT_TASKS }
            }
            val updated = currentList.map { task ->
                if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
            }
            prefs[KEY_TASKS_JSON] = json.encodeToString(updated)
        }
    }

    fun getTimerState(context: Context): Flow<FocusTimerState> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_TIMER_JSON]
        if (raw.isNullOrBlank()) FocusTimerState() else {
            try { json.decodeFromString(raw) } catch (_: Exception) { FocusTimerState() }
        }
    }

    suspend fun saveTimerState(context: Context, state: FocusTimerState) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TIMER_JSON] = json.encodeToString(state)
        }
    }

    suspend fun toggleTimerRunning(context: Context) {
        context.dataStore.edit { prefs ->
            val raw = prefs[KEY_TIMER_JSON]
            val current: FocusTimerState = if (raw.isNullOrBlank()) FocusTimerState() else {
                try { json.decodeFromString(raw) } catch (_: Exception) { FocusTimerState() }
            }
            val updated = current.copy(isRunning = !current.isRunning)
            prefs[KEY_TIMER_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun resetTimer(context: Context) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TIMER_JSON] = json.encodeToString(FocusTimerState())
        }
    }

    fun getDashboardState(context: Context): Flow<DeviceDashboardState> = context.dataStore.data.map {
        DeviceTelemetryManager.readRealTelemetry(context)
    }

    suspend fun refreshDashboardState(context: Context, batteryPercent: Int = 82, isCharging: Boolean = false) {
        // Real-time telemetry is read directly from DeviceTelemetryManager
    }

    private fun slotKeyFor(slotNum: Int) = when (slotNum) {
        2 -> KEY_SLOT_2_JSON
        3 -> KEY_SLOT_3_JSON
        else -> KEY_SLOT_1_JSON
    }

    private fun defaultSlotFor(slotNum: Int) = when (slotNum) {
        2 -> DEFAULT_SLOT_2
        3 -> DEFAULT_SLOT_3
        else -> DEFAULT_SLOT_1
    }

    private fun decodeBlueprintList(raw: String?): List<WidgetBlueprint> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString<List<WidgetBlueprint>>(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }
}
