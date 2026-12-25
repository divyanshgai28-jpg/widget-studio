package com.widgetstudio.app.ai

import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

data class AiWidgetResult(
    val blueprint: WidgetBlueprint,
    val explanation: String,
    val engineUsed: String
)

object AiWidgetEngine {

    private const val PRIMARY_MODEL = "gemini-3.5-flash"
    private const val FALLBACK_MODEL = "gemini-2.5-flash"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Generates a WidgetBlueprint using Gemini 3.5 Flash via OkHttp with a strict JSON schema.
     * Automatically falls back to gemini-2.5-flash if gemini-3.5-flash is not yet provisioned on the user's key/region.
     */
    suspend fun generateWidget(
        prompt: String,
        apiKey: String?,
        isVariation: Boolean = false,
        slot: Int = 1
    ): AiWidgetResult = withContext(Dispatchers.IO) {
        val trimmedPrompt = prompt.trim()
        if (trimmedPrompt.isBlank()) {
            throw IllegalArgumentException("Please describe your widget first.")
        }

        val trimmedKey = apiKey?.trim().orEmpty()
        if (trimmedKey.isBlank()) {
            throw IllegalStateException("Gemini API Key is missing. Tap the Settings icon (⚙) at the top to add your Google AI Studio API key.")
        }

        callGeminiWithFallback(trimmedPrompt, trimmedKey, isVariation, slot)
    }

