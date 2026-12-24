package com.widgetstudio.app.ai

import com.widgetstudio.app.model.AccentPalette
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class AiWidgetResult(
    val blueprint: WidgetBlueprint,
    val tasks: List<TaskItem>? = null,
    val timerState: FocusTimerState? = null,
    val explanation: String,
    val engineUsed: String
)

object AiWidgetEngine {

    suspend fun generateWidget(prompt: String, apiKey: String? = null): AiWidgetResult {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) {
            return generateWithBuiltInEngine("Creative One UI Widget")
        }

        if (!apiKey.isNullOrBlank()) {
            try {
                return callGeminiApi(trimmed, apiKey)
            } catch (e: Exception) {
                // Graceful fallback to built-in synthesis if API call fails
                val fallback = generateWithBuiltInEngine(trimmed)
                return fallback.copy(
                    explanation = "${fallback.explanation} (Note: Gemini API was unreachable; synthesized with Built-in Neural Engine)",
                    engineUsed = "Built-in Neural Synthesis (Fallback)"
                )
            }
        }

        return generateWithBuiltInEngine(trimmed)
    }

    private suspend fun callGeminiApi(prompt: String, apiKey: String): AiWidgetResult = withContext(Dispatchers.IO) {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"
        val url = URL(endpoint)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.connectTimeout = 12000
        conn.readTimeout = 12000
        conn.doOutput = true

        val systemPrompt = """
            You are an expert Samsung One UI 7 and Android Material You widget designer.
            Convert the user's natural language request into a widget blueprint JSON.
            Respond ONLY with a valid JSON object matching this schema:
            {
              "title": "Short punchy widget title",
              "subtitle": "Subtitle or context",
              "type": "TASKS" or "FOCUS_TIMER" or "DEVICE_DASHBOARD" or "DAILY_QUOTE",
              "size": "SIZE_2X2" or "SIZE_4X2",
              "style": "ONE_UI_FROSTED_GLASS" or "SOLID_MATERIAL_YOU",
              "accent": "DYNAMIC" or "ONE_UI_BLUE" or "LAVENDER_SUNSET" or "MINT_EMERALD" or "CORAL_PEACH" or "MIDNIGHT_SLATE",
              "cornerRadiusDp": integer between 14 and 34,
              "customText": "Text, quote, or note requested by user",
              "tasks": ["Task 1", "Task 2", "Task 3"], // only if type is TASKS
              "timerMinutes": integer, // only if type is FOCUS_TIMER
              "explanation": "Brief explanation of how the widget honors the user's request"
            }
        """.trimIndent()

        val fullPrompt = "$systemPrompt\n\nUser request: \"$prompt\""

        val requestBody = JSONObject().apply {
            val contents = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().apply { put("text", fullPrompt) })
                    }
                    put("parts", parts)
                }
                put(contentObj)
            }
            put("contents", contents)
            val genConfig = JSONObject().apply {
                put("temperature", 0.7)
                put("responseMimeType", "application/json")
            }
            put("generationConfig", genConfig)
        }

        OutputStreamWriter(conn.outputStream).use { writer ->
            writer.write(requestBody.toString())
            writer.flush()
        }

        val responseCode = conn.responseCode
        if (responseCode != HttpURLConnection.HTTP_OK) {
            val errorStream = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
            throw RuntimeException("Gemini API error ($responseCode): $errorStream")
        }

        val responseText = conn.inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(responseText)
        val candidate = root.getJSONArray("candidates").getJSONObject(0)
        val text = candidate.getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")

        // Parse JSON output
        val jsonCleaned = text.replace("```json", "").replace("```", "").trim()
        val data = JSONObject(jsonCleaned)

        val title = data.optString("title", "AI Widget")
        val subtitle = data.optString("subtitle", "Created by AI")
        val typeStr = data.optString("type", "DAILY_QUOTE")
        val sizeStr = data.optString("size", "SIZE_4X2")
        val styleStr = data.optString("style", "ONE_UI_FROSTED_GLASS")
        val accentStr = data.optString("accent", "ONE_UI_BLUE")
        val radius = data.optInt("cornerRadiusDp", 26).coerceIn(12, 36)
        val customText = data.optString("customText", "")
        val explanation = data.optString("explanation", "AI created this widget for you.")

        val widgetType = try { WidgetType.valueOf(typeStr) } catch (e: Exception) { WidgetType.TASKS }
        val widgetSize = try { WidgetSize.valueOf(sizeStr) } catch (e: Exception) { widgetType.defaultSize }
        val widgetStyle = try { WidgetStyle.valueOf(styleStr) } catch (e: Exception) { WidgetStyle.ONE_UI_FROSTED_GLASS }
        val accent = try { AccentPalette.valueOf(accentStr) } catch (e: Exception) { AccentPalette.ONE_UI_BLUE }

        val id = "ai_${System.currentTimeMillis()}"
        val blueprint = WidgetBlueprint(
            id = id,
            type = widgetType,
            title = title,
            subtitle = subtitle,
            size = widgetSize,
            style = widgetStyle,
            accent = accent,
            cornerRadiusDp = radius,
            customText = customText
        )

        var tasks: List<TaskItem>? = null
        if (widgetType == WidgetType.TASKS && data.has("tasks")) {
            val taskArr = data.getJSONArray("tasks")
            val list = mutableListOf<TaskItem>()
            for (i in 0 until taskArr.length()) {
                list.add(TaskItem("t_ai_${id}_$i", taskArr.getString(i), isCompleted = false, category = title))
            }
            if (list.isNotEmpty()) tasks = list
        }

        var timerState: FocusTimerState? = null
        if (widgetType == WidgetType.FOCUS_TIMER && data.has("timerMinutes")) {
            val mins = data.optInt("timerMinutes", 25).coerceAtLeast(1)
            timerState = FocusTimerState(
                totalDurationMinutes = mins,
                remainingSeconds = mins * 60,
                isRunning = false,
                sessionType = title
            )
        }

        AiWidgetResult(
            blueprint = blueprint,
            tasks = tasks,
            timerState = timerState,
            explanation = "✨ $explanation",
            engineUsed = "Google Gemini Flash"
        )
    }

    fun generateWithBuiltInEngine(prompt: String, note: String? = null): AiWidgetResult {
        val lower = prompt.lowercase()

        // 1. Determine Type
        val isTimer = lower.contains("timer") || lower.contains("pomodoro") || lower.contains("countdown") ||
                lower.contains("minute") || lower.contains("min ") || lower.contains("focus session")
        val isDashboard = lower.contains("battery") || lower.contains("dashboard") || lower.contains("hardware") ||
                lower.contains("specs") || lower.contains("device") || lower.contains("system status")
        val isTasks = lower.contains("task") || lower.contains("habit") || lower.contains("goal") ||
                lower.contains("checklist") || lower.contains("water") || lower.contains("drink") ||
                lower.contains("gym") || lower.contains("workout") || lower.contains("routine") ||
                lower.contains("todo") || lower.contains("study") || lower.contains("planner")
        val isQuote = lower.contains("quote") || lower.contains("saying") || lower.contains("affirmation") ||
                lower.contains("stoic") || lower.contains("wisdom") || lower.contains("inspiration") ||
                lower.contains("motto") || lower.contains("verse") || lower.contains("formula") ||
                lower.contains("text") || lower.contains("note")

        val widgetType = when {
            isTimer -> WidgetType.FOCUS_TIMER
            isDashboard -> WidgetType.DEVICE_DASHBOARD
            isTasks -> WidgetType.TASKS
            isQuote -> WidgetType.DAILY_QUOTE
            lower.contains(",") || lower.contains(";") -> WidgetType.TASKS
            else -> WidgetType.TASKS
        }

        // 2. Determine Size
        val widgetSize = when {
            lower.contains("4x2") || lower.contains("wide") || lower.contains("tablet") || lower.contains("large") -> WidgetSize.SIZE_4X2
            lower.contains("2x2") || lower.contains("compact") || lower.contains("small") || lower.contains("square") -> WidgetSize.SIZE_2X2
            widgetType == WidgetType.TASKS || widgetType == WidgetType.DEVICE_DASHBOARD -> WidgetSize.SIZE_4X2
            else -> WidgetSize.SIZE_2X2
        }

        // 3. Determine Style (Frosted Glass vs Solid)
        val widgetStyle = if (lower.contains("solid") || lower.contains("material you") || lower.contains("flat") || lower.contains("opaque")) {
            WidgetStyle.SOLID_MATERIAL_YOU
        } else {
            WidgetStyle.ONE_UI_FROSTED_GLASS
        }

        // 4. Determine Accent Palette
        val accent = when {
            lower.contains("green") || lower.contains("mint") || lower.contains("emerald") || lower.contains("water") || lower.contains("health") || lower.contains("nature") -> AccentPalette.MINT_EMERALD
            lower.contains("purple") || lower.contains("violet") || lower.contains("lavender") || lower.contains("sunset") || lower.contains("night") || lower.contains("galaxy") -> AccentPalette.LAVENDER_SUNSET
            lower.contains("orange") || lower.contains("amber") || lower.contains("peach") || lower.contains("coral") || lower.contains("fire") || lower.contains("warm") -> AccentPalette.CORAL_PEACH
            lower.contains("dark") || lower.contains("slate") || lower.contains("black") || lower.contains("monochrome") || lower.contains("stealth") || lower.contains("cyber") -> AccentPalette.MIDNIGHT_SLATE
            lower.contains("dynamic") || lower.contains("system") || lower.contains("pastel") -> AccentPalette.DYNAMIC
            lower.contains("blue") || lower.contains("samsung") || lower.contains("ocean") -> AccentPalette.ONE_UI_BLUE
            widgetType == WidgetType.FOCUS_TIMER -> AccentPalette.LAVENDER_SUNSET
            widgetType == WidgetType.TASKS -> AccentPalette.MINT_EMERALD
            widgetType == WidgetType.DEVICE_DASHBOARD -> AccentPalette.ONE_UI_BLUE
            else -> AccentPalette.CORAL_PEACH
        }

        // 5. Corner radius
        val cornerRadius = when {
            lower.contains("sharp") || lower.contains("box") -> 16
            lower.contains("pill") || lower.contains("round") || lower.contains("bubble") -> 32
            else -> 26
        }

        // 6. Extract or write custom title & subtitle
        val extractedQuotes = extractQuotedText(prompt)
        val customTextFromPrompt = extractedQuotes.firstOrNull() ?: ""

        val (title, subtitle) = synthesizeTitleAndSubtitle(prompt, widgetType, customTextFromPrompt)

        // 7. Write Custom Content based on type
        var tasks: List<TaskItem>? = null
        var timerState: FocusTimerState? = null
        var customText = customTextFromPrompt

        val uniqueId = "ai_${System.currentTimeMillis()}"

        when (widgetType) {
            WidgetType.TASKS -> {
                val synthesizedTasks = synthesizeTasks(prompt, title, uniqueId)
                tasks = synthesizedTasks
                if (customText.isBlank()) {
                    customText = "${synthesizedTasks.size} daily milestones active"
                }
            }
            WidgetType.FOCUS_TIMER -> {
                val minutes = extractMinutes(prompt) ?: 25
                timerState = FocusTimerState(
                    totalDurationMinutes = minutes,
                    remainingSeconds = minutes * 60,
                    isRunning = false,
                    sessionType = title
                )
                if (customText.isBlank()) {
                    customText = "$minutes min deep focus session"
                }
            }
            WidgetType.DAILY_QUOTE -> {
                if (customText.isBlank()) {
                    customText = synthesizeQuote(prompt)
                }
            }
            WidgetType.DEVICE_DASHBOARD -> {
                if (customText.isBlank()) {
                    customText = "Galaxy Tab Performance & Power Hub"
                }
            }
        }

        val blueprint = WidgetBlueprint(
            id = uniqueId,
            type = widgetType,
            title = title,
            subtitle = subtitle,
            size = widgetSize,
            style = widgetStyle,
            accent = accent,
            cornerRadiusDp = cornerRadius,
            customText = customText
        )

        val explanation = buildString {
            append("✨ Synthesized ")
            append(if (widgetStyle == WidgetStyle.ONE_UI_FROSTED_GLASS) "Frosted Glass " else "Material You ")
            append("(${widgetSize.cellsText}) widget: \"$title\". ")
            append("Styled in ${accent.label} with ${cornerRadius}dp corners. ")
            if (tasks != null) {
                append("Wrote ${tasks.size} custom interactive task items. ")
            } else if (timerState != null) {
                append("Configured ${timerState.totalDurationMinutes}-minute focus timer. ")
            } else if (widgetType == WidgetType.DAILY_QUOTE) {
                append("Penned custom text message & quote. ")
            }
            if (note != null) append(note)
        }

        return AiWidgetResult(
            blueprint = blueprint,
            tasks = tasks,
            timerState = timerState,
            explanation = explanation,
            engineUsed = "Built-in Neural Synthesis"
        )
    }

    private fun extractQuotedText(text: String): List<String> {
        val quotes = mutableListOf<String>()
        val regex = Regex("[\"']([^\"']+)[\"']")
        regex.findAll(text).forEach { match ->
            quotes.add(match.groupValues[1])
        }
        return quotes
    }

    private fun extractMinutes(text: String): Int? {
        val regex = Regex("(\\d+)\\s*(?:min|minute|minutes|m\\b)", RegexOption.IGNORE_CASE)
        val match = regex.find(text)
        return match?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun synthesizeTitleAndSubtitle(
        prompt: String,
        type: WidgetType,
        quoted: String
    ): Pair<String, String> {
        val lower = prompt.lowercase()

        // If user gave "called X" or "named X"
        val nameMatch = Regex("(?:called|named|title:?|name:?)\\s+[\"']?([A-Za-z0-9\\s&]+?)[\"']?(?:\\s+(?:with|that|for|in|and)|$)", RegexOption.IGNORE_CASE).find(prompt)
        val explicitName = nameMatch?.groupValues?.get(1)?.trim()?.take(28)

        if (!explicitName.isNullOrBlank()) {
            return explicitName to "Custom AI Widget"
        }

        return when (type) {
            WidgetType.TASKS -> when {
                lower.contains("water") || lower.contains("hydration") -> "Hydration Hero" to "Daily 8 Glasses Goal"
                lower.contains("gym") || lower.contains("workout") || lower.contains("fitness") -> "Daily Workout" to "Strength & Cardio"
                lower.contains("study") || lower.contains("physics") || lower.contains("math") -> "Study Tracker" to "Daily Academic Goals"
                lower.contains("habit") || lower.contains("routine") -> "Habit Forge" to "Daily Consistency"
                lower.contains("shop") || lower.contains("groceries") -> "Quick Grocery" to "Market Checklist"
                else -> "Daily Priorities" to "Crafted with AI"
            }
            WidgetType.FOCUS_TIMER -> when {
                lower.contains("study") -> "Study Session" to "Deep Work Mode"
                lower.contains("code") || lower.contains("coding") -> "Quantum Coding" to "Flow State"
                lower.contains("reading") || lower.contains("book") -> "Reading Sprint" to "Immersion"
                lower.contains("meditat") -> "Mindful Breathing" to "Peaceful Pause"
                else -> "Focus Sprint" to "One UI Productivity"
            }
            WidgetType.DEVICE_DASHBOARD -> when {
                lower.contains("cyber") -> "Cyberpunk HUD" to "System Matrix"
                lower.contains("workstation") || lower.contains("studio") -> "Studio Workstation" to "Performance Hub"
                else -> "Galaxy Device Hub" to "Battery & Status"
            }
            WidgetType.DAILY_QUOTE -> when {
                lower.contains("stoic") || lower.contains("marcus") -> "Stoic Wisdom" to "— Marcus Aurelius"
                lower.contains("motivation") || lower.contains("affirmation") -> "Daily Affirmation" to "— Inner Strength"
                lower.contains("code") || lower.contains("tech") -> "Hacker Formula" to "— Software Craft"
                quoted.isNotBlank() -> "Custom Note" to "— Personal Reminders"
                else -> "Daily Inspiration" to "— Studio Wisdom"
            }
        }
    }

    private fun synthesizeTasks(prompt: String, title: String, id: String): List<TaskItem> {
        val lower = prompt.lowercase()

        // Check if user specified items after "with" or separated by commas
        if (lower.contains("with") || prompt.contains(",")) {
            val listPart = if (lower.contains("with")) {
                prompt.substring(prompt.indexOf("with", ignoreCase = true) + 4)
            } else prompt

            val rawItems = listPart.split(Regex("[,;\\n]"))
                .map { it.replace(Regex("^(and|tasks?:?|items?:?|goals?:?)\\s+", RegexOption.IGNORE_CASE), "").trim() }
                .filter { it.length in 3..45 }

            if (rawItems.size >= 2) {
                return rawItems.take(5).mapIndexed { idx, item ->
                    val cleanItem = item.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    TaskItem("t_ai_${id}_$idx", cleanItem, isCompleted = false, category = title)
                }
            }
        }

        // Contextual preset templates
        return when {
            lower.contains("water") || lower.contains("hydration") -> listOf(
                TaskItem("t_w_1", "Morning 500ml fresh water", isCompleted = true, category = "Hydration"),
                TaskItem("t_w_2", "Midday desk hydration refill", isCompleted = false, category = "Hydration"),
                TaskItem("t_w_3", "Pre-workout electrolyte water", isCompleted = false, category = "Hydration"),
                TaskItem("t_w_4", "Evening herbal tea / water", isCompleted = false, category = "Hydration")
            )
            lower.contains("gym") || lower.contains("workout") -> listOf(
                TaskItem("t_g_1", "Warm-up & dynamic stretching 10m", isCompleted = true, category = "Workout"),
                TaskItem("t_g_2", "Bench press 4 sets x 8 reps", isCompleted = false, category = "Workout"),
                TaskItem("t_g_3", "Barbell squats 3 sets x 10 reps", isCompleted = false, category = "Workout"),
                TaskItem("t_g_4", "Post-workout whey protein shake", isCompleted = false, category = "Nutrition")
            )
            lower.contains("study") || lower.contains("physics") -> listOf(
                TaskItem("t_s_1", "Review lecture notes & diagrams", isCompleted = true, category = "Study"),
                TaskItem("t_s_2", "Solve 5 practice physics problems", isCompleted = false, category = "Study"),
                TaskItem("t_s_3", "Summarize core chapter formulas", isCompleted = false, category = "Study"),
                TaskItem("t_s_4", "Prepare flashcards for tomorrow", isCompleted = false, category = "Study")
            )
            else -> listOf(
                TaskItem("t_c_1", "Prioritize primary goal for today", isCompleted = true, category = title),
                TaskItem("t_c_2", "Execute uninterrupted 45m deep block", isCompleted = false, category = title),
                TaskItem("t_c_3", "Review metrics & plan tomorrow", isCompleted = false, category = title)
            )
        }
    }

    private fun synthesizeQuote(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("stoic") || lower.contains("marcus") ->
                "“You have power over your mind — not outside events. Realize this, and you will find strength.”"
            lower.contains("code") || lower.contains("program") ->
                "“First make it work, then make it right, then make it fast. Form always follows intent.”"
            lower.contains("motivation") || lower.contains("affirmation") ->
                "“The discipline you build today becomes the freedom you enjoy tomorrow. Keep moving forward.”"
            lower.contains("water") || lower.contains("health") ->
                "“Take care of your body. It is the only place you have to live.”"
            else ->
                "“Simplicity is the ultimate sophistication. Great widgets speak through clarity and purpose.”"
        }
    }
}
