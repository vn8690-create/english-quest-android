package com.englishquest.core.intelligence

import com.englishquest.core.model.ActivityPreference
import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.CefrBand
import com.englishquest.core.model.CurriculumUnit
import com.englishquest.core.model.DifficultyCalibration
import com.englishquest.core.model.GrammarMastery
import com.englishquest.core.model.HintLadder
import com.englishquest.core.model.LearnerContextSnapshot
import com.englishquest.core.model.LearningStepItem
import com.englishquest.core.model.MistakeRecord
import com.englishquest.core.model.PedagogicalDecision
import com.englishquest.core.model.SkillProficiency
import com.englishquest.core.model.StepAttemptOutcome
import com.englishquest.core.model.VocabCard
import com.englishquest.core.model.VocabMastery
import kotlin.math.abs

/**
 * Seven-step Pedagogical Decision Engine:
 * 1. Identify what the child understands.
 * 2. Detect knowledge gaps (forgetting curve, repeated mistakes, phonemes, grammar).
 * 3. Select the optimal learning activity & adventure unit.
 * 4. Calibrate difficulty (ZPD, decoupled from age alone).
 * 5. Attach 3-tier Hint Ladders so hints precede answers.
 * 6. Interleave previously learned review items naturally.
 * 7. Evaluate step outcomes and update the LearnerContextSnapshot.
 */