    /**
     * Validation test call to check if the user's Gemini API key works with Gemini 3.5 Flash.
     */
    suspend fun validateApiKey(apiKey: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val key = apiKey.trim()
        if (key.isBlank()) return@withContext Result.failure(IllegalArgumentException("Key cannot be blank"))

        val pingModels = listOf(PRIMARY_MODEL, FALLBACK_MODEL)
        var lastError: Exception? = null

        for (model in pingModels) {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"
            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", "Ping") })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("maxOutputTokens", 5)
                })
            }

            try {
                val req = Request.Builder()
                    .url(endpoint)
                    .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val resp = httpClient.newCall(req).execute()
                resp.use { response ->
                    if (response.isSuccessful) {
                        return@withContext Result.success(true)
                    } else if (response.code == 404) {
                        // Model not available on this endpoint yet, try fallback model
                        lastError = IOException("HTTP 404 from $model")
                    } else {
                        val body = response.body?.string().orEmpty()
                        val errorMsg = try {
                            JSONObject(body).optJSONObject("error")?.optString("message")
                        } catch (_: Exception) { null } ?: "HTTP ${response.code} error from Gemini"
                        return@withContext Result.failure(IOException(errorMsg))
                    }
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        Result.failure(lastError ?: IOException("Unable to reach Gemini API"))
    }

    private fun callGeminiWithFallback(
        userPrompt: String,
        apiKey: String,
        isVariation: Boolean,
        slot: Int
    ): AiWidgetResult {
        // Try Gemini 3.5 Flash first; if 404, gracefully fall back to 2.5 Flash
        val models = listOf(PRIMARY_MODEL, FALLBACK_MODEL)
        var lastException: Exception? = null

        for (model in models) {
            try {
                return executeGeminiRequest(model, userPrompt, apiKey, isVariation, slot)
            } catch (e: IOException) {
                if (e.message?.contains("404") == true || e.message?.contains("not found", ignoreCase = true) == true) {
                    lastException = e
                    continue // Try fallback
                } else {
                    throw e
                }
            }
        }

        throw lastException ?: IOException("Failed to generate widget with Gemini 3.5 Flash.")
    }

    private fun executeGeminiRequest(
        modelName: String,
        userPrompt: String,
        apiKey: String,
        isVariation: Boolean,
        slot: Int
    ): AiWidgetResult {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

        val systemInstruction = """
            You are Google's "Create My Widget" Material You AI engine for Android tablets & phones.
            Convert the user's prompt into a strict JSON widget blueprint.
            Rules:
            - archetype: Choose strictly from "QUOTE", "TIMER", "CHECKLIST", "DEVICE_STATS", "COUNTER", "LIVE_METRIC".
            - title: Crisp title (max 22 chars).
            - subtitle: Secondary context (max 34 chars).
            - primaryMetric: Focal value, quote text, or countdown string.
            - quoteAuthor: Author string if archetype is QUOTE, else null.
            - timerSeconds: Integer seconds (e.g. 1500 for 25 min) if archetype is TIMER, else null.
            - counterValue, counterTarget, counterUnit: Numbers & short unit if archetype is COUNTER, else null.
            - progress: Float 0.0 to 1.0 when progress makes sense, else null.
            - items: Array of up to 4 short strings (max 32 chars each) for CHECKLIST; empty array [] otherwise.
            - accentTone: "PRIMARY", "SECONDARY", "TERTIARY", or "ERROR".
            - surfaceStyle: "GLASS" if user mentions glass/frosted/translucent/One UI, else "SOLID".
            - size: "4x2" for checklists, device stats, or wide cards; "2x2" for compact timers, counters, or quotes.
            - apiUrl: Optional free, public, CORS-friendly, no-auth HTTPS JSON URL ONLY when user asks for real-time external data:
              * Weather: https://api.open-meteo.com/v1/forecast?latitude=28.5355&longitude=77.3910&current_weather=true (apiJsonPath: "current_weather.temperature", apiUnit: "°C")
              * Crypto: https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd (apiJsonPath: "bitcoin.usd", apiUnit: "$")
              * Quotes: https://api.adviceslip.com/advice (apiJsonPath: "slip.advice", apiUnit: null)
            - explanation: A short, friendly 1-sentence design note explaining your color and layout choices.
        """.trimIndent()

        val promptToSend = if (isVariation) {
            "Create a fresh, creative alternative variation for this widget request (use different wording, items, or accent tone): $userPrompt"
        } else {
            userPrompt
        }

        // Build Gemini Request with responseMimeType and responseSchema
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
                put("temperature", if (isVariation) 0.9 else 0.7)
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
                        put("counterValue", JSONObject().apply { put("type", "NUMBER"); put("nullable", true) })
                        put("counterTarget", JSONObject().apply { put("type", "NUMBER"); put("nullable", true) })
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
                        put("surfaceStyle", JSONObject().apply {
                            put("type", "STRING")
                            put("enum", JSONArray(listOf("SOLID", "GLASS")))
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
                    put("required", JSONArray(listOf("archetype", "title", "subtitle", "primaryMetric", "accentTone", "surfaceStyle", "size")))
                })
            })
        }

        val request = Request.Builder()
            .url(endpoint)
            .post(requestJson.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val response = httpClient.newCall(request).execute()
        response.use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val errMsg = try {
                    JSONObject(errBody).optJSONObject("error")?.optString("message")
                } catch (_: Exception) { null } ?: "Gemini API error (HTTP ${resp.code}). Check your API key in Settings."
                throw IOException(errMsg)
            }

            val responseBody = resp.body?.string().orEmpty()
            val parsed = JSONObject(responseBody)
            val candidates = parsed.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val parts = candidate?.optJSONObject("content")?.optJSONArray("parts")
            val rawJsonText = parts?.optJSONObject(0)?.optString("text").orEmpty()

            if (rawJsonText.isBlank()) {
                throw IOException("Gemini 3.5 Flash returned an empty response. Please try again.")
            }

            val obj = JSONObject(rawJsonText)
            val archetypeStr = obj.optString("archetype", "CHECKLIST")
            val archetype = try {
                WidgetArchetype.valueOf(archetypeStr.uppercase())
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

            val sizeStr = obj.optString("size", if (archetype == WidgetArchetype.CHECKLIST || archetype == WidgetArchetype.DEVICE_STATS) "4x2" else "2x2")
            val widgetSize = if (sizeStr.contains("4")) WidgetSize.SIZE_4X2 else WidgetSize.SIZE_2X2

            val timerSec = if (obj.has("timerSeconds")) obj.optInt("timerSeconds", 1500) else 1500
            val counterVal = if (obj.has("counterValue")) obj.optInt("counterValue", 4) else 4
            val counterTgt = if (obj.has("counterTarget")) obj.optInt("counterTarget", 8).coerceAtLeast(1) else 8
            val prog = if (obj.has("progress") && !obj.isNull("progress")) {
                obj.optDouble("progress", 0.5).toFloat().coerceIn(0f, 1f)
            } else null

            val checkedStates = when (archetype) {
                WidgetArchetype.CHECKLIST -> List(itemsList.size) { it < 2 }
                else -> emptyList()
            }

            val blueprint = WidgetBlueprint(
                id = UUID.randomUUID().toString(),
                slot = slot.coerceIn(1, 3),
                archetype = archetype,
                title = obj.optString("title", "My Widget").take(24),
                subtitle = obj.optString("subtitle", "").take(36),
                primaryMetric = obj.optString("primaryMetric", "10:00").take(120),
                quoteAuthor = if (obj.isNull("quoteAuthor")) null else obj.optString("quoteAuthor"),
                timerSeconds = timerSec,
                timerRemaining = timerSec,
                timerRunning = false,
                counterValue = counterVal,
                counterTarget = counterTgt,
                counterUnit = obj.optString("counterUnit", "items"),
                progress = prog,
                items = itemsList,
                checkedStates = checkedStates,
                accentTone = obj.optString("accentTone", "PRIMARY").uppercase(),
                surfaceStyle = obj.optString("surfaceStyle", "SOLID").uppercase(),
                size = widgetSize,
                cornerRadiusDp = 28,
                apiUrl = if (obj.isNull("apiUrl")) null else obj.optString("apiUrl"),
                apiJsonPath = if (obj.isNull("apiJsonPath")) null else obj.optString("apiJsonPath"),
                apiUnit = if (obj.isNull("apiUnit")) null else obj.optString("apiUnit"),
                lastPrompt = userPrompt,
                lastUpdated = "Just now",
                lastUpdatedMillis = System.currentTimeMillis()
            )

            val explanation = obj.optString("explanation", "Created with Gemini 3.5 Flash structured synthesis.")
            return AiWidgetResult(blueprint, explanation, "Gemini 3.5 Flash")
        }
    }

    /**
     * Fetches live JSON data from public APIs (Open-Meteo, CoinGecko, AdviceSlip).
     */
    suspend fun fetchLiveApiMetric(apiUrl: String, jsonPath: String?, unit: String?): String? = withContext(Dispatchers.IO) {
        if (!apiUrl.startsWith("https://")) return@withContext null
        try {
            val req = Request.Builder()
                .url(apiUrl)
                .header("User-Agent", "WidgetStudio-Android/2.0")
                .build()

            val resp = httpClient.newCall(req).execute()
            resp.use { r ->
                if (!r.isSuccessful) return@withContext null
                val bodyStr = r.body?.string().orEmpty()
                if (bodyStr.isBlank()) return@withContext null

                val jsonRoot = JSONObject(bodyStr)
                val rawVal = resolvePath(jsonRoot, jsonPath) ?: return@withContext null
                return@withContext formatValue(rawVal, unit)
            }
        } catch (_: Exception) {
            null
        }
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
            nf.maximumFractionDigits = 2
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
