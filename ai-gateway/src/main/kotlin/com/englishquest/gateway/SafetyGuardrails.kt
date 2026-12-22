package com.englishquest.gateway

import com.englishquest.core.model.PetEmotionState
import com.englishquest.core.model.TutorTurnRequest
import com.englishquest.core.model.TutorTurnResponse

/**
 * Child-safety input/output guardrails & PII scrubber executed strictly server-side
 * before calling Gemini and before returning any text to the Android app.
 */
class SafetyGuardrails {

    private val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val phoneRegex = Regex("(\\+?\\d[\\d\\s().-]{7,}\\d)")
    private val urlRegex = Regex("https?://\\S+|www\\.\\S+", RegexOption.IGNORE_CASE)

    private val blockedKeywords = listOf(
        "weapon", "kill", "suicide", "self-harm", "drugs", "alcohol",
        "porn", "sex", "nude", "gamble", "casino", "meet me in person",
        "home address", "credit card", "password",
    )

    fun scrubPii(raw: String): String = raw
        .replace(emailRegex, "[redacted-email]")
        .replace(phoneRegex, "[redacted-number]")
        .replace(urlRegex, "[redacted-link]")
        .trim()

    fun isUnsafeForChildren(text: String): Boolean {
        val lower = text.lowercase()
        return blockedKeywords.any { lower.contains(it) }
    }

    fun buildSafeRedirect(request: TutorTurnRequest): TutorTurnResponse {
        val word = request.targetWords.firstOrNull() ?: "rainbow"
        return TutorTurnResponse(
            petReplyEn = "Let’s keep our adventure fun and friendly, ${request.childNickname}! Can you make a sentence with \"$word\"?",
            petReplyVi = "Chúng mình giữ câu chuyện thật vui vẻ và thân thiện nhé ${request.childNickname}! Bạn thử đặt một câu với từ \"$word\" cùng ${request.petName} nào!",
            petEmotion = PetEmotionState.ENCOURAGING_GENTLE,
            gentleHintOrFeedbackVi = "Chủ đề đó chưa phù hợp với góc học tập của chúng mình. Hãy quay lại chuyến phiêu lưu tiếng Anh nhé!",
            suggestedChildReplies = listOf("I like $word!", "Let’s learn a new word!", "Tell me a fun story!"),
            servedByCloudAi = false,
            safetyFiltered = true,
        )
    }
}
