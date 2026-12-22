package com.englishquest.core.model

import kotlinx.serialization.Serializable

/**
 * Strictly sanitized request sent from Android to the Server-Side Kotlin Ktor AI Gateway.
 * NEVER contains API keys, real full names, emails, phone numbers, addresses, or raw child audio.
 */
@Serializable
data class TutorTurnRequest(
    val anonymousSessionId: String,
    val childNickname: String,
    val age: Int,
    val ageStage: AgeStage,
    val cefrBand: CefrBand,
    val petSpecies: PetSpecies,
    val petName: String,
    val petMemoryHighlights: List<String>,
    val currentActivity: ActivityType,
    val targetWords: List<String>,
    val strugglePhonemes: List<String>,
    val learnerInterests: List<String>,
    val learnerUtterance: String,
    val hintLevelRequested: Int = 0,
    val recentTurns: List<SanitizedTurn> = emptyList(),
)

@Serializable
data class SanitizedTurn(
    val speaker: String, // "child" or "pet"
    val textEn: String,
)

@Serializable
data class TutorTurnResponse(
    val petReplyEn: String,
    val petReplyVi: String,
    val petEmotion: PetEmotionState,
    val gentleHintOrFeedbackVi: String,
    val suggestedChildReplies: List<String>,
    val memoryWorthyFactVi: String? = null,
    val servedByCloudAi: Boolean = true,
    val safetyFiltered: Boolean = false,
)
