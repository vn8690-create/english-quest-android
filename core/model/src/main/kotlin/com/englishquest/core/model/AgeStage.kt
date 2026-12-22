package com.englishquest.core.model

import kotlinx.serialization.Serializable

/**
 * Distinct age-adaptive UI & pedagogical experience shells (ages 3–15).
 * Chronological age sets ergonomics, session length, and safety framing —
 * while [CefrBand] and learner performance dynamically calibrate content difficulty.
 */
@Serializable
enum class AgeStage(
    val minAge: Int,
    val maxAge: Int,
    val labelVi: String,
    val badgeEn: String,
    val defaultTtsRate: Float,
    val recommendedSessionMinutes: Int,
) {
    EARLY_3_5(
        minAge = 3,
        maxAge = 5,
        labelVi = "Mầm Non (3–5 tuổi)",
        badgeEn = "Little Sprouts",
        defaultTtsRate = 0.78f,
        recommendedSessionMinutes = 4,
    ),
    PRIMARY_6_8(
        minAge = 6,
        maxAge = 8,
        labelVi = "Tiểu Học Nhỏ (6–8 tuổi)",
        badgeEn = "Young Explorers",
        defaultTtsRate = 0.86f,
        recommendedSessionMinutes = 8,
    ),
    UPPER_9_11(
        minAge = 9,
        maxAge = 11,
        labelVi = "Tiểu Học Lớn (9–11 tuổi)",
        badgeEn = "Rising Heroes",
        defaultTtsRate = 0.94f,
        recommendedSessionMinutes = 12,
    ),
    TEEN_12_15(
        minAge = 12,
        maxAge = 15,
        labelVi = "THCS (12–15 tuổi)",
        badgeEn = "Teen Masters",
        defaultTtsRate = 1.0f,
        recommendedSessionMinutes = 15,
    );

    companion object {
        fun fromAge(age: Int): AgeStage {
            val clamped = age.coerceIn(3, 15)
            return entries.first { clamped in it.minAge..it.maxAge }
        }
    }
}

/**
 * Fine-grained English proficiency bands independent of chronological age.
 * Allows precocious younger learners to advance or older beginners to build fundamentals
 * without childish visuals.
 */
@Serializable
enum class CefrBand(val order: Int, val label: String) {
    PRE_A1_STARTER(0, "Pre-A1 Starter"),
    PRE_A1_PLUS(1, "Pre-A1+"),
    A1_MOVER(2, "A1 Mover"),
    A1_PLUS(3, "A1+"),
    A2_FLYER(4, "A2 Flyer"),
    A2_PLUS(5, "A2+"),
    B1_INTERMEDIATE(6, "B1"),
    B1_PLUS(7, "B1+");

    fun shift(delta: Int): CefrBand {
        val target = (order + delta).coerceIn(0, entries.lastIndex)
        return entries[target]
    }

    companion object {
        fun defaultFor(stage: AgeStage): CefrBand = when (stage) {
            AgeStage.EARLY_3_5 -> PRE_A1_STARTER
            AgeStage.PRIMARY_6_8 -> A1_MOVER
            AgeStage.UPPER_9_11 -> A2_FLYER
            AgeStage.TEEN_12_15 -> B1_INTERMEDIATE
        }
    }
}
