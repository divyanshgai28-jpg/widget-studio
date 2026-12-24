package com.widgetstudio.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import java.util.UUID

val Context.dataStore by preferencesDataStore(name = "widget_studio_prefs")

object WidgetStudioDataStore {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val KEY_SLOT_1_JSON = stringPreferencesKey("slot_1_json")
    private val KEY_SLOT_2_JSON = stringPreferencesKey("slot_2_json")
    private val KEY_SLOT_3_JSON = stringPreferencesKey("slot_3_json")
    private val KEY_ACTIVE_SLOT = intPreferencesKey("active_slot_num")
    private val KEY_GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")

    // Legacy keys for backwards-compatibility
    private val KEY_TASKS_JSON = stringPreferencesKey("tasks_json")
    private val KEY_TIMER_JSON = stringPreferencesKey("timer_json")
    private val KEY_DASHBOARD_JSON = stringPreferencesKey("dashboard_json")
    private val KEY_SELECTED_BLUEPRINT_JSON = stringPreferencesKey("selected_blueprint_json")
    private val KEY_ALL_BLUEPRINTS_JSON = stringPreferencesKey("all_blueprints_json")

    val DEFAULT_SLOT_1 = WidgetBlueprint(
        id = "slot_1_default",
        slot = 1,
        archetype = WidgetArchetype.CHECKLIST,
        title = "Daily Priorities",
        subtitle = "Tap items to check off",
        primaryMetric = "2/4 Done",
        progress = 0.5f,
        items = listOf(
            "Review One UI 7 widget guidelines",
            "Test tablet responsive layout",
            "Verify Glance action checkboxes",
            "Polish Material You color tokens"
        ),
        checkedStates = listOf(true, true, false, false),
        accentTone = "PRIMARY",
        surfaceStyle = "SOLID",
        size = WidgetSize.SIZE_4X2,
        cornerRadiusDp = 28,
        lastPrompt = "4 daily priority checklist tasks for tablet development",
        lastUpdated = "10:00"
    )

    val DEFAULT_SLOT_2 = WidgetBlueprint(
        id = "slot_2_default",
        slot = 2,
        archetype = WidgetArchetype.TIMER,
        title = "Focus Session",
        subtitle = "25m deep work sprint",
        primaryMetric = "25:00",
        timerSeconds = 1500,
        timerRemaining = 1500,
        timerRunning = false,
        progress = 1.0f,
        accentTone = "PRIMARY",
        surfaceStyle = "SOLID",
        size = WidgetSize.SIZE_2X2,
        cornerRadiusDp = 28,
        lastPrompt = "25-minute deep focus Pomodoro timer",
        lastUpdated = "10:00"
    )

    val DEFAULT_SLOT_3 = WidgetBlueprint(
        id = "slot_3_default",
        slot = 3,
        archetype = WidgetArchetype.DEVICE_STATS,
        title = "Galaxy Tab S10 FE",
        subtitle = "Live device telemetry",
        primaryMetric = "Optimal",
        accentTone = "TERTIARY",
        surfaceStyle = "GLASS",
        size = WidgetSize.SIZE_4X2,
        cornerRadiusDp = 28,
        lastPrompt = "Tablet device stats widget with battery, storage, and Wi-Fi",
        lastUpdated = "10:00"
    )

    val STARTER_TEMPLATES = listOf(
        WidgetBlueprint(
            id = "starter_quote",
            archetype = WidgetArchetype.QUOTE,
            title = "Daily Insight",
            subtitle = "Morning stoic reflection",
            primaryMetric = "Simplicity is the ultimate sophistication. Form follows thought.",
            quoteAuthor = "Studio Wisdom",
            accentTone = "PRIMARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 28,
            lastPrompt = "Minimal editorial stoic wisdom quote card"
        ),
        DEFAULT_SLOT_2.copy(id = "starter_timer"),
        DEFAULT_SLOT_1.copy(id = "starter_checklist"),
        DEFAULT_SLOT_3.copy(id = "starter_device"),
        WidgetBlueprint(
            id = "starter_counter",
            archetype = WidgetArchetype.COUNTER,
            title = "Hydration Goal",
            subtitle = "Daily water tracker",
            primaryMetric = "5 / 8 cups",
            counterValue = 5,
            counterTarget = 8,
            counterUnit = "cups",
            progress = 0.625f,
            accentTone = "PRIMARY",
            surfaceStyle = "SOLID",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 28,
            lastPrompt = "Daily water hydration counter targeting 8 cups"
        ),
        WidgetBlueprint(
            id = "starter_live_weather",
            archetype = WidgetArchetype.LIVE_METRIC,
            title = "Live Weather",
            subtitle = "Open-Meteo Public API",
            primaryMetric = "22°C",
            accentTone = "TERTIARY",
            surfaceStyle = "GLASS",
            size = WidgetSize.SIZE_2X2,
            cornerRadiusDp = 28,
            apiUrl = "https://api.open-meteo.com/v1/forecast?latitude=28.5355&longitude=77.3910&current_weather=true",
            apiJsonPath = "current_weather.temperature",
            apiUnit = "°C",
            lastPrompt = "Live weather temperature in Greater Noida India using Open-Meteo"
        )
    )

