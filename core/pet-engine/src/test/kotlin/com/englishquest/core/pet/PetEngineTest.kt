package com.englishquest.core.pet

import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.LearnerContextSnapshot
import com.englishquest.core.model.LearnerProfile
import com.englishquest.core.model.PetEmotionState
import com.englishquest.core.model.PetGrowthStage
import com.englishquest.core.model.PetState
import com.englishquest.core.model.StepAttemptOutcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PetEngineTest {

    private val engine = PetCompanionEngine()

    @Test
    fun `inactivity of 30 days NEVER reduces friendship, xp, or growth stage`() {
        val day0 = 1_700_000_000_000L
        val day30 = day0 + 30L * 86_400_000L
        val pet = PetState(
            customName = "Piko",
            learningXp = 350,
            friendshipPoints = 120,
            unlockedAdventures = listOf("Khu Vườn Chữ Cái", "Tiệm Bánh Phép Thuật", "Đảo Khoa Học & Vũ Trụ"),
            lastInteractionEpochMs = day0,
        )
        val snapshot = LearnerContextSnapshot(profile = LearnerProfile(nickname = "Minh", age = 9))

        val (afterReturn, line) = engine.welcomeAfterReturn(pet, snapshot, day30)

        assertEquals(350, afterReturn.learningXp)
        assertEquals(120, afterReturn.friendshipPoints)
        assertEquals(PetGrowthStage.ADVENTURE_PARTNER, afterReturn.growthStage)
        assertEquals(pet.unlockedAdventures, afterReturn.unlockedAdventures)
        assertEquals(PetEmotionState.CHEERING_PROUD, line.emotion)
    }

    @Test
    fun `mistakes NEVER decrease friendship or learning xp and trigger gentle encouragement`() {
        val pet = PetState(customName = "Mochi", learningXp = 50, friendshipPoints = 25)
        val (updated, line) = engine.reactToLearningOutcome(
            pet = pet,
            outcome = StepAttemptOutcome(
                itemId = "s1",
                conceptId = "v_apple",
                activityType = ActivityType.VISUAL_RECOGNITION,
                isCorrect = false,
                hintsUsed = 1,
                responseLatencyMs = 4000L,
                timestampEpochMs = 1_700_000_000_000L,
            ),
            conceptLabel = "Apple",
            childNickname = "Na",
        )

        assertTrue(updated.learningXp >= pet.learningXp)
        assertTrue(updated.friendshipPoints >= pet.friendshipPoints)
        assertEquals(PetEmotionState.ENCOURAGING_GENTLE, updated.emotion)
        assertTrue(line.textVi.contains("gợi ý"))
    }

    @Test
    fun `learning breakthroughs grow pet stage, unlock new adventure, and store persistent memory`() {
        val pet = PetState(customName = "Boba", learningXp = 110, friendshipPoints = 40)
        val (updated, _) = engine.reactToLearningOutcome(
            pet = pet,
            outcome = StepAttemptOutcome(
                itemId = "s2",
                conceptId = "v_strawberry",
                activityType = ActivityType.SPEAKING_ECHO_GAME,
                isCorrect = true,
                hintsUsed = 0,
                responseLatencyMs = 2800L,
                pronunciationScore = 92,
                phonemeFocus = "/str/",
                timestampEpochMs = 1_700_000_010_000L,
            ),
            conceptLabel = "Strawberry",
            childNickname = "Ken",
        )

        assertEquals(PetGrowthStage.CURIOUS_BUDDY, updated.growthStage)
        assertTrue(updated.unlockedAdventures.contains("Tiệm Bánh Phép Thuật"))
        assertTrue(updated.memories.any { it.englishAnchor == "Strawberry" })
        assertTrue(updated.personality.playfulness > pet.personality.playfulness)
    }
}
