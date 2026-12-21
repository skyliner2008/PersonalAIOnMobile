package com.skyliner2008.jarvis.data

import com.skyliner2008.jarvis.logDebug
import com.skyliner2008.jarvis.logError
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * GeminiDecisionClient — Lightweight REST client for the Gemini Decisions API (`POST /v1beta/decisions`).
 *
 * Uses `gemini-decision-2` (Free Tier: 200 RPM / 50K TPM / **10,000 RPD**, 0 output tokens) for
 * fast calibrated binary (`noul` over `[0, 1]`), single-choice (`choice`), and rubric (`score`)
 * decisions without burning text-chat RPD quota.
 */
class GeminiDecisionClient(private val client: HttpClient) {

    data class NoulAnswer(
        val probabilityYes: Double,
        val confidence: Double
    )

    data class ChoiceAnswer(
        val choice: String,
        val confidence: Double,
        val probabilities: Map<String, Double> = emptyMap()
    )

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /**
     * Evaluates one or more calibrated yes/no (`noul`) questions against shared [inputText] in a single pass.
     * Note: `gemini-decision-2` returns `noul` over the full `[0.0, 1.0]` range (`confidence` in `[0.5, 1.0]`).
     */
    suspend fun evaluateYesNo(
        apiKey: String,
        inputText: String,
        questions: Map<String, String>,
        model: String = ModelConfig.DECISION_MODEL
    ): Map<String, NoulAnswer>? {
        if (apiKey.isBlank() || inputText.isBlank() || questions.isEmpty()) return null
        val payload = buildJsonObject {
            put("model", model.removePrefix("models/"))
            put("input", inputText)
            putJsonObject("questions") {
                questions.forEach { (id, instructions) ->
                    putJsonObject(id) {
                        put("type", "noul")
                        put("instructions", instructions)
                    }
                }
            }
        }
        val root = postDecision(apiKey, payload) ?: return null
        val answersObj = root["answers"]?.jsonObject ?: return null
        return buildMap {
            questions.keys.forEach { key ->
                val ans = answersObj[key]?.jsonObject ?: return@forEach
                val noul = ans["noul"]?.jsonPrimitive?.doubleOrNull ?: return@forEach
                val conf = ans["confidence"]?.jsonPrimitive?.doubleOrNull
                    ?: maxOf(noul, 1.0 - noul)
                put(key, NoulAnswer(probabilityYes = noul.coerceIn(0.0, 1.0), confidence = conf.coerceIn(0.0, 1.0)))
            }
        }
    }

    /**
     * Evaluates a single-choice classification question (`choice`) with named [criteria] options.
     */
    suspend fun evaluateChoice(
        apiKey: String,
        inputText: String,
        questionId: String,
        instructions: String,
        criteria: Map<String, String>,
        model: String = ModelConfig.DECISION_MODEL
    ): ChoiceAnswer? {
        if (apiKey.isBlank() || inputText.isBlank() || criteria.isEmpty()) return null
        val payload = buildJsonObject {
            put("model", model.removePrefix("models/"))
            put("input", inputText)
            putJsonObject("questions") {
                putJsonObject(questionId) {
                    put("type", "choice")
                    put("instructions", instructions)
                    putJsonObject("criteria") {
                        criteria.forEach { (label, desc) -> put(label, desc) }
                    }
                }
            }
        }
        val root = postDecision(apiKey, payload) ?: return null
        val ans = root["answers"]?.jsonObject?.get(questionId)?.jsonObject ?: return null
        val choice = ans["choice"]?.jsonPrimitive?.contentOrNull ?: return null
        val conf = ans["confidence"]?.jsonPrimitive?.doubleOrNull ?: 0.0
        val probs = ans["probabilities"]?.jsonObject?.mapNotNull { (k, v) ->
            v.jsonPrimitive.doubleOrNull?.let { k to it }
        }?.toMap().orEmpty()
        return ChoiceAnswer(choice = choice, confidence = conf, probabilities = probs)
    }

    private suspend fun postDecision(apiKey: String, payload: JsonObject): JsonObject? {
        return try {
            val url = "https://generativelanguage.googleapis.com/v1beta/decisions?key=$apiKey"
            val resp = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(payload.toString())
            }
            if (!resp.status.isSuccess()) {
                val err = runCatching { resp.bodyAsText().take(240) }.getOrDefault("")
                logError("GeminiDecision", "HTTP ${resp.status.value}: $err")
                return null
            }
            val body = resp.bodyAsText()
            logDebug("GeminiDecision", "OK (${body.length} chars)")
            json.parseToJsonElement(body).jsonObject
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logError("GeminiDecision", "Decision call failed: ${e.message}", e)
            null
        }
    }
}