    // Legacy default references
    val DEFAULT_BLUEPRINTS = STARTER_TEMPLATES
    val DEFAULT_TASKS = listOf(
        TaskItem("t1", "Review Samsung One UI 7 Widget Guidelines", isCompleted = true, category = "Design"),
        TaskItem("t2", "Galaxy Tab S10 FE responsive tablet layout test", isCompleted = true, category = "Tablet"),
        TaskItem("t3", "Verify Jetpack Glance action checkboxes in launcher", isCompleted = false, category = "Glance"),
        TaskItem("t4", "Fine-tune Material You dynamic theme tokens", isCompleted = false, category = "Material 3"),
        TaskItem("t5", "Schedule 15-min periodic WorkManager sync", isCompleted = false, category = "Background")
    )

    fun getSlotBlueprint(context: Context, slotNum: Int): Flow<WidgetBlueprint> = context.dataStore.data.map { prefs ->
        val key = when (slotNum) {
            2 -> KEY_SLOT_2_JSON
            3 -> KEY_SLOT_3_JSON
            else -> KEY_SLOT_1_JSON
        }
        val defaultBp = when (slotNum) {
            2 -> DEFAULT_SLOT_2
            3 -> DEFAULT_SLOT_3
            else -> DEFAULT_SLOT_1
        }
        val raw = prefs[key]
        if (raw.isNullOrBlank()) {
            defaultBp
        } else {
            try {
                json.decodeFromString<WidgetBlueprint>(raw).copy(slot = slotNum)
            } catch (_: Exception) {
                defaultBp
            }
        }
    }

    suspend fun saveSlotBlueprint(context: Context, slotNum: Int, blueprint: WidgetBlueprint) {
        val key = when (slotNum) {
            2 -> KEY_SLOT_2_JSON
            3 -> KEY_SLOT_3_JSON
            else -> KEY_SLOT_1_JSON
        }
        context.dataStore.edit { prefs ->
            prefs[key] = json.encodeToString(blueprint.copy(slot = slotNum))
            // Also mirror to selected blueprint for backwards compatibility
            prefs[KEY_SELECTED_BLUEPRINT_JSON] = json.encodeToString(blueprint)
        }
    }

    fun getActiveSlot(context: Context): Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_SLOT] ?: 1
    }

    suspend fun setActiveSlot(context: Context, slotNum: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACTIVE_SLOT] = slotNum.coerceIn(1, 3)
        }
    }

    suspend fun resetSlot(context: Context, slotNum: Int) {
        val defaultBp = when (slotNum) {
            2 -> DEFAULT_SLOT_2
            3 -> DEFAULT_SLOT_3
            else -> DEFAULT_SLOT_1
        }
        saveSlotBlueprint(context, slotNum, defaultBp)
    }

    suspend fun resetAllSlots(context: Context) {
        saveSlotBlueprint(context, 1, DEFAULT_SLOT_1)
        saveSlotBlueprint(context, 2, DEFAULT_SLOT_2)
        saveSlotBlueprint(context, 3, DEFAULT_SLOT_3)
    }

    fun getGeminiApiKey(context: Context): Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_GEMINI_API_KEY] ?: ""
    }

    suspend fun saveGeminiApiKey(context: Context, key: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_GEMINI_API_KEY] = key.trim()
        }
    }

    fun exportBlueprintJson(blueprint: WidgetBlueprint): String {
        return json.encodeToString(blueprint)
    }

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

    fun buildCurrentDashboardState(batteryPercent: Int = 82, isCharging: Boolean = false): DeviceDashboardState {
        // Helper
        return DeviceDashboardState()
    }
}
