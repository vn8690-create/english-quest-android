package com.englishquest.core.intelligence

import com.englishquest.core.model.GrammarMastery
import com.englishquest.core.model.RetentionProfile
import com.englishquest.core.model.VocabMastery
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/**
 * Combines an FSRS/SM-2 inspired forgetting curve for vocabulary retention
 * with Bayesian Knowledge Tracing (BKT) for grammar skill mastery.
 */
class MasteryEngine {

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000.0
        // BKT parameters tuned for supportive children's learning
        private const val BKT_TRANSIT = 0.18f
        private const val BKT_SLIP = 0.12f
        private const val BKT_GUESS = 0.22f
    }

    /**
     * Computes current memory retrievability R(t) in [0, 1] using exponential decay.
     */
    fun estimateRetrievability(mastery: VocabMastery, nowEpochMs: Long): Double {
        if (mastery.exposures == 0 || mastery.lastReviewedEpochMs <= 0L) return 0.0
        val elapsedDays = max(0.0, (nowEpochMs - mastery.lastReviewedEpochMs) / MILLIS_PER_DAY)
        val stability = max(0.25, mastery.stabilityDays)
        return exp(-elapsedDays / (stability * 3.2)).coerceIn(0.0, 1.0)
    }

    fun isDueForReview(mastery: VocabMastery, nowEpochMs: Long): Boolean {
        if (mastery.exposures == 0) return false
        return mastery.nextReviewEpochMs <= nowEpochMs || estimateRetrievability(mastery, nowEpochMs) < 0.72
    }

    fun updateVocabMastery(
        current: VocabMastery,
        isCorrect: Boolean,
        hintsUsed: Int,
        retention: RetentionProfile,
        nowEpochMs: Long,
    ): VocabMastery {
        val quality = when {
            !isCorrect -> 1
            hintsUsed >= 2 -> 3
            hintsUsed == 1 -> 4
            else -> 5
        }

        val nextEase = (current.easeFactor + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)))
            .coerceIn(1.3, 3.0)

        val nextStreak = if (isCorrect && hintsUsed <= 1) current.correctStreak + 1 else 0
        val nextStabilityDays = if (isCorrect) {
            val hintPenalty = if (hintsUsed > 0) 0.72 else 1.0
            val baseGrowth = when (current.exposures) {
                0 -> 1.0
                1 -> 2.5
                else -> current.stabilityDays * nextEase * hintPenalty
            }
            (baseGrowth * retention.decayMultiplier).coerceIn(0.5, 90.0)
        } else {
            // Gentle short review interval rather than harsh reset
            max(0.25, current.stabilityDays * 0.45)
        }

        val deltaFamiliarity = when {
            isCorrect && hintsUsed == 0 -> 0.24f
            isCorrect && hintsUsed == 1 -> 0.14f
            isCorrect -> 0.08f
            else -> -0.06f // Never erases overall learning progress
        }

        val nextFamiliarity = (current.familiarity + deltaFamiliarity).coerceIn(0.05f, 1.0f)
        val nextReviewMs = nowEpochMs + (nextStabilityDays * MILLIS_PER_DAY).toLong()

        return current.copy(
            familiarity = nextFamiliarity,
            stabilityDays = nextStabilityDays,
            easeFactor = nextEase,
            exposures = current.exposures + 1,
            correctStreak = nextStreak,
            hintsUsedTotal = current.hintsUsedTotal + hintsUsed,
            lastReviewedEpochMs = nowEpochMs,
            nextReviewEpochMs = nextReviewMs,
        )
    }

    /**
     * Bayesian Knowledge Tracing (BKT) posterior update for grammar patterns.
     */
    fun updateGrammarMastery(
        current: GrammarMastery,
        isCorrect: Boolean,
        hintsUsed: Int,
        errorTag: String?,
        nowEpochMs: Long,
    ): GrammarMastery {
        val prior = current.masteryProbability.coerceIn(0.05f, 0.99f)
        val observedSuccess = isCorrect && hintsUsed <= 1

        val posteriorGivenObs = if (observedSuccess) {
            val num = prior * (1f - BKT_SLIP)
            val den = num + (1f - prior) * BKT_GUESS
            num / max(0.001f, den)
        } else {
            val num = prior * BKT_SLIP
            val den = num + (1f - prior) * (1f - BKT_GUESS)
            num / max(0.001f, den)
        }

        val nextMastery = (posteriorGivenObs + (1f - posteriorGivenObs) * BKT_TRANSIT)
            .coerceIn(0.08f, 0.99f)

        val updatedErrors = if (!isCorrect && !errorTag.isNullOrBlank()) {
            (listOf(errorTag) + current.recentErrorTags).distinct().take(4)
        } else {
            current.recentErrorTags
        }

        return current.copy(
            masteryProbability = nextMastery,
            consecutiveCorrect = if (isCorrect) current.consecutiveCorrect + 1 else 0,
            attempts = current.attempts + 1,
            recentErrorTags = updatedErrors,
            lastPracticedEpochMs = nowEpochMs,
        )
    }

    fun updateRetentionProfile(
        current: RetentionProfile,
        wasDelayedReview: Boolean,
        isCorrect: Boolean,
        responseLatencyMs: Long,
        expectedLatencyMs: Long,
    ): RetentionProfile {
        val paceRatio = (expectedLatencyMs.toFloat() / max(1200L, responseLatencyMs).toFloat())
            .coerceIn(0.6f, 1.5f)
        val nextPace = (current.rollingPaceIndex * 0.8f + paceRatio * 0.2f).coerceIn(0.6f, 1.5f)

        if (!wasDelayedReview) {
            return current.copy(rollingPaceIndex = nextPace)
        }

        val recallSample = if (isCorrect) 1.0f else 0.0f
        val nextRecall = (current.delayedRecallSuccessRate * 0.8f + recallSample * 0.2f).coerceIn(0.2f, 1.0f)
        val nextDecay = when {
            nextRecall >= 0.85f -> min(1.35, current.decayMultiplier + 0.04)
            nextRecall <= 0.55f -> max(0.70, current.decayMultiplier - 0.05)
            else -> current.decayMultiplier
        }
        return RetentionProfile(
            decayMultiplier = nextDecay,
            rollingPaceIndex = nextPace,
            delayedRecallSuccessRate = nextRecall,
        )
    }
}
