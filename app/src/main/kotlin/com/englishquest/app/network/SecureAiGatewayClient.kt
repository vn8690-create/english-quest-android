package com.englishquest.app.network

import com.englishquest.core.model.PetState
import com.englishquest.core.model.TutorTurnRequest
import com.englishquest.core.model.TutorTurnResponse
import com.englishquest.core.pet.PetCompanionEngine
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Communicates with the secure server-side Kotlin Ktor Gemini AI Gateway.
 *
 * STRICT SECURITY INVARIANT:
 * - Zero Gemini API keys exist in this client or anywhere in the Android APK.
 * - Automatically falls back to on-device [PetCompanionEngine] offline tutor
 *   whenever offline, unreachable, or disabled by Parent Zone settings.
 */
class SecureAiGatewayClient(
    private val petEngine: PetCompanionEngine,
) {
    private val httpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                },
            )
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 12_000
            connectTimeoutMillis = 6_000
        }
    }

    suspend fun requestTutorTurn(
        gatewayBaseUrl: String,
        cloudAiEnabled: Boolean,
        pet: PetState,
        request: TutorTurnRequest,
    ): TutorTurnResponse {
        if (!cloudAiEnabled || gatewayBaseUrl.isBlank()) {
            return petEngine.buildOfflineTutorReply(pet, request)
        }

        return runCatching {
            httpClient.post("${gatewayBaseUrl.trimEnd('/')}/v1/tutor/turn") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body<TutorTurnResponse>()
        }.getOrElse {
            petEngine.buildOfflineTutorReply(pet, request)
        }
    }
}
