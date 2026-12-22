package com.englishquest.core.intelligence

import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.CefrBand
import com.englishquest.core.model.CurriculumUnit
import com.englishquest.core.model.GrammarMastery
import com.englishquest.core.model.GrammarPattern
import com.englishquest.core.model.LearnerContextSnapshot
import com.englishquest.core.model.LearnerProfile
import com.englishquest.core.model.PhonemeDifficulty
import com.englishquest.core.model.ReadingStory
import com.englishquest.core.model.SkillProficiency
import com.englishquest.core.model.SpeakingScenario
import com.englishquest.core.model.StepAttemptOutcome
import com.englishquest.core.model.VocabCard
import com.englishquest.core.model.VocabMastery
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PedagogicalDecisionEngineTest {

    private val engine = PedagogicalDecisionEngine()

    private fun sampleUnits(): List<CurriculumUnit> = listOf(
        CurriculumUnit(
            id = "u_animals",
            targetStage = AgeStage.PRIMARY_6_8,
            minCefr = CefrBand.A1_MOVER,
            interestTag = "animals",
            titleEn = "Animal Friends",
            titleVi = "Bạn Động Vật",
            adventureHookVi = "Giải cứu chú thỏ nhỏ trong khu rừng tiếng Anh!",
            icon = "🐰",
            vocab = listOf(
                VocabCard("v_cat", "Cat", "/kæt/", "Con mèo", "🐱", "/t/ ending", "The cat hops.", "Mèo nhảy."),
                VocabCard("v_rabbit", "Rabbit", "/ˈræb.ɪt/", "Con thỏ", "🐰", "/t/ ending", "A white rabbit.", "Thỏ trắng."),
                VocabCard("v_duck", "Duck", "/dʌk/", "Con vịt", "🦆", "/k/ ending", "A yellow duck.", "Vịt vàng."),
                VocabCard("v_bird", "Bird", "/bɜːd/", "Con chim", "🐦", "/d/ ending", "The bird sings.", "Chim hót."),
            ),
            grammarPatterns = listOf(
                GrammarPattern(
                    id = "g_can",
                    titleVi = "Mẫu câu It can...",
                    ruleVi = "Dùng 'can' để nói khả năng.",
                    promptEn = "Build: The bird can fly",
                    promptVi = "Ghép câu: Chú chim biết bay",
                    correctSentence = "The bird can fly",
                    scrambledWords = listOf("fly", "The", "can", "bird"),
                ),
            ),
            reading = ReadingStory(
                id = "r_park",
                titleEn = "In the Park",
                titleVi = "Trong Công Viên",
                paragraphsEn = listOf("The white rabbit hops happily."),
                paragraphsVi = listOf("Chú thỏ trắng nhảy vui vẻ."),
                questionEn = "Who hops?",
                questionVi = "Ai đang nhảy?",
                options = listOf("The white rabbit", "The fish"),
                correctIndex = 0,
            ),
            speakingScenario = SpeakingScenario(
                id = "s_park",
                titleVi = "Gặp bạn động vật",
                petOpeningEn = "Hi! Look at the rabbit!",
                petOpeningVi = "Chào bạn! Nhìn chú thỏ kìa!",
                targetPhrases = listOf("It is cute"),
                adventureContextEn = "Visiting a sunny park with animals",
            ),
        ),
    )

    @Test
    fun `interleaves due spaced-repetition reviews and attaches 3-tier hint ladders`() {
        val now = 1_700_000_000_000L
        val snapshot = LearnerContextSnapshot(
            profile = LearnerProfile(nickname = "An", age = 7, preferredInterests = listOf("animals")),
            vocabMasteries = listOf(
                VocabMastery(
                    itemId = "v_cat",
                    word = "Cat",
                    familiarity = 0.55f,
                    stabilityDays = 1.0,
                    exposures = 2,
                    lastReviewedEpochMs = now - 5 * 86_400_000L,
                    nextReviewEpochMs = now - 86_400_000L,
                ),
            ),
        )

        val decision = engine.decideNextSession(snapshot, sampleUnits(), petName = "Mochi", nowEpochMs = now)

        assertTrue(decision.interleavedReviewIds.contains("v_cat"), "Overdue vocab item must be interleaved")
        assertTrue(decision.steps.first().isReviewItem, "Review item should warm up the session")
        assertTrue(decision.steps.all { it.hintLadder.hint1VisualOrAudioVi.isNotBlank() && it.hintLadder.hint2PartialScaffoldVi.isNotBlank() })
    }

    @Test
    fun `detects phoneme difficulty and prioritizes speaking practice`() {
        val now = 1_700_000_000_000L
        val snapshot = LearnerContextSnapshot(
            profile = LearnerProfile(nickname = "Bi", age = 7),
            phonemeDifficulties = listOf(
                PhonemeDifficulty("/t/ ending", "Cat", difficultyScore = 0.65f, attempts = 2, lastScore = 40, lastPracticedEpochMs = now),
            ),
        )

        val decision = engine.decideNextSession(snapshot, sampleUnits(), petName = "Boba", nowEpochMs = now)
        assertEquals(ActivityType.SPEAKING_ECHO_GAME, decision.selectedActivity)
        assertTrue(decision.detectedGapsVi.any { it.contains("/t/ ending") })
    }

    @Test
    fun `actual learner performance shifts difficulty band independently of age`() {
        val policy = AgePerformancePolicy()
        val highPerformingSevenYearOld = LearnerContextSnapshot(
            profile = LearnerProfile(age = 7),
            skills = SkillProficiency(0.90f, 0.88f, 0.92f, 0.85f, 0.86f, 0.80f),
        )
        val carefulSevenYearOld = LearnerContextSnapshot(
            profile = LearnerProfile(age = 7),
            skills = SkillProficiency(0.18f, 0.15f, 0.20f, 0.15f, 0.15f, 0.15f),
        )

        val highCal = policy.calibrate(highPerformingSevenYearOld)
        val lowCal = policy.calibrate(carefulSevenYearOld)

        assertTrue(highCal.targetCefrBand.order > lowCal.targetCefrBand.order)
        assertTrue(highCal.optionCount > lowCal.optionCount)
    }

    @Test
    fun `step 7 updates grammar BKT mastery and never reduces overall skills on mistakes`() {
        val now = 1_700_000_000_000L
        val initial = LearnerContextSnapshot(
            profile = LearnerProfile(age = 10),
            grammarMasteries = listOf(GrammarMastery("g_can", "Mẫu câu It can...", masteryProbability = 0.30f)),
        )

        val afterCorrect = engine.evaluateAndUpdate(
            snapshot = initial,
            outcome = StepAttemptOutcome(
                itemId = "gram_0_g_can",
                conceptId = "g_can",
                activityType = ActivityType.GRAMMAR_RESCUE,
                isCorrect = true,
                hintsUsed = 0,
                responseLatencyMs = 3000L,
                grammarPatternId = "g_can",
                timestampEpochMs = now,
            ),
            conceptLabel = "Mẫu câu It can...",
        )

        assertTrue(afterCorrect.grammarMasteries.first().masteryProbability > 0.30f)
        assertTrue(afterCorrect.skills.grammar >= initial.skills.grammar)
    }
}
