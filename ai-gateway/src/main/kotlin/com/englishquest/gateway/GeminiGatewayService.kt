package com.englishquest.gateway

import com.englishquest.core.model.PetEmotionState
import com.englishquest.core.model.PetState
import com.englishquest.core.model.TutorTurnRequest
import com.englishquest.core.model.TutorTurnResponse
import com.englishquest.core.pet.PetCompanionEngine
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class GeminiTextPart(val text: String)

@Serializable
private data class GeminiContent(val role: String? = null, val parts: List<GeminiTextPart>)

@Serializable
private data class GeminiGenerationConfig(
    val temperature: Double = 0.65,
    val responseMimeType: String = "application/json",
)

@Serializable
private data class GeminiGenerateRequest(
    val systemInstruction: GeminiContent,
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig(),
)

@Serializable
private data class GeminiCandidate(val content: GeminiContent? = null)

@Serializable
private data class GeminiGenerateResponse(val candidates: List<GeminiCandidate> = emptyList())

@Serializable
private data class ParsedTutorJson(
    val petReplyEn: String,
    val petReplyVi: String,
    val petEmotion: String = "ENCOURAGING_GENTLE",
    val gentleHintOrFeedbackVi: String = "",
    val suggestedChildReplies: List<String> = emptyList(),
    val memoryWorthyFactVi: String? = null,
)

/**
 * Server-side Gemini AI Gateway Service.
 * Reads GEMINI_API_KEY strictly from server environment / Secret Manager and sends it
 * in the x-goog-api-key header (never in URL query parameters and never on the Android client).
 */
class GeminiGatewayService(
    private val apiKeyProvider: () -> String? = { System.getenv("GEMINI_API_KEY") },
    private val modelProvider: () -> String = { System.getenv("GEMINI_MODEL") ?: "gemini-2.5-flash" },
    private val guardrails: SafetyGuardrails = SafetyGuardrails(),
    private val promptBuilder: PedagogicalPromptBuilder = PedagogicalPromptBuilder(),
    private val offlineFallbackEngine: PetCompanionEngine = PetCompanionEngine(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) { json(json) }
    }

    suspend fun handleTutorTurn(rawRequest: TutorTurnRequest): TutorTurnResponse {
        val scrubbedUtterance = guardrails.scrubPii(rawRequest.learnerUtterance)
        val sanitizedRequest = rawRequest.copy(
            childNickname = guardrails.scrubPii(rawRequest.childNickname).take(24).ifBlank { "Bạn Nhỏ" },
            learnerUtterance = scrubbedUtterance,
        )

        if (guardrails.isUnsafeForChildren(scrubbedUtterance)) {
            return guardrails.buildSafeRedirect(sanitizedRequest)
        }

        val serverApiKey = apiKeyProvider()?.trim().orEmpty()
        if (serverApiKey.isEmpty()) {
            return offlineFallbackEngine.buildOfflineTutorReply(
                pet = PetState(species = sanitizedRequest.petSpecies, customName = sanitizedRequest.petName),
                request = sanitizedRequest,
            )
        }

        val systemPrompt = promptBuilder.buildSystemInstruction(sanitizedRequest)
        val historyLines = sanitizedRequest.recentTurns.takeLast(4).joinToString("\n") {
            "${it.speaker}: ${guardrails.scrubPii(it.textEn)}"
        }
        val userPrompt = """
            Recent dialogue:
            ${historyLines.ifBlank { "(New conversation)" }}

            Child just said: "$scrubbedUtterance"
            Hint level requested: ${sanitizedRequest.hintLevelRequested}
        """.trimIndent()

        val model = modelProvider()
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"

        return runCatching {
            val response = httpClient.post(endpoint) {
                contentType(ContentType.Application.Json)
                header("x-goog-api-key", serverApiKey)
                setBody(
                    GeminiGenerateRequest(
                        systemInstruction = GeminiContent(parts = listOf(GeminiTextPart(systemPrompt))),
                        contents = listOf(GeminiContent(role = "user", parts = listOf(GeminiTextPart(userPrompt)))),
                    ),
                )
            }

            if (!response.status.isSuccess()) {
                return offlineFallbackEngine.buildOfflineTutorReply(
                    pet = PetState(species = sanitizedRequest.petSpecies, customName = sanitizedRequest.petName),
                    request = sanitizedRequest,
                )
            }

            val payload = response.body<GeminiGenerateResponse>()
            val rawJsonText = payload.candidates.firstOrNull()?.content?.parts?.joinToString("") { it.text }.orEmpty()
            val parsed = json.decodeFromString<ParsedTutorJson>(extractJsonObject(rawJsonText))

            if (guardrails.isUnsafeForChildren(parsed.petReplyEn) || guardrails.isUnsafeForChildren(parsed.petReplyVi)) {
                return guardrails.buildSafeRedirect(sanitizedRequest)
            }

            val emotion = runCatching { PetEmotionState.valueOf(parsed.petEmotion) }
                .getOrDefault(PetEmotionState.ENCOURAGING_GENTLE)

            TutorTurnResponse(
                petReplyEn = guardrails.scrubPii(parsed.petReplyEn),
                petReplyVi = guardrails.scrubPii(parsed.petReplyVi),
                petEmotion = emotion,
                gentleHintOrFeedbackVi = guardrails.scrubPii(parsed.gentleHintOrFeedbackVi),
                suggestedChildReplies = parsed.suggestedChildReplies.take(3).map { guardrails.scrubPii(it) },
                memoryWorthyFactVi = parsed.memoryWorthyFactVi?.let { guardrails.scrubPii(it) },
                servedByCloudAi = true,
                safetyFiltered = false,
            )
        }.getOrElse {
            offlineFallbackEngine.buildOfflineTutorReply(
                pet = PetState(species = sanitizedRequest.petSpecies, customName = sanitizedRequest.petName),
                request = sanitizedRequest,
            )
        }
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start != -1 && end > start) raw.substring(start, end + 1) else raw
    }
}
