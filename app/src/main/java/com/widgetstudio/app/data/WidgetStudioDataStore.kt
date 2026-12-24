package com.widgetstudio.app.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.widgetstudio.app.model.AccentPalette
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val Context.dataStore by preferencesDataStore(name = "widget_studio_prefs")

object WidgetStudioDataStore {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val KEY_TASKS_JSON = stringPreferencesKey("tasks_json")
    private val KEY_TIMER_JSON = stringPreferencesKey("timer_json")
    private val KEY_DASHBOARD_JSON = stringPreferencesKey("dashboard_json")
    private val KEY_SELECTED_BLUEPRINT_JSON = stringPreferencesKey("selected_blueprint_json")
    private val KEY_ALL_BLUEPRINTS_JSON = stringPreferencesKey("all_blueprints_json")
    private val KEY_GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")

    val DEFAULT_TASKS = listOf(
        TaskItem("t1", "Review Samsung One UI 7 Widget Guidelines", isCompleted = true, category = "Design"),
        TaskItem("t2", "Galaxy Tab S10 FE responsive tablet layout test", isCompleted = true, category = "Tablet"),
        TaskItem("t3", "Verify Jetpack Glance action checkboxes in launcher", isCompleted = false, category = "Glance"),
        TaskItem("t4", "Fine-tune Material You dynamic theme tokens", isCompleted = false, category = "Material 3"),
        TaskItem("t5", "Schedule 15-min periodic WorkManager sync", isCompleted = false, category = "Background")
    )

    val DEFAULT_BLUEPRINTS = listOf(
        WidgetBlueprint(
            id = "template_quote",
            type = WidgetType.DAILY_QUOTE,
            title = "Daily Insight",
            subtitle = "Mindset & Growth",
            size = WidgetSize.SIZE_2X2,
            style = WidgetStyle.SOLID_MATERIAL_YOU,
            accent = AccentPalette.EXPRESSIVE_PEACH,
            cornerRadiusDp = 28,
            customText = "Simplicity is the ultimate sophistication. Form follows thought."
        ),
        WidgetBlueprint(
            id = "template_focus",
            type = WidgetType.FOCUS_TIMER,
            title = "Focus Session",
            subtitle = "Deep Work Mode",
            size = WidgetSize.SIZE_2X2,
            style = WidgetStyle.SOLID_MATERIAL_YOU,
            accent = AccentPalette.WARM_CORAL,
            cornerRadiusDp = 28,
            customText = "25 min focus interval"
        ),
        WidgetBlueprint(
            id = "template_tasks",
            type = WidgetType.TASKS,
            title = "Daily Priorities",
            subtitle = "Galaxy Tab Workspace",
            size = WidgetSize.SIZE_4X2,
            style = WidgetStyle.SOLID_MATERIAL_YOU,
            accent = AccentPalette.APRICOT_CREAM,
            cornerRadiusDp = 28,
            customText = "5 goals tracked today"
        ),
        WidgetBlueprint(
            id = "template_dashboard",
            type = WidgetType.DEVICE_DASHBOARD,
            title = "Galaxy Tab S10 FE",
            subtitle = "Battery & Clock Hub",
            size = WidgetSize.SIZE_4X2,
            style = WidgetStyle.ONE_UI_FROSTED_GLASS,
            accent = AccentPalette.EXPRESSIVE_PEACH,
            cornerRadiusDp = 28,
            customText = "Battery 88% • All systems optimal"
        )
    )

