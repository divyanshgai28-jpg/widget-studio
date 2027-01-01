package com.widgetstudio.app.ai

import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

data class AiWidgetResult(
    val blueprint: WidgetBlueprint,
    val explanation: String,
    val engineUsed: String
)

object AiWidgetEngine {

    // Active Google AI Studio models as of late 2026 / Jan 2027, ordered by speed & availability
    private val MODEL_CHAIN = listOf(
        "gemini-3.5-flash-lite",
        "gemini-helium",
        "gemini-3.8-flash",
        "gemini-2.5-flash"
    )

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun friendlyModelName(modelId: String): String = when (modelId) {
        "gemini-3.5-flash-lite" -> "Gemini 3.5 Flash-Lite"
        "gemini-helium" -> "Gemini Helium"
        "gemini-3.8-flash" -> "Gemini 3.8 Flash"
        "gemini-2.5-flash" -> "Gemini 2.5 Flash"
        else -> modelId
    }

    /**
     * Generates or iteratively refines a WidgetBlueprint using Google's Gemini API
     * with structured JSON responseSchema and automatic live API hydration.
     */
    suspend fun generateWidget(
        prompt: String,
        apiKey: String?,
        isVariation: Boolean = false,
        currentBlueprint: WidgetBlueprint? = null,
        slot: Int = 1
    ): AiWidgetResult = withContext(Dispatchers.IO) {
        val trimmedPrompt = prompt.trim()
        if (trimmedPrompt.isBlank()) {
            throw IllegalArgumentException("Describe the widget you want to create first.")
        }

        val trimmedKey = apiKey?.trim().orEmpty()
        if (trimmedKey.isBlank()) {
            throw IllegalStateException("Add your Google AI Studio API key in Settings to generate widgets.")
        }

        val result = callGeminiWithFallback(
            userPrompt = trimmedPrompt,
            apiKey = trimmedKey,
            isVariation = isVariation,
            currentBlueprint = currentBlueprint,
            slot = slot
        )

        // Immediately hydrate live API metrics so the very first render displays real data
        val bp = result.blueprint
        val hydrated = if (bp.archetype == WidgetArchetype.LIVE_METRIC && !bp.apiUrl.isNullOrBlank()) {
            val liveVal = fetchLiveApiMetric(bp.apiUrl, bp.apiJsonPath, bp.apiUnit)
            if (liveVal != null) {
                bp.copy(
                    primaryMetric = liveVal,
                    lastUpdated = currentTimeLabel(),
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            } else bp
        } else bp

        result.copy(blueprint = hydrated)
    }

    /**
     * Validates the API key against the active model chain and returns the responding model name.
     */
    suspend fun validateApiKey(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        val key = apiKey.trim()
        if (key.isBlank()) return@withContext Result.failure(IllegalArgumentException("Enter an API key first."))

        var lastError: Exception? = null
        for (model in MODEL_CHAIN) {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"
            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", "Reply with OK") })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("maxOutputTokens", 8)
                })
            }

