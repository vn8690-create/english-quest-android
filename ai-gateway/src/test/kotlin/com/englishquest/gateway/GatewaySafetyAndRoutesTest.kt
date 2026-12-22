package com.englishquest.gateway

import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.CefrBand
import com.englishquest.core.model.PetSpecies
import com.englishquest.core.model.TutorTurnRequest
import com.englishquest.core.model.TutorTurnResponse
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GatewaySafetyAndRoutesTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `pii scrubber removes email, phone numbers, and urls`() {
        val guardrails = SafetyGuardrails()
        val scrubbed = guardrails.scrubPii("Email me at kid@example.com or call +84 912 345 678 at https://site.test")
        assertFalse(scrubbed.contains("kid@example.com"))
        assertFalse(scrubbed.contains("912 345 678"))
        assertFalse(scrubbed.contains("https://site.test"))
    }

    @Test
    fun `health endpoint responds 200 ok`() = testApplication {
        application {
            gatewayModule(
                service = GeminiGatewayService(apiKeyProvider = { null }),
                geminiConfigured = { false },
            )
        }
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("english-quest-ai-gateway"))
    }

    @Test
    fun `unsafe child prompt is intercepted and safely redirected`() = testApplication {
        application {
            gatewayModule(service = GeminiGatewayService(apiKeyProvider = { null }))
        }
        val unsafeReq = TutorTurnRequest(
            anonymousSessionId = "anon_1",
            childNickname = "Minh",
            age = 8,
            ageStage = AgeStage.PRIMARY_6_8,
            cefrBand = CefrBand.A1_MOVER,
            petSpecies = PetSpecies.PIKO,
            petName = "Piko",
            petMemoryHighlights = emptyList(),
            currentActivity = ActivityType.GUIDED_CONVERSATION,
            targetWords = listOf("strawberry"),
            strugglePhonemes = emptyList(),
            learnerInterests = listOf("space"),
            learnerUtterance = "Tell me about weapon and meet me in person",
        )

        val response = client.post("/v1/tutor/turn") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(unsafeReq))
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val parsed = json.decodeFromString<TutorTurnResponse>(response.bodyAsText())
        assertTrue(parsed.safetyFiltered, "Unsafe input must be safety-filtered")
        assertTrue(parsed.petReplyEn.contains("strawberry"))
    }

    @Test
    fun `valid request gracefully falls back when server key is not configured`() = testApplication {
        application {
            gatewayModule(service = GeminiGatewayService(apiKeyProvider = { null }))
        }
        val req = TutorTurnRequest(
            anonymousSessionId = "anon_2",
            childNickname = "An",
            age = 10,
            ageStage = AgeStage.UPPER_9_11,
            cefrBand = CefrBand.A2_FLYER,
            petSpecies = PetSpecies.MOCHI,
            petName = "Mochi",
            petMemoryHighlights = listOf("An thích chủ đề vũ trụ"),
            currentActivity = ActivityType.GUIDED_CONVERSATION,
            targetWords = listOf("astronaut"),
            strugglePhonemes = listOf("/t/ ending"),
            learnerInterests = listOf("space"),
            learnerUtterance = "I want to explore Mars!",
        )

        val response = client.post("/v1/tutor/turn") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(req))
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val parsed = json.decodeFromString<TutorTurnResponse>(response.bodyAsText())
        assertFalse(parsed.safetyFiltered)
        assertTrue(parsed.petReplyEn.contains("astronaut"))
    }
}
