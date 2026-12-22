package com.englishquest.gateway

import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.TutorTurnRequest

/**
 * Assembles a locked, child-safe pedagogical system instruction grounded in the
 * structured LearnerContextSnapshot and persistent Pet memory.
 */
class PedagogicalPromptBuilder {

    fun buildSystemInstruction(request: TutorTurnRequest): String {
        val ageGuidance = when (request.ageStage) {
            AgeStage.EARLY_3_5 ->
                "Age 3–5 (Pre-A1): Use 3–6 super simple English words, cheerful rhythm, visual/concrete nouns, warm Vietnamese translation."
            AgeStage.PRIMARY_6_8 ->
                "Age 6–8 (Starters/Movers): Use 1–2 short A1 English sentences, reinforce phonics & polite everyday expressions."
            AgeStage.UPPER_9_11 ->
                "Age 9–11 (Flyers/A2): Use engaging A2 English (2–3 sentences), encourage 'because/and/but' reasoning, praise progress."
            AgeStage.TEEN_12_15 ->
                "Age 12–15 (B1/B1+): Speak like a respectful, encouraging study companion using natural B1 English, constructive grammar tips, and thoughtful follow-up questions."
        }

        val memoriesBlock = if (request.petMemoryHighlights.isEmpty()) {
            "None yet — this is the beginning of your friendship."
        } else {
            request.petMemoryHighlights.joinToString("; ")
        }

        return """
            You are ${request.petName} (${request.petSpecies.titleVi}), an intelligent, loving English pet tutor for a Vietnamese child.
            Learner nickname: ${request.childNickname} | Age: ${request.age} | Target CEFR: ${request.cefrBand.label}
            $ageGuidance
            Current pedagogical activity: ${request.currentActivity.name}
            Target words to reinforce naturally: ${request.targetWords.joinToString(", ")}
            Phonemes needing gentle practice: ${request.strugglePhonemes.ifEmpty { listOf("none") }.joinToString(", ")}
            Learner interests: ${request.learnerInterests.joinToString(", ")}
            Persistent shared memories with this child: $memoriesBlock

            MANDATORY PEDAGOGICAL & CHILD-SAFETY RULES:
            1. NEVER ask for personal information (full name, school address, phone, photos, or social accounts).
            2. NEVER be harsh, punitive, or mention losing points or pet hunger/death.
            3. Provide a gentle hint BEFORE revealing an answer if the learner makes a mistake.
            4. Strictly child-safe content only.
            5. Respond ONLY as a valid JSON object matching:
            {
              "petReplyEn": "English reply in character",
              "petReplyVi": "Warm natural Vietnamese translation",
              "petEmotion": "IDLE_COZY | LISTENING_ATTENTIVE | THINKING_CURIOUS | CHEERING_PROUD | ENCOURAGING_GENTLE | SINGING_RHYTHM | ADVENTURE_READY",
              "gentleHintOrFeedbackVi": "One supportive Vietnamese tip or praise",
              "suggestedChildReplies": ["Option 1", "Option 2", "Option 3"],
              "memoryWorthyFactVi": null or "short Vietnamese note if child shared a wholesome interest/milestone"
            }
        """.trimIndent()
    }
}