            try {
                val req = Request.Builder()
                    .url(endpoint)
                    .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                httpClient.newCall(req).execute().use { response ->
                    if (response.isSuccessful) {
                        return@withContext Result.success(friendlyModelName(model))
                    } else if (response.code == 404 || response.code == 503) {
                        lastError = IOException("HTTP ${response.code} from $model")
                    } else {
                        val body = response.body?.string().orEmpty()
                        val errorMsg = parseErrorMessage(body, response.code)
                        return@withContext Result.failure(IOException(errorMsg))
                    }
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        Result.failure(lastError ?: IOException("Unable to reach Gemini API."))
    }

    private suspend fun callGeminiWithFallback(
        userPrompt: String,
        apiKey: String,
        isVariation: Boolean,
        currentBlueprint: WidgetBlueprint?,
        slot: Int
    ): AiWidgetResult {
        var lastException: Exception? = null

        for (model in MODEL_CHAIN) {
            var attempt = 0
            while (attempt < 2) {
                try {
                    return executeGeminiRequest(model, userPrompt, apiKey, isVariation, currentBlueprint, slot)
                } catch (e: RetryableHttpException) {
                    lastException = e
                    if (e.code == 404) {
                        break // Move directly to next model
                    }
                    attempt++
                    if (attempt < 2) delay(700L)
                }
            }
        }

        throw lastException ?: IOException("Failed to generate widget with Gemini.")
    }

    private class RetryableHttpException(val code: Int, message: String) : IOException(message)

    private fun executeGeminiRequest(
        modelName: String,
        userPrompt: String,
        apiKey: String,
        isVariation: Boolean,
        currentBlueprint: WidgetBlueprint?,
        slot: Int
    ): AiWidgetResult {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

        val systemInstruction = """
            You are a world-class Android widget designer for "Widget Studio", crafting minimalist Material You widgets that rival Google Pixel's finest.
            Return clean, concise JSON matching the provided schema.
            Guidelines:
            - archetype: Choose strictly from "QUOTE", "TIMER", "CHECKLIST", "DEVICE_STATS", "COUNTER", "LIVE_METRIC".
            - title: Crisp title (max 22 chars). Never use emojis in title.
            - subtitle: Concise context line (max 32 chars).
            - primaryMetric:
              * QUOTE: Memorable short quote (under 110 chars, no surrounding quotation marks).
              * TIMER: Formatted duration like "25:00" or "05:00".
              * CHECKLIST: Progress summary like "0/4 Done".
              * DEVICE_STATS: Short status like "Optimal".
              * COUNTER: Formatted ratio like "0 / 8 cups".
              * LIVE_METRIC: Sensible placeholder value (e.g. "24°C" or "$95,000") — the app fetches live data right after.
            - quoteAuthor: Author name if archetype is QUOTE, else null.
            - timerSeconds: Integer seconds (e.g. 1500 for 25 min, 300 for 5 min) if archetype is TIMER, else null.
            - counterValue: Starting integer (e.g. 0 or 2) if COUNTER, else null.
            - counterTarget: Positive integer target (e.g. 8) if COUNTER, else null.
            - counterUnit: Short lowercase unit (e.g. "cups", "pages", "reps") if COUNTER, else null.
            - progress: Float 0.0 to 1.0 when applicable, else null.
            - items: Up to 4 concise action strings (max 30 chars each) for CHECKLIST; empty array [] otherwise.
            - accentTone: "PRIMARY" (iris/primary), "SECONDARY" (calm neutral), "TERTIARY" (mint/wellness/weather), or "ERROR" (warm coral/focus urgency).
            - size: "4x2" for checklists, quotes, or device stats; "2x2" for compact timers, counters, or single live metrics unless user asks for wide.
            - apiUrl: Optional no-auth HTTPS public JSON URL ONLY when user asks for real-time external data:
              * Weather (pick coordinates for the requested city; default New Delhi 28.6139,77.2090):
                https://api.open-meteo.com/v1/forecast?latitude=LAT&longitude=LON&current_weather=true (apiJsonPath: "current_weather.temperature", apiUnit: "°C")
              * Crypto (bitcoin, ethereum, solana):
                https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd (apiJsonPath: "bitcoin.usd", apiUnit: "$")
              * Random advice/quote:
                https://api.adviceslip.com/advice (apiJsonPath: "slip.advice", apiUnit: null)
            - explanation: Friendly, crisp 1-sentence note (max 110 chars) explaining what you designed.
        """.trimIndent()

        val refineContext = if (currentBlueprint != null && !isVariation) {
            """
            Current widget state (modify ONLY what the user asks to change, or build a completely new widget if they request a different topic):
            {"archetype":"${currentBlueprint.archetype.name}","title":"${currentBlueprint.title.replace("\"", "'")}","subtitle":"${currentBlueprint.subtitle.replace("\"", "'")}","size":"${if (currentBlueprint.size == WidgetSize.SIZE_4X2) "4x2" else "2x2"}","accentTone":"${currentBlueprint.accentTone}","items":${JSONArray(currentBlueprint.items)}}
            """.trimIndent()
        } else ""

        val promptToSend = buildString {
            if (refineContext.isNotBlank()) {
                append(refineContext)
                append("\n\nUser request: ")
            }
            if (isVariation) {
                append("Create a genuinely fresh alternative variation (new wording, tone, layout, or items) for: ")
            }
            append(userPrompt)
        }

        val requestJson = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", systemInstruction) })
                })
            })
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", promptToSend) })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", if (isVariation) 0.9 else 0.65)
                put("responseMimeType", "application/json")
                put("responseSchema", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("archetype", JSONObject().apply {
                            put("type", "STRING")
                            put("enum", JSONArray(listOf("QUOTE", "TIMER", "CHECKLIST", "DEVICE_STATS", "COUNTER", "LIVE_METRIC")))
                        })
                        put("title", JSONObject().apply { put("type", "STRING") })
                        put("subtitle", JSONObject().apply { put("type", "STRING") })
                        put("primaryMetric", JSONObject().apply { put("type", "STRING") })
                        put("quoteAuthor", JSONObject().apply { put("type", "STRING"); put("nullable", true) })
                        put("timerSeconds", JSONObject().apply { put("type", "INTEGER"); put("nullable", true) })
                        put("counterValue", JSONObject().apply { put("type", "INTEGER"); put("nullable", true) })
                        put("counterTarget", JSONObject().apply { put("type", "INTEGER"); put("nullable", true) })
                        put("counterUnit", JSONObject().apply { put("type", "STRING"); put("nullable", true) })
                        put("progress", JSONObject().apply { put("type", "NUMBER"); put("nullable", true) })
                        put("items", JSONObject().apply {
                            put("type", "ARRAY")
                            put("items", JSONObject().apply { put("type", "STRING") })
                        })
                        put("accentTone", JSONObject().apply {
                            put("type", "STRING")
                            put("enum", JSONArray(listOf("PRIMARY", "SECONDARY", "TERTIARY", "ERROR")))
                        })
                        put("size", JSONObject().apply {
                            put("type", "STRING")
                            put("enum", JSONArray(listOf("2x2", "4x2")))
                        })
                        put("apiUrl", JSONObject().apply { put("type", "STRING"); put("nullable", true) })
                        put("apiJsonPath", JSONObject().apply { put("type", "STRING"); put("nullable", true) })
                        put("apiUnit", JSONObject().apply { put("type", "STRING"); put("nullable", true) })
                        put("explanation", JSONObject().apply { put("type", "STRING") })
                    })
                    put("required", JSONArray(listOf("archetype", "title", "subtitle", "primaryMetric", "accentTone", "size", "explanation")))
                })
            })
        }

        val request = Request.Builder()
            .url(endpoint)
            .post(requestJson.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val msg = parseErrorMessage(errBody, resp.code)
                if (resp.code == 404 || resp.code == 503 || resp.code == 500 || resp.code == 504) {
                    throw RetryableHttpException(resp.code, msg)
                }
                throw IOException(msg)
            }

            val responseBody = resp.body?.string().orEmpty()
            val parsed = JSONObject(responseBody)
            val candidates = parsed.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val parts = candidate?.optJSONObject("content")?.optJSONArray("parts")
            val rawText = buildString {
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.optJSONObject(i) ?: continue
                        if (part.optBoolean("thought", false)) continue
                        val t = part.optString("text", "")
                        if (t.isNotBlank()) append(t)
                    }
                }
            }.trim()

            val cleanedJson = stripCodeFences(rawText)
            if (cleanedJson.isBlank()) {
                val finishReason = candidate?.optString("finishReason").orEmpty()
                throw IOException(
                    if (finishReason.isNotBlank()) "Gemini returned no widget ($finishReason). Try rephrasing."
                    else "Gemini returned an empty response. Please try again."
                )
            }

            val obj = JSONObject(cleanedJson)
            val archetypeStr = obj.optString("archetype", "CHECKLIST").uppercase()
            val archetype = try {
                WidgetArchetype.valueOf(archetypeStr)
            } catch (_: Exception) {
                WidgetArchetype.CHECKLIST
            }

            val itemsList = mutableListOf<String>()
            val itemsArr = obj.optJSONArray("items")
            if (itemsArr != null) {
                for (i in 0 until minOf(4, itemsArr.length())) {
                    val s = itemsArr.optString(i).trim()
                    if (s.isNotEmpty()) itemsList.add(s)
                }
            }

            val sizeStr = obj.optString(
                "size",
                if (archetype == WidgetArchetype.CHECKLIST || archetype == WidgetArchetype.DEVICE_STATS) "4x2" else "2x2"
            )
            val widgetSize = if (sizeStr.contains("4")) WidgetSize.SIZE_4X2 else WidgetSize.SIZE_2X2

            val timerSec = if (obj.has("timerSeconds") && !obj.isNull("timerSeconds")) {
                obj.optInt("timerSeconds", 1500).coerceIn(10, 86400)
            } else 1500

            val counterVal = if (obj.has("counterValue") && !obj.isNull("counterValue")) {
                obj.optInt("counterValue", 0).coerceAtLeast(0)
            } else 0

            val counterTgt = if (obj.has("counterTarget") && !obj.isNull("counterTarget")) {
                obj.optInt("counterTarget", 8).coerceAtLeast(1)
            } else 8

            val counterUnit = if (obj.has("counterUnit") && !obj.isNull("counterUnit")) {
                obj.optString("counterUnit", "items").trim().ifBlank { "items" }
            } else "items"

            val prog = if (obj.has("progress") && !obj.isNull("progress")) {
                obj.optDouble("progress", 0.0).toFloat().coerceIn(0f, 1f)
            } else null

            val checkedStates = when (archetype) {
                WidgetArchetype.CHECKLIST -> List(itemsList.size) { false }
                else -> emptyList()
            }

            val primaryMetricClean = when (archetype) {
                WidgetArchetype.TIMER -> {
                    val mins = timerSec / 60
                    val secs = timerSec % 60
                    String.format(Locale.US, "%02d:%02d", mins, secs)
                }
                WidgetArchetype.COUNTER -> "$counterVal / $counterTgt $counterUnit"
                WidgetArchetype.CHECKLIST -> "0/${itemsList.size} Done"
                else -> obj.optString("primaryMetric", "").trim().trim('"', '“', '”').take(140)
            }

            val apiUrlClean = if (obj.has("apiUrl") && !obj.isNull("apiUrl")) {
                obj.optString("apiUrl").trim().takeIf { it.startsWith("https://") }
            } else null

            val engineLabel = friendlyModelName(modelName)

            val blueprint = WidgetBlueprint(
                id = UUID.randomUUID().toString(),
                slot = slot.coerceIn(1, 3),
                archetype = archetype,
                title = obj.optString("title", "My Widget").trim().take(24).ifBlank { "My Widget" },
                subtitle = obj.optString("subtitle", "").trim().take(36),
                primaryMetric = primaryMetricClean.ifBlank { "Ready" },
                quoteAuthor = if (obj.has("quoteAuthor") && !obj.isNull("quoteAuthor")) {
                    obj.optString("quoteAuthor").trim().takeIf { it.isNotBlank() }
                } else null,
                timerSeconds = timerSec,
                timerRemaining = timerSec,
                timerRunning = false,
                timerTargetEndMillis = 0L,
                counterValue = counterVal,
                counterTarget = counterTgt,
                counterUnit = counterUnit,
                progress = prog ?: if (archetype == WidgetArchetype.COUNTER) (counterVal.toFloat() / counterTgt).coerceIn(0f, 1f) else null,
                items = itemsList,
                checkedStates = checkedStates,
                accentTone = obj.optString("accentTone", "PRIMARY").uppercase(),
                surfaceStyle = "SOLID",
                size = widgetSize,
                cornerRadiusDp = 26,
                apiUrl = apiUrlClean,
                apiJsonPath = if (obj.has("apiJsonPath") && !obj.isNull("apiJsonPath")) obj.optString("apiJsonPath").trim() else null,
                apiUnit = if (obj.has("apiUnit") && !obj.isNull("apiUnit")) obj.optString("apiUnit").trim() else null,
                lastPrompt = userPrompt,
                lastUpdated = currentTimeLabel(),
                lastUpdatedMillis = System.currentTimeMillis(),
                generatedBy = engineLabel
            )

            val explanation = obj.optString("explanation", "Crafted a clean ${widgetSize.cellsText} ${archetype.displayName.lowercase()} widget for you.").trim()
            return AiWidgetResult(blueprint, explanation, engineLabel)
        }
    }

    private fun stripCodeFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun parseErrorMessage(body: String, httpCode: Int): String {
        val parsedMsg = try {
            JSONObject(body).optJSONObject("error")?.optString("message")
        } catch (_: Exception) {
            null
        }
        return when {
            !parsedMsg.isNullOrBlank() -> parsedMsg
            httpCode == 400 -> "Invalid request or API key format (HTTP 400)."
            httpCode == 401 || httpCode == 403 -> "Invalid Gemini API key. Check Settings (HTTP $httpCode)."
            httpCode == 429 -> "Rate limit reached. Wait a moment and try again (HTTP 429)."
            else -> "Gemini API error (HTTP $httpCode). Please try again."
        }
    }

    /**
     * Fetches live JSON data from public no-auth APIs (Open-Meteo, CoinGecko, AdviceSlip).
     */
    suspend fun fetchLiveApiMetric(apiUrl: String, jsonPath: String?, unit: String?): String? = withContext(Dispatchers.IO) {
        if (!apiUrl.startsWith("https://")) return@withContext null
        try {
            val req = Request.Builder()
                .url(apiUrl)
                .header("User-Agent", "WidgetStudio-Android/3.0")
                .build()

            httpClient.newCall(req).execute().use { r ->
                if (!r.isSuccessful) return@withContext null
                val bodyStr = r.body?.string().orEmpty()
                if (bodyStr.isBlank()) return@withContext null

                val jsonRoot = JSONObject(bodyStr)
                val rawVal = resolvePath(jsonRoot, jsonPath) ?: return@withContext null
                formatValue(rawVal, unit)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun currentTimeLabel(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    private fun resolvePath(root: JSONObject, path: String?): Any? {
        if (path.isNullOrBlank()) return findFirstPrimitive(root)
        var cur: Any = root
        val segments = path.split(".").map { it.trim() }.filter { it.isNotEmpty() }
        for (seg in segments) {
            when (cur) {
                is JSONObject -> {
                    if (!cur.has(seg)) return null
                    cur = cur.get(seg)
                }
                is JSONArray -> {
                    val idx = seg.toIntOrNull() ?: return null
                    if (idx < 0 || idx >= cur.length()) return null
                    cur = cur.get(idx)
                }
                else -> return null
            }
        }
        return if (cur is JSONObject || cur is JSONArray) findFirstPrimitive(cur) else cur
    }

    private fun findFirstPrimitive(obj: Any): Any? {
        if (obj is JSONObject) {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.get(k)
                if (v !is JSONObject && v !is JSONArray) return v
                val sub = findFirstPrimitive(v)
                if (sub != null) return sub
            }
        } else if (obj is JSONArray) {
            for (i in 0 until obj.length()) {
                val v = obj.get(i)
                if (v !is JSONObject && v !is JSONArray) return v
                val sub = findFirstPrimitive(v)
                if (sub != null) return sub
            }
        }
        return null
    }

    private fun formatValue(value: Any, unit: String?): String {
        val str = value.toString().trim()
        val num = str.toDoubleOrNull()
        val formattedNum = if (num != null) {
            val nf = NumberFormat.getNumberInstance(Locale.US)
            nf.maximumFractionDigits = if (num % 1.0 == 0.0) 0 else 1
            nf.format(num)
        } else str

        val u = unit?.trim().orEmpty()
        return when {
            u.isEmpty() -> formattedNum
            u in listOf("$", "₹", "€", "£") -> "$u$formattedNum"
            u.startsWith("°") || u == "%" -> "$formattedNum$u"
            else -> "$formattedNum $u"
        }
    }
}
