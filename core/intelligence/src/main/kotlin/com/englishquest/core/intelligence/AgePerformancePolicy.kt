package com.englishquest.core.intelligence

import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.CefrBand
import com.englishquest.core.model.DifficultyCalibration
import com.englishquest.core.model.LearnerContextSnapshot

/**
 * Decouples chronological age (UI ergonomics, safety, session length)
 * from actual English proficiency (CEFR band, scaffolding, distractor count, TTS speed).
 */
class AgePerformancePolicy {

    fun calibrate(snapshot: LearnerContextSnapshot): DifficultyCalibration {
        val stage = snapshot.profile.ageStage
        val performanceBand = snapshot.skills.toEstimatedCefrBand(stage)
        val effectiveBand = resolveEffectiveBand(snapshot.cefrBand, performanceBand)

        val baseOptions = when (stage) {
            AgeStage.EARLY_3_5 -> 2
            AgeStage.PRIMARY_6_8 -> 3
            AgeStage.UPPER_9_11 -> 3
            AgeStage.TEEN_12_15 -> 4
        }

        // Performance adjusts cognitive load independently of age
        val optionCount = when {
            snapshot.sessionFatigueLevel >= 0.7f -> (baseOptions - 1).coerceAtLeast(2)
            snapshot.skills.overallScore >= 0.75f -> (baseOptions + 1).coerceAtMost(4)
            snapshot.skills.overallScore <= 0.25f -> (baseOptions - 1).coerceAtLeast(2)
            else -> baseOptions
        }

        // Adjust speech speed by both age and actual listening accuracy
        val listeningDelta = when {
            snapshot.speechSummary.listeningAccuracy >= 0.88f -> 0.06f
            snapshot.speechSummary.listeningAccuracy <= 0.55f -> -0.08f
            else -> 0f
        }
        val speechRate = (stage.defaultTtsRate + listeningDelta).coerceIn(0.68f, 1.08f)

        val showVietnameseScaffold = when {
            stage == AgeStage.EARLY_3_5 || stage == AgeStage.PRIMARY_6_8 -> true
            effectiveBand.order >= CefrBand.B1_INTERMEDIATE.order && snapshot.skills.reading >= 0.70f -> false
            else -> true
        }

        return DifficultyCalibration(
            targetCefrBand = effectiveBand,
            targetSuccessProbability = 0.80f,
            optionCount = optionCount,
            ttsSpeechRate = speechRate,
            showVietnameseScaffold = showVietnameseScaffold,
            showVisualCues = stage != AgeStage.TEEN_12_15 || snapshot.skills.vocabulary < 0.50f,
            maxHintsBeforeModel = 3,
        )
    }

    fun allowedActivitiesFor(stage: AgeStage, effectiveBand: CefrBand): List<ActivityType> {
        val base = when (stage) {
            AgeStage.EARLY_3_5 -> listOf(
                ActivityType.VISUAL_RECOGNITION,
                ActivityType.SONG_CHANT_ECHO,
                ActivityType.VOCAB_SPACED_REVIEW,
                ActivityType.SPEAKING_ECHO_GAME,
            )
            AgeStage.PRIMARY_6_8 -> listOf(
                ActivityType.PHONICS_BLENDING,
                ActivityType.VOCAB_SPACED_REVIEW,
                ActivityType.SPEAKING_ECHO_GAME,
                ActivityType.SENTENCE_CONSTRUCTION,
            )
            AgeStage.UPPER_9_11 -> listOf(
                ActivityType.GRADED_READING,
                ActivityType.GRAMMAR_RESCUE,
                ActivityType.SENTENCE_CONSTRUCTION,
                ActivityType.GUIDED_CONVERSATION,
                ActivityType.VOCAB_SPACED_REVIEW,
            )
            AgeStage.TEEN_12_15 -> listOf(
                ActivityType.GUIDED_CONVERSATION,
                ActivityType.WRITING_AND_REASONING,
                ActivityType.MINI_PRESENTATION,
                ActivityType.GRADED_READING,
                ActivityType.GRAMMAR_RESCUE,
            )
        }

        // Performance-driven enrichment: advanced younger learners unlock higher skills gently;
        // older beginners include spaced vocab & phonics support inside age-respectful UI.
        val bonus = mutableListOf<ActivityType>()
        if (stage == AgeStage.EARLY_3_5 && effectiveBand.order >= CefrBand.PRE_A1_PLUS.order) {
            bonus += ActivityType.PHONICS_BLENDING
        }
        if (stage == AgeStage.PRIMARY_6_8 && effectiveBand.order >= CefrBand.A1_PLUS.order) {
            bonus += ActivityType.GRADED_READING
        }
        if (stage == AgeStage.TEEN_12_15 && effectiveBand.order <= CefrBand.A1_PLUS.order) {
            bonus += ActivityType.VOCAB_SPACED_REVIEW
            bonus += ActivityType.SPEAKING_ECHO_GAME
        }
        return (base + bonus).distinct()
    }

    fun expectedLatencyMsFor(stage: AgeStage): Long = when (stage) {
        AgeStage.EARLY_3_5 -> 6500L
        AgeStage.PRIMARY_6_8 -> 5500L
        AgeStage.UPPER_9_11 -> 4500L
        AgeStage.TEEN_12_15 -> 4000L
    }

    private fun resolveEffectiveBand(current: CefrBand, estimated: CefrBand): CefrBand {
        val avg = (current.order + estimated.order) / 2
        return CefrBand.entries[avg.coerceIn(0, CefrBand.entries.lastIndex)]
    }
}