    fun getTasks(context: Context): Flow<List<TaskItem>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_TASKS_JSON]
        if (raw.isNullOrBlank()) {
            DEFAULT_TASKS
        } else {
            try {
                json.decodeFromString(raw)
            } catch (e: Exception) {
                DEFAULT_TASKS
            }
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
            val currentList: List<TaskItem> = if (raw.isNullOrBlank()) {
                DEFAULT_TASKS
            } else {
                try { json.decodeFromString(raw) } catch (e: Exception) { DEFAULT_TASKS }
            }
            val updated = currentList.map { task ->
                if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
            }
            prefs[KEY_TASKS_JSON] = json.encodeToString(updated)
        }
    }

    fun getTimerState(context: Context): Flow<FocusTimerState> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_TIMER_JSON]
        if (raw.isNullOrBlank()) {
            FocusTimerState()
        } else {
            try { json.decodeFromString(raw) } catch (e: Exception) { FocusTimerState() }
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
                try { json.decodeFromString(raw) } catch (e: Exception) { FocusTimerState() }
            }
            val updated = current.copy(isRunning = !current.isRunning)
            prefs[KEY_TIMER_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun resetTimer(context: Context) {
        context.dataStore.edit { prefs ->
            val current = FocusTimerState()
            prefs[KEY_TIMER_JSON] = json.encodeToString(current)
        }
    }

    fun getDashboardState(context: Context): Flow<DeviceDashboardState> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_DASHBOARD_JSON]
        if (raw.isNullOrBlank()) {
            buildCurrentDashboardState()
        } else {
            try { json.decodeFromString(raw) } catch (e: Exception) { buildCurrentDashboardState() }
        }
    }

    suspend fun refreshDashboardState(context: Context, batteryPercent: Int = 88, isCharging: Boolean = false) {
        context.dataStore.edit { prefs ->
            val state = buildCurrentDashboardState(batteryPercent, isCharging)
            prefs[KEY_DASHBOARD_JSON] = json.encodeToString(state)
        }
    }

    fun buildCurrentDashboardState(batteryPercent: Int = 88, isCharging: Boolean = false): DeviceDashboardState {
        val now = Date()
        val hour = SimpleDateFormat("H", Locale.getDefault()).format(now).toIntOrNull() ?: 12
        val greeting = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Good night"
        }
        val dateStr = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        return DeviceDashboardState(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            greeting = greeting,
            formattedDate = dateStr,
            formattedTime = timeStr,
            storagePercent = 42,
            wifiConnected = true
        )
    }

    fun getSelectedBlueprint(context: Context): Flow<WidgetBlueprint> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_SELECTED_BLUEPRINT_JSON]
        if (raw.isNullOrBlank()) {
            DEFAULT_BLUEPRINTS[0]
        } else {
            try { json.decodeFromString(raw) } catch (e: Exception) { DEFAULT_BLUEPRINTS[0] }
        }
    }

    suspend fun saveSelectedBlueprint(context: Context, blueprint: WidgetBlueprint) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SELECTED_BLUEPRINT_JSON] = json.encodeToString(blueprint)
        }
    }

    fun getAllBlueprints(context: Context): Flow<List<WidgetBlueprint>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_ALL_BLUEPRINTS_JSON]
        if (raw.isNullOrBlank()) {
            DEFAULT_BLUEPRINTS
        } else {
            try { json.decodeFromString(raw) } catch (e: Exception) { DEFAULT_BLUEPRINTS }
        }
    }

    suspend fun saveAllBlueprints(context: Context, list: List<WidgetBlueprint>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ALL_BLUEPRINTS_JSON] = json.encodeToString(list)
        }
    }

    fun exportBlueprintJson(blueprint: WidgetBlueprint): String {
        return json.encodeToString(blueprint)
    }

    fun importBlueprintJson(jsonString: String): WidgetBlueprint? {
        return try {
            json.decodeFromString<WidgetBlueprint>(jsonString)
        } catch (e: Exception) {
            null
        }
    }

    fun getGeminiApiKey(context: Context): Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_GEMINI_API_KEY] ?: ""
    }

    suspend fun saveGeminiApiKey(context: Context, key: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_GEMINI_API_KEY] = key.trim()
        }
    }

    suspend fun addAndSelectBlueprint(context: Context, blueprint: WidgetBlueprint) {
        saveSelectedBlueprint(context, blueprint)
        context.dataStore.edit { prefs ->
            val raw = prefs[KEY_ALL_BLUEPRINTS_JSON]
            val currentList: List<WidgetBlueprint> = if (raw.isNullOrBlank()) {
                DEFAULT_BLUEPRINTS
            } else {
                try { json.decodeFromString(raw) } catch (e: Exception) { DEFAULT_BLUEPRINTS }
            }
            val updated = listOf(blueprint) + currentList.filter { it.id != blueprint.id }
            prefs[KEY_ALL_BLUEPRINTS_JSON] = json.encodeToString(updated)
        }
    }
}
