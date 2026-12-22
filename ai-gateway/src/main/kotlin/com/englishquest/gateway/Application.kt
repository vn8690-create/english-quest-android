package com.englishquest.gateway

import com.englishquest.core.model.TutorTurnRequest
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class HealthResponse(
    val status: String,
    val service: String,
    val geminiConfiguredOnServer: Boolean,
)

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        gatewayModule()
    }.start(wait = true)
}

fun Application.gatewayModule(
    service: GeminiGatewayService = GeminiGatewayService(),
    geminiConfigured: () -> Boolean = { !System.getenv("GEMINI_API_KEY").isNullOrBlank() },
) {
    install(CallLogging)
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            },
        )
    }
    install(StatusPages) {
        exception<Throwable> { call, _ ->
            call.respond(
                HttpStatusCode.BadRequest,
                mapOf("error" to "Invalid tutor request payload"),
            )
        }
    }

    routing {
        get("/health") {
            call.respond(
                HealthResponse(
                    status = "ok",
                    service = "english-quest-ai-gateway",
                    geminiConfiguredOnServer = geminiConfigured(),
                ),
            )
        }

        post("/v1/tutor/turn") {
            val request = call.receive<TutorTurnRequest>()
            val reply = service.handleTutorTurn(request)
            call.respond(HttpStatusCode.OK, reply)
        }
    }
}