class PedagogicalDecisionEngine(
    private val masteryEngine: MasteryEngine = MasteryEngine(),
    private val pronunciationAnalyzer: PronunciationAnalyzer = PronunciationAnalyzer(),
    private val agePolicy: AgePerformancePolicy = AgePerformancePolicy(),
    private val hintGenerator: HintLadderGenerator = HintLadderGenerator(),
) {

    fun decideNextSession(
        snapshot: LearnerContextSnapshot,
        availableUnits: List<CurriculumUnit>,
        petName: String,
        nowEpochMs: Long,
        requestedActivity: ActivityType? = null,
    ): PedagogicalDecision {
        require(availableUnits.isNotEmpty()) { "Available curriculum units must not be empty." }

        // STEP 1: Identify what the child understands
        val strengths = diagnoseStrengths(snapshot)

        // STEP 2: Detect knowledge gaps (due reviews, unresolved mistakes, tricky phonemes, weak grammar)
        val dueVocab = snapshot.vocabMasteries
            .filter { masteryEngine.isDueForReview(it, nowEpochMs) }
            .sortedBy { masteryEngine.estimateRetrievability(it, nowEpochMs) }

        val unresolvedMistakes = snapshot.repeatedMistakes
            .filter { !it.resolved && it.occurrenceCount >= 2 }
            .sortedByDescending { it.occurrenceCount }

        val trickyPhoneme = snapshot.phonemeDifficulties
            .firstOrNull { it.difficultyScore >= 0.35f }

        val weakGrammar = snapshot.grammarMasteries
            .filter { it.masteryProbability < 0.65f }
            .minByOrNull { it.masteryProbability }

        val detectedGaps = buildDetectedGapsSummary(dueVocab, unresolvedMistakes, trickyPhoneme?.phonemeTag, weakGrammar)

        // STEP 4 (computed ahead to guide activity & unit matching): Calibrate ZPD difficulty
        val calibration = agePolicy.calibrate(snapshot)
        val allowedActivities = agePolicy.allowedActivitiesFor(snapshot.profile.ageStage, calibration.targetCefrBand)

        // STEP 3: Select the optimal learning activity & adventure unit
        val selectedActivity = selectActivity(
            requested = requestedActivity,
            allowed = allowedActivities,
            dueCount = dueVocab.size,
            hasTrickyPhoneme = trickyPhoneme != null,
            hasWeakGrammar = weakGrammar != null,
            snapshot = snapshot,
        )

        val selectedUnit = selectBestUnit(
            units = availableUnits,
            snapshot = snapshot,
            targetBand = calibration.targetCefrBand,
        )

        // STEPS 5 & 6: Build scaffolded steps (with 3-tier Hint Ladders) + Interleave due review items
        val allVocabById = availableUnits.flatMap { it.vocab }.associateBy { it.id }
        val reviewCards = dueVocab
            .mapNotNull { allVocabById[it.itemId] }
            .take(2)

        val steps = buildSessionSteps(
            activity = selectedActivity,
            unit = selectedUnit,
            reviewCards = reviewCards,
            calibration = calibration,
            petName = petName,
            trickyPhoneme = trickyPhoneme?.phonemeTag,
        )

        val rationaleVi = buildRationale(
            activity = selectedActivity,
            unit = selectedUnit,
            dueCount = reviewCards.size,
            trickyPhoneme = trickyPhoneme?.phonemeTag,
            weakGrammar = weakGrammar?.titleVi,
            calibration = calibration,
        )

        return PedagogicalDecision(
            sessionId = "sess_${nowEpochMs}_${selectedUnit.id}",
            selectedActivity = selectedActivity,
            unitId = selectedUnit.id,
            unitTitleVi = selectedUnit.titleVi,
            adventureHookVi = selectedUnit.adventureHookVi,
            rationaleVi = rationaleVi,
            calibration = calibration,
            diagnosedStrengthsVi = strengths,
            detectedGapsVi = detectedGaps,
            steps = steps,
            interleavedReviewIds = reviewCards.map { it.id },
        )
    }

    /**
     * STEP 7: Evaluate a child's step outcome and update every relevant dimension of LearnerContextSnapshot.
     */
    fun evaluateAndUpdate(
        snapshot: LearnerContextSnapshot,
        outcome: StepAttemptOutcome,
        conceptLabel: String,
    ): LearnerContextSnapshot {
        val now = outcome.timestampEpochMs

        val gramId = outcome.grammarPatternId
        val pronScore = outcome.pronunciationScore
        val phoneme = outcome.phonemeFocus

        // 1) Update vocabulary mastery if vocab concept
        val existingVocab = snapshot.vocabMasteries.firstOrNull { it.itemId == outcome.conceptId }
        val wasDelayedReview = existingVocab != null && existingVocab.exposures > 0
        val updatedVocabList = if (gramId == null) {
            val base = existingVocab ?: VocabMastery(itemId = outcome.conceptId, word = conceptLabel)
            val updated = masteryEngine.updateVocabMastery(
                current = base,
                isCorrect = outcome.isCorrect,
                hintsUsed = outcome.hintsUsed,
                retention = snapshot.retention,
                nowEpochMs = now,
            )
            snapshot.vocabMasteries.filterNot { it.itemId == outcome.conceptId } + updated
        } else {
            snapshot.vocabMasteries
        }

        // 2) Update grammar mastery (BKT) if grammar pattern present
        val updatedGrammarList = if (gramId != null) {
            val base = snapshot.grammarMasteries.firstOrNull { it.patternId == gramId }
                ?: GrammarMastery(patternId = gramId, titleVi = conceptLabel)
            val updated = masteryEngine.updateGrammarMastery(
                current = base,
                isCorrect = outcome.isCorrect,
                hintsUsed = outcome.hintsUsed,
                errorTag = outcome.mistakeType,
                nowEpochMs = now,
            )
            snapshot.grammarMasteries.filterNot { it.patternId == gramId } + updated
        } else {
            snapshot.grammarMasteries
        }

        // 3) Update pronunciation / phoneme difficulties
        val updatedPhonemes = if (pronScore != null && !phoneme.isNullOrBlank()) {
            pronunciationAnalyzer.updatePhonemeDifficulty(
                existing = snapshot.phonemeDifficulties,
                phonemeTag = phoneme,
                sampleWord = conceptLabel,
                score = pronScore,
                nowEpochMs = now,
            )
        } else {
            snapshot.phonemeDifficulties
        }

        // 4) Update repeated mistakes log (resolve after confident correct answer)
        val updatedMistakes = updateMistakes(snapshot.repeatedMistakes, outcome, conceptLabel)

        // 5) Update speech performance summary
        val updatedSpeech = if (pronScore != null) {
            val prev = snapshot.speechSummary
            val newAvgPron = ((prev.averagePronunciationScore * 3) + pronScore) / 4
            prev.copy(
                averagePronunciationScore = newAvgPron.coerceIn(0, 100),
                speakingSessionsCompleted = prev.speakingSessionsCompleted + 1,
                averageResponseLatencyMs = ((prev.averageResponseLatencyMs * 3) + outcome.responseLatencyMs) / 4,
            )
        } else {
            val prev = snapshot.speechSummary
            val accSample = if (outcome.isCorrect) 1f else 0f
            prev.copy(
                listeningAccuracy = (prev.listeningAccuracy * 0.85f + accSample * 0.15f).coerceIn(0.1f, 1f),
                averageResponseLatencyMs = ((prev.averageResponseLatencyMs * 3) + outcome.responseLatencyMs) / 4,
            )
        }

        // 6) Update retention & learning speed profile
        val updatedRetention = masteryEngine.updateRetentionProfile(
            current = snapshot.retention,
            wasDelayedReview = wasDelayedReview,
            isCorrect = outcome.isCorrect,
            responseLatencyMs = outcome.responseLatencyMs,
            expectedLatencyMs = agePolicy.expectedLatencyMsFor(snapshot.profile.ageStage),
        )

        // 7) Update skill proficiency & dynamic CEFR band
        val updatedSkills = updateSkills(snapshot.skills, outcome)
        val updatedCefr = updatedSkills.toEstimatedCefrBand(snapshot.profile.ageStage)

        // 8) Update activity preference affinity
        val updatedPrefs = updateActivityPreferences(snapshot.activityPreferences, outcome)

        return snapshot.copy(
            skills = updatedSkills,
            cefrBand = updatedCefr,
            vocabMasteries = updatedVocabList,
            grammarMasteries = updatedGrammarList,
            phonemeDifficulties = updatedPhonemes,
            repeatedMistakes = updatedMistakes,
            speechSummary = updatedSpeech,
            retention = updatedRetention,
            activityPreferences = updatedPrefs,
            profile = snapshot.profile.copy(lastActiveEpochMs = now),
        )
    }

    private fun diagnoseStrengths(snapshot: LearnerContextSnapshot): List<String> {
        val result = mutableListOf<String>()
        val masteredWords = snapshot.vocabMasteries.count { it.familiarity >= 0.7f }
        if (masteredWords > 0) {
            result += "Đã làm chủ $masteredWords từ vựng cốt lõi"
        }
        if (snapshot.skills.listening >= 0.65f) result += "Kỹ năng nghe hiểu rất nhạy bén"
        if (snapshot.skills.speaking >= 0.65f) result += "Tự tin phát âm & phản xạ nói"
        if (snapshot.skills.grammar >= 0.65f) result += "Nắm chắc cấu trúc câu ngữ pháp"
        if (snapshot.profile.preferredInterests.isNotEmpty()) {
            result += "Hào hứng với chủ đề: ${snapshot.profile.preferredInterests.joinToString(", ")}"
        }
        if (result.isEmpty()) {
            result += "Sẵn sàng khám phá những từ tiếng Anh đầu tiên cùng thú cưng"
        }
        return result
    }

    private fun buildDetectedGapsSummary(
        dueVocab: List<VocabMastery>,
        mistakes: List<MistakeRecord>,
        trickyPhoneme: String?,
        weakGrammar: GrammarMastery?,
    ): List<String> {
        val gaps = mutableListOf<String>()
        if (dueVocab.isNotEmpty()) {
            gaps += "${dueVocab.size} từ đến hạn ôn tập theo đường cong ghi nhớ"
        }
        if (mistakes.isNotEmpty()) {
            gaps += "Cần củng cố nhẹ: ${mistakes.take(2).joinToString { it.conceptLabel }}"
        }
        if (trickyPhoneme != null) {
            gaps += "Âm cần luyện thêm nhẹ nhàng: $trickyPhoneme"
        }
        if (weakGrammar != null) {
            gaps += "Mẫu ngữ pháp đang làm quen: ${weakGrammar.titleVi}"
        }
        if (gaps.isEmpty()) {
            gaps += "Chưa có lỗ hổng tồn đọng — phù hợp mở bài học mới!"
        }
        return gaps
    }

    private fun selectActivity(
        requested: ActivityType?,
        allowed: List<ActivityType>,
        dueCount: Int,
        hasTrickyPhoneme: Boolean,
        hasWeakGrammar: Boolean,
        snapshot: LearnerContextSnapshot,
    ): ActivityType {
        if (requested != null && requested in allowed) return requested

        // Prioritize genuine pedagogical need first
        if (dueCount >= 3 && ActivityType.VOCAB_SPACED_REVIEW in allowed) {
            return ActivityType.VOCAB_SPACED_REVIEW
        }
        if (hasTrickyPhoneme) {
            if (ActivityType.SPEAKING_ECHO_GAME in allowed) return ActivityType.SPEAKING_ECHO_GAME
            if (ActivityType.PHONICS_BLENDING in allowed) return ActivityType.PHONICS_BLENDING
        }
        if (hasWeakGrammar) {
            if (ActivityType.GRAMMAR_RESCUE in allowed) return ActivityType.GRAMMAR_RESCUE
            if (ActivityType.SENTENCE_CONSTRUCTION in allowed) return ActivityType.SENTENCE_CONSTRUCTION
        }

        // Blend with child's favorite activity for joy & engagement
        val preferred = snapshot.activityPreferences
            .filter { it.activityType in allowed }
            .maxByOrNull { it.enjoymentScore }
            ?.activityType

        return preferred ?: allowed.first()
    }

    private fun selectBestUnit(
        units: List<CurriculumUnit>,
        snapshot: LearnerContextSnapshot,
        targetBand: CefrBand,
    ): CurriculumUnit {
        val interestsLower = snapshot.profile.preferredInterests.map { it.lowercase() }.toSet()
        val masteredIds = snapshot.vocabMasteries.filter { it.familiarity >= 0.75f }.map { it.itemId }.toSet()

        return units.maxBy { unit ->
            var score = 0.0
            // Match UI stage gently, while rewarding true CEFR fit
            if (unit.targetStage == snapshot.profile.ageStage) score += 3.0
            val bandDistance = abs(unit.minCefr.order - targetBand.order)
            score += (4 - bandDistance).coerceAtLeast(0) * 1.5
            // Match learner interests
            if (unit.interestTag.lowercase() in interestsLower) score += 2.2
            // Prefer units with fresh unmastered vocabulary
            val unmasteredRatio = unit.vocab.count { it.id !in masteredIds }.toDouble() / unit.vocab.size.coerceAtLeast(1)
            score += unmasteredRatio * 2.5
            score
        }
    }

    private fun buildSessionSteps(
        activity: ActivityType,
        unit: CurriculumUnit,
        reviewCards: List<VocabCard>,
        calibration: DifficultyCalibration,
        petName: String,
        trickyPhoneme: String?,
    ): List<LearningStepItem> {
        val steps = mutableListOf<LearningStepItem>()

        // Interleave up to 2 due review items first as warm confidence builders
        reviewCards.forEachIndexed { idx, card ->
            steps += buildVocabStep(
                stepId = "rev_${idx}_${card.id}",
                card = card,
                distractorPool = unit.vocab,
                isReview = true,
                calibration = calibration,
                petName = petName,
                forceSpeaking = false,
            )
        }

        when (activity) {
            ActivityType.GRAMMAR_RESCUE, ActivityType.SENTENCE_CONSTRUCTION -> {
                unit.grammarPatterns.take(3).forEachIndexed { idx, pattern ->
                    steps += LearningStepItem(
                        id = "gram_${idx}_${pattern.id}",
                        conceptId = pattern.id,
                        isReviewItem = false,
                        promptEn = pattern.promptEn,
                        promptVi = pattern.promptVi,
                        audioTextEn = pattern.correctSentence,
                        visualEmoji = unit.icon,
                        expectedAnswer = pattern.correctSentence,
                        wordTiles = pattern.scrambledWords,
                        grammarPatternId = pattern.id,
                        hintLadder = hintGenerator.forGrammar(pattern, petName),
                    )
                }
            }
            ActivityType.GRADED_READING -> {
                val r = unit.reading
                steps += LearningStepItem(
                    id = "read_${r.id}",
                    conceptId = r.id,
                    isReviewItem = false,
                    promptEn = "${r.titleEn}\n\n${r.paragraphsEn.joinToString("\n")}\n\nQuestion: ${r.questionEn}",
                    promptVi = if (calibration.showVietnameseScaffold) {
                        "${r.titleVi}\n${r.paragraphsVi.joinToString(" ")}\nCâu hỏi: ${r.questionVi}"
                    } else {
                        r.questionVi
                    },
                    audioTextEn = r.paragraphsEn.joinToString(" "),
                    visualEmoji = "📖",
                    expectedAnswer = r.options[r.correctIndex],
                    choices = r.options,
                    hintLadder = HintLadder(
                        hint1VisualOrAudioVi = "$petName gợi ý: Bấm nút nghe lại đoạn truyện thật kỹ nhé!",
                        hint2PartialScaffoldVi = "Đáp án nằm ngay trong ý chính của đoạn văn về \"${r.titleVi}\".",
                        hint3GuidedModelEn = r.options[r.correctIndex],
                        hint3GuidedModelVi = "Đáp án đúng là: \"${r.options[r.correctIndex]}\". Bạn đọc lại câu này cùng $petName nhé!",
                    ),
                )
            }
            ActivityType.WRITING_AND_REASONING, ActivityType.MINI_PRESENTATION -> {
                val writing = unit.writingChallenge
                if (writing != null) {
                    steps += LearningStepItem(
                        id = "write_${writing.id}",
                        conceptId = writing.id,
                        isReviewItem = false,
                        promptEn = writing.promptEn,
                        promptVi = "${writing.titleVi}: ${writing.scaffoldVi}",
                        audioTextEn = writing.modelResponseEn,
                        visualEmoji = if (activity == ActivityType.MINI_PRESENTATION) "🎙️" else "✍️",
                        expectedAnswer = writing.modelResponseEn,
                        hintLadder = HintLadder(
                            hint1VisualOrAudioVi = writing.scaffoldVi,
                            hint2PartialScaffoldVi = "Bắt đầu với ý chính rõ ràng rồi thêm 1 ví dụ cụ thể nhé!",
                            hint3GuidedModelEn = writing.modelResponseEn,
                            hint3GuidedModelVi = "Mẫu tham khảo từ $petName: \"${writing.modelResponseEn}\"",
                        ),
                    )
                }
            }
            else -> {
                val prioritizedVocab = if (trickyPhoneme != null) {
                    unit.vocab.sortedByDescending { it.phonemeTag == trickyPhoneme }
                } else {
                    unit.vocab
                }
                val newCount = (4 - steps.size).coerceAtLeast(2)
                prioritizedVocab
                    .filterNot { c -> reviewCards.any { it.id == c.id } }
                    .take(newCount)
                    .forEachIndexed { idx, card ->
                        steps += buildVocabStep(
                            stepId = "new_${idx}_${card.id}",
                            card = card,
                            distractorPool = unit.vocab,
                            isReview = false,
                            calibration = calibration,
                            petName = petName,
                            forceSpeaking = activity == ActivityType.SPEAKING_ECHO_GAME ||
                                activity == ActivityType.SONG_CHANT_ECHO ||
                                activity == ActivityType.GUIDED_CONVERSATION,
                        )
                    }
            }
        }

        return steps
    }

    private fun buildVocabStep(
        stepId: String,
        card: VocabCard,
        distractorPool: List<VocabCard>,
        isReview: Boolean,
        calibration: DifficultyCalibration,
        petName: String,
        forceSpeaking: Boolean,
    ): LearningStepItem {
        val distractors = distractorPool
            .filter { it.id != card.id }
            .take((calibration.optionCount - 1).coerceAtLeast(1))
        val choices = (listOf(card) + distractors)
            .sortedBy { it.word }
            .map { if (calibration.showVisualCues) "${it.emoji} ${it.word}" else it.word }

        val songLine = card.songLineEn
        val promptEn = when {
            forceSpeaking && songLine != null -> "Sing & say with $petName: \"$songLine\""
            forceSpeaking -> "Tap the mic and say: \"${card.word}\""
            else -> "Which word matches \"${card.meaningVi}\"?"
        }

        val promptVi = when {
            isReview -> "Ôn lại từ quen: \"${card.meaningVi}\" ${card.emoji}"
            forceSpeaking -> "Chạm nút Micro và đọc to cùng $petName: \"${card.word}\" (${card.meaningVi})"
            else -> "Nghe âm thanh và chọn từ tiếng Anh nghĩa là \"${card.meaningVi}\""
        }

        return LearningStepItem(
            id = stepId,
            conceptId = card.id,
            isReviewItem = isReview,
            promptEn = promptEn,
            promptVi = promptVi,
            audioTextEn = if (forceSpeaking && songLine != null) songLine else card.word,
            visualEmoji = card.emoji,
            expectedAnswer = if (calibration.showVisualCues && !forceSpeaking) "${card.emoji} ${card.word}" else card.word,
            choices = if (forceSpeaking) emptyList() else choices,
            phonemeFocus = card.phonemeTag,
            hintLadder = hintGenerator.forVocab(card, petName),
        )
    }

    private fun updateMistakes(
        existing: List<MistakeRecord>,
        outcome: StepAttemptOutcome,
        conceptLabel: String,
    ): List<MistakeRecord> {
        val match = existing.firstOrNull { it.conceptId == outcome.conceptId }
        return if (outcome.isCorrect && outcome.hintsUsed == 0) {
            if (match == null) existing
            else existing.map {
                if (it.conceptId == outcome.conceptId) it.copy(resolved = true) else it
            }
        } else if (!outcome.isCorrect) {
            val updated = if (match == null) {
                MistakeRecord(
                    conceptId = outcome.conceptId,
                    conceptLabel = conceptLabel,
                    mistakeType = outcome.mistakeType ?: "concept_gap",
                    occurrenceCount = 1,
                    lastOccurredEpochMs = outcome.timestampEpochMs,
                    resolved = false,
                )
            } else {
                match.copy(
                    occurrenceCount = match.occurrenceCount + 1,
                    lastOccurredEpochMs = outcome.timestampEpochMs,
                    resolved = false,
                )
            }
            existing.filterNot { it.conceptId == outcome.conceptId } + updated
        } else {
            existing
        }
    }

    private fun updateSkills(skills: SkillProficiency, outcome: StepAttemptOutcome): SkillProficiency {
        val delta = when {
            outcome.isCorrect && outcome.hintsUsed == 0 -> 0.045f
            outcome.isCorrect -> 0.025f
            else -> 0.005f // Effort still gently reinforces exposure; never punishes progress
        }
        return when (outcome.activityType) {
            ActivityType.VISUAL_RECOGNITION, ActivityType.VOCAB_SPACED_REVIEW ->
                skills.copy(
                    vocabulary = (skills.vocabulary + delta).coerceIn(0.05f, 1f),
                    listening = (skills.listening + delta * 0.6f).coerceIn(0.05f, 1f),
                )
            ActivityType.SONG_CHANT_ECHO, ActivityType.PHONICS_BLENDING, ActivityType.SPEAKING_ECHO_GAME ->
                skills.copy(
                    speaking = (skills.speaking + delta).coerceIn(0.05f, 1f),
                    listening = (skills.listening + delta * 0.7f).coerceIn(0.05f, 1f),
                )
            ActivityType.GRAMMAR_RESCUE, ActivityType.SENTENCE_CONSTRUCTION ->
                skills.copy(grammar = (skills.grammar + delta).coerceIn(0.05f, 1f))
            ActivityType.GRADED_READING ->
                skills.copy(
                    reading = (skills.reading + delta).coerceIn(0.05f, 1f),
                    vocabulary = (skills.vocabulary + delta * 0.4f).coerceIn(0.05f, 1f),
                )
            ActivityType.GUIDED_CONVERSATION, ActivityType.MINI_PRESENTATION ->
                skills.copy(
                    speaking = (skills.speaking + delta).coerceIn(0.05f, 1f),
                    listening = (skills.listening + delta * 0.5f).coerceIn(0.05f, 1f),
                    grammar = (skills.grammar + delta * 0.4f).coerceIn(0.05f, 1f),
                )
            ActivityType.WRITING_AND_REASONING ->
                skills.copy(
                    writing = (skills.writing + delta).coerceIn(0.05f, 1f),
                    grammar = (skills.grammar + delta * 0.5f).coerceIn(0.05f, 1f),
                )
        }
    }

    private fun updateActivityPreferences(
        existing: List<ActivityPreference>,
        outcome: StepAttemptOutcome,
    ): List<ActivityPreference> {
        val current = existing.firstOrNull { it.activityType == outcome.activityType }
            ?: ActivityPreference(activityType = outcome.activityType)
        val joyDelta = if (outcome.isCorrect) 0.05f else 0.01f
        val updated = current.copy(
            completionCount = current.completionCount + 1,
            enjoymentScore = (current.enjoymentScore + joyDelta).coerceIn(0.1f, 1f),
        )
        return existing.filterNot { it.activityType == outcome.activityType } + updated
    }

    private fun buildRationale(
        activity: ActivityType,
        unit: CurriculumUnit,
        dueCount: Int,
        trickyPhoneme: String?,
        weakGrammar: String?,
        calibration: DifficultyCalibration,
    ): String {
        val parts = mutableListOf<String>()
        parts += "Chọn hoạt động \"${activity.titleVi}\" ở mức ${calibration.targetCefrBand.label}"
        if (dueCount > 0) parts += "lồng ghép $dueCount từ đến hạn ôn tập"
        if (trickyPhoneme != null) parts += "kèm luyện nhẹ âm $trickyPhoneme"
        if (weakGrammar != null) parts += "củng cố mẫu \"$weakGrammar\""
        parts += "trong chuyến phiêu lưu \"${unit.titleVi}\"."
        return parts.joinToString(", ")
    }
}
