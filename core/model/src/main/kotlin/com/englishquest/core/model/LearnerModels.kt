package com.englishquest.core.model

import kotlinx.serialization.Serializable

/**
 * Minimal, child-safe learner profile (no full real name, email, phone, or location).
 */
@Serializable
data class LearnerProfile(
    val id: String = "primary_child",
    val nickname: String = "Bạn Nhỏ",
    val age: Int = 7,
    val preferredInterests: List<String> = listOf("animals", "space", "stories"),
    val createdAtEpochMs: Long = 0L,
    val lastActiveEpochMs: Long = 0L,
) {
    val ageStage: AgeStage get() = AgeStage.fromAge(age)
}

@Serializable
data class SkillProficiency(
    val listening: Float = 0.35f,     // 0.0 .. 1.0
    val speaking: Float = 0.30f,      // 0.0 .. 1.0
    val vocabulary: Float = 0.35f,    // 0.0 .. 1.0
    val grammar: Float = 0.30f,       // 0.0 .. 1.0
    val reading: Float = 0.30f,       // 0.0 .. 1.0
    val writing: Float = 0.25f,       // 0.0 .. 1.0
) {
    val overallScore: Float
        get() = (listening + speaking + vocabulary + grammar + reading + writing) / 6f

    fun toEstimatedCefrBand(defaultStage: AgeStage): CefrBand {
        val base = CefrBand.defaultFor(defaultStage)
        return when {
            overallScore >= 0.85f -> base.shift(2)
            overallScore >= 0.68f -> base.shift(1)
            overallScore <= 0.22f -> base.shift(-1)
            else -> base
        }
    }
}

/**
 * Spaced-repetition (FSRS / SM-2 inspired) mastery state for an individual vocabulary item.
 */
@Serializable
data class VocabMastery(
    val itemId: String,
    val word: String,
    val familiarity: Float = 0.0f,        // 0.0 .. 1.0
    val stabilityDays: Double = 0.5,      // Predicted days until 90% retrievability
    val easeFactor: Double = 2.5,
    val exposures: Int = 0,
    val correctStreak: Int = 0,
    val hintsUsedTotal: Int = 0,
    val lastReviewedEpochMs: Long = 0L,
    val nextReviewEpochMs: Long = 0L,
)

/**
 * Bayesian Knowledge Tracing (BKT) state for a grammar pattern.
 */
@Serializable
data class GrammarMastery(
    val patternId: String,
    val titleVi: String,
    val masteryProbability: Float = 0.25f, // P(L_n) in [0.05, 0.99]
    val consecutiveCorrect: Int = 0,
    val attempts: Int = 0,
    val recentErrorTags: List<String> = emptyList(),
    val lastPracticedEpochMs: Long = 0L,
)

/**
 * Tracks specific pronunciation difficulties (e.g., final /t/, /s/, /θ/, /r/-/l/ for Vietnamese learners).
 */
@Serializable
data class PhonemeDifficulty(
    val phonemeTag: String,
    val sampleWord: String,
    val difficultyScore: Float,       // 0.0 (easy) .. 1.0 (needs gentle practice)
    val attempts: Int,
    val lastScore: Int,               // 0 .. 100
    val lastPracticedEpochMs: Long,
)

@Serializable
data class MistakeRecord(
    val conceptId: String,
    val conceptLabel: String,
    val mistakeType: String,          // e.g. "meaning_confusion", "word_order", "pronunciation_ending"
    val occurrenceCount: Int,
    val lastOccurredEpochMs: Long,
    val resolved: Boolean = false,
)

@Serializable
data class SpeechPerformanceSummary(
    val averagePronunciationScore: Int = 75,
    val listeningAccuracy: Float = 0.75f,
    val averageResponseLatencyMs: Long = 4500L,
    val speakingSessionsCompleted: Int = 0,
)

@Serializable
data class RetentionProfile(
    val decayMultiplier: Double = 1.0, // < 1.0 forgets faster; > 1.0 retains longer
    val rollingPaceIndex: Float = 1.0f, // 0.6 (careful) .. 1.5 (fast)
    val delayedRecallSuccessRate: Float = 0.8f,
)

@Serializable
data class ActivityPreference(
    val activityType: ActivityType,
    val completionCount: Int = 0,
    val enjoymentScore: Float = 0.5f, // 0.0 .. 1.0
)

/**
 * Complete on-device learner intelligence snapshot consumed by the 7-Step Pedagogical Decision Engine.
 */
@Serializable
data class LearnerContextSnapshot(
    val profile: LearnerProfile,
    val skills: SkillProficiency = SkillProficiency(),
    val cefrBand: CefrBand = CefrBand.defaultFor(profile.ageStage),
    val vocabMasteries: List<VocabMastery> = emptyList(),
    val grammarMasteries: List<GrammarMastery> = emptyList(),
    val phonemeDifficulties: List<PhonemeDifficulty> = emptyList(),
    val repeatedMistakes: List<MistakeRecord> = emptyList(),
    val speechSummary: SpeechPerformanceSummary = SpeechPerformanceSummary(),
    val retention: RetentionProfile = RetentionProfile(),
    val activityPreferences: List<ActivityPreference> = emptyList(),
    val sessionFatigueLevel: Float = 0.0f, // 0.0 fresh .. 1.0 tired
)
