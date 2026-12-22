package com.englishquest.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.englishquest.app.AppContainer
import com.englishquest.core.database.ParentSettings
import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.CefrBand
import com.englishquest.core.model.LearnerContextSnapshot
import com.englishquest.core.model.LearnerProfile
import com.englishquest.core.model.PedagogicalDecision
import com.englishquest.core.model.PetEmotionState
import com.englishquest.core.model.PetSpecies
import com.englishquest.core.model.PetState
import com.englishquest.core.model.SanitizedTurn
import com.englishquest.core.model.StepAttemptOutcome
import com.englishquest.core.model.TutorTurnRequest
import com.englishquest.core.pet.BilingualPetLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutorChatEntry(
    val id: String,
    val fromChild: Boolean,
    val textEn: String,
    val textVi: String? = null,
    val hintOrFeedbackVi: String? = null,
    val suggestedReplies: List<String> = emptyList(),
    val servedByCloudAi: Boolean = false,
)

data class EnglishQuestUiState(
    val isLoading: Boolean = true,
    val parentSettings: ParentSettings = ParentSettings(),
    val learner: LearnerContextSnapshot = LearnerContextSnapshot(profile = LearnerProfile()),
    val pet: PetState = PetState(),
    val activePetLine: BilingualPetLine = BilingualPetLine(
        textEn = "Hi! I am Mochi! Ready to explore English?",
        textVi = "Chào bạn nhỏ! Tớ là Mochi! Cùng khám phá tiếng Anh nhé!",
        emotion = PetEmotionState.IDLE_COZY,
    ),
    val currentDecision: PedagogicalDecision? = null,
    val currentStepIndex: Int = 0,
    val currentHintTier: Int = 0, // 0..3 (3-tier Hint Ladder before revealing answer)
    val lastStepFeedbackVi: String? = null,
    val lastStepCorrect: Boolean? = null,
    val sessionCompleted: Boolean = false,
    val isMicListening: Boolean = false,
    val micErrorVi: String? = null,
    val chatEntries: List<TutorChatEntry> = emptyList(),
    val isSendingTutorTurn: Boolean = false,
)

class EnglishQuestViewModel(
    private val container: AppContainer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnglishQuestUiState())
    val uiState: StateFlow<EnglishQuestUiState> = _uiState.asStateFlow()

    private var stepStartedAtMs: Long = System.currentTimeMillis()
    private var welcomedOnce = false

    init {
        viewModelScope.launch {
            combine(
                container.parentSettingsStore.settings,
                container.learningRepository.observeLearnerSnapshot(),
                container.learningRepository.observePetState(),
                container.speechController.isListening,
            ) { settings, learner, pet, listening ->
                Quad(settings, learner, pet, listening)
            }.collect { (settings, learner, pet, listening) ->
                val now = System.currentTimeMillis()
                val decision = _uiState.value.currentDecision ?: container.decisionEngine.decideNextSession(
                    snapshot = learner,
                    availableUnits = container.curriculumRepository.allUnits(),
                    petName = pet.customName,
                    nowEpochMs = now,
                )

                var line = _uiState.value.activePetLine
                if (!welcomedOnce && settings.onboarded) {
                    welcomedOnce = true
                    val (_, welcomeLine) = container.petEngine.welcomeAfterReturn(pet, learner, now)
                    line = welcomeLine
                }

                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        parentSettings = settings,
                        learner = learner,
                        pet = pet,
                        activePetLine = line,
                        currentDecision = decision,
                        isMicListening = listening,
                        chatEntries = state.chatEntries.ifEmpty {
                            listOf(
                                TutorChatEntry(
                                    id = "intro_${pet.customName}",
                                    fromChild = false,
                                    textEn = "Hi ${learner.profile.nickname}! I’m ${pet.customName}. Tap the microphone or pick a reply to practice speaking together!",
                                    textVi = "Chào ${learner.profile.nickname}! Tớ là ${pet.customName}. Chạm nút Micro hoặc chọn gợi ý để luyện nói tiếng Anh cùng nhau nhé!",
                                    suggestedReplies = listOf("Hello ${pet.customName}!", "Let’s play!", "I feel happy today!"),
                                ),
                            )
                        },
                    )
                }
            }
        }
    }

    fun completeOnboarding(nickname: String, age: Int, species: PetSpecies, petName: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cleanNickname = nickname.trim().ifBlank { "Bạn Nhỏ" }
            val cleanPetName = petName.trim().ifBlank { species.defaultName }
            val profile = LearnerProfile(
                nickname = cleanNickname,
                age = age.coerceIn(3, 15),
                createdAtEpochMs = now,
                lastActiveEpochMs = now,
            )
            val snapshot = LearnerContextSnapshot(
                profile = profile,
                cefrBand = CefrBand.defaultFor(profile.ageStage),
            )
            val pet = PetState(
                species = species,
                customName = cleanPetName,
                lastInteractionEpochMs = now,
            )
            container.learningRepository.saveLearnerSnapshot(snapshot, now)
            container.learningRepository.savePetState(pet, now)
            container.parentSettingsStore.markOnboarded()

            val decision = container.decisionEngine.decideNextSession(
                snapshot = snapshot,
                availableUnits = container.curriculumRepository.allUnits(),
                petName = cleanPetName,
                nowEpochMs = now,
            )
            stepStartedAtMs = now
            _uiState.update {
                it.copy(
                    currentDecision = decision,
                    currentStepIndex = 0,
                    currentHintTier = 0,
                    sessionCompleted = false,
                    lastStepFeedbackVi = null,
                    lastStepCorrect = null,
                )
            }
        }
    }

    fun startRecommendedSession(requestedActivity: ActivityType? = null) {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val decision = container.decisionEngine.decideNextSession(
            snapshot = state.learner,
            availableUnits = container.curriculumRepository.allUnits(),
            petName = state.pet.customName,
            nowEpochMs = now,
            requestedActivity = requestedActivity,
        )
        stepStartedAtMs = now
        _uiState.update {
            it.copy(
                currentDecision = decision,
                currentStepIndex = 0,
                currentHintTier = 0,
                lastStepFeedbackVi = null,
                lastStepCorrect = null,
                sessionCompleted = false,
                micErrorVi = null,
            )
        }
    }

    fun requestNextHint() {
        _uiState.update { state ->
            val nextTier = (state.currentHintTier + 1).coerceAtMost(3)
            val step = state.currentDecision?.steps?.getOrNull(state.currentStepIndex)
            if (nextTier == 3 && step != null) {
                speakEnglish(step.hintLadder.hint3GuidedModelEn)
            }
            state.copy(
                currentHintTier = nextTier,
                pet = state.pet.copy(emotion = PetEmotionState.THINKING_CURIOUS),
            )
        }
    }

    fun submitAnswer(answer: String, pronunciationScore: Int? = null) {
        val state = _uiState.value
        val decision = state.currentDecision ?: return
        val step = decision.steps.getOrNull(state.currentStepIndex) ?: return

        val isCorrect = if (pronunciationScore != null) {
            pronunciationScore >= 68
        } else if (decision.selectedActivity == ActivityType.WRITING_AND_REASONING ||
            decision.selectedActivity == ActivityType.MINI_PRESENTATION
        ) {
            answer.trim().split(Regex("\\s+")).size >= 4
        } else {
            normalize(answer) == normalize(step.expectedAnswer)
        }

        // Pedagogical rule: offer a gentle hint before advancing if the child missed and hasn't seen hints yet
        if (!isCorrect && state.currentHintTier < 2) {
            val nextHintTier = state.currentHintTier + 1
            val hintText = if (nextHintTier == 1) {
                step.hintLadder.hint1VisualOrAudioVi
            } else {
                step.hintLadder.hint2PartialScaffoldVi
            }
            recordStepOutcome(decision, step, isCorrect = false, pronunciationScore = pronunciationScore)
            _uiState.update {
                it.copy(
                    currentHintTier = nextHintTier,
                    lastStepCorrect = false,
                    lastStepFeedbackVi = "Chưa chính xác ngay, nhưng đừng lo! $hintText",
                )
            }
            return
        }

        recordStepOutcome(decision, step, isCorrect = isCorrect, pronunciationScore = pronunciationScore)
        val feedback = when {
            pronunciationScore != null ->
                container.pronunciationAnalyzer.gentleFeedbackVi(step.phonemeFocus ?: "âm cuối", pronunciationScore)
            isCorrect ->
                "Chính xác! ${state.pet.customName} vừa nhận thêm XP học tập và nhớ kỹ chiến công của bạn!"
            else ->
                step.hintLadder.hint3GuidedModelVi
        }
        _uiState.update {
            it.copy(
                lastStepCorrect = isCorrect,
                lastStepFeedbackVi = feedback,
            )
        }
    }

    fun advanceToNextStep() {
        val state = _uiState.value
        val decision = state.currentDecision ?: return
        val nextIndex = state.currentStepIndex + 1
        stepStartedAtMs = System.currentTimeMillis()
        if (nextIndex >= decision.steps.size) {
            _uiState.update {
                it.copy(
                    sessionCompleted = true,
                    lastStepFeedbackVi = null,
                    lastStepCorrect = null,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    currentStepIndex = nextIndex,
                    currentHintTier = 0,
                    lastStepFeedbackVi = null,
                    lastStepCorrect = null,
                    micErrorVi = null,
                )
            }
        }
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        val baseRate = _uiState.value.currentDecision?.calibration?.ttsSpeechRate
            ?: _uiState.value.learner.profile.ageStage.defaultTtsRate
        val rate = if (slow) (baseRate - 0.16f).coerceAtLeast(0.62f) else baseRate
        container.speechController.speakEnglish(text, rate)
    }

    /**
     * Explicit-tap-only microphone listening for pronunciation step or Pet Tutor conversation.
     */
    fun triggerExplicitMicForStep() {
        val state = _uiState.value
        if (!state.parentSettings.explicitMicEnabled) {
            _uiState.update { it.copy(micErrorVi = "Micro đang được tắt trong Khu vực Phụ huynh.") }
            return
        }
        val step = state.currentDecision?.steps?.getOrNull(state.currentStepIndex) ?: return
        _uiState.update {
            it.copy(
                micErrorVi = null,
                pet = it.pet.copy(emotion = PetEmotionState.LISTENING_ATTENTIVE),
            )
        }
        container.speechController.startExplicitListening(
            onResult = { transcript ->
                val score = container.pronunciationAnalyzer.scoreSpokenAttempt(step.audioTextEn, transcript)
                submitAnswer(answer = transcript, pronunciationScore = score)
            },
            onErrorVi = { err -> _uiState.update { it.copy(micErrorVi = err) } },
        )
    }

    fun triggerExplicitMicForTutorChat() {
        val state = _uiState.value
        if (!state.parentSettings.explicitMicEnabled) {
            _uiState.update { it.copy(micErrorVi = "Micro đang được tắt trong Khu vực Phụ huynh.") }
            return
        }
        _uiState.update {
            it.copy(
                micErrorVi = null,
                pet = it.pet.copy(emotion = PetEmotionState.LISTENING_ATTENTIVE),
            )
        }
        container.speechController.startExplicitListening(
            onResult = { transcript -> sendTutorMessage(transcript) },
            onErrorVi = { err -> _uiState.update { it.copy(micErrorVi = err) } },
        )
    }

    fun sendTutorMessage(utterance: String) {
        val clean = utterance.trim()
        if (clean.isEmpty() || _uiState.value.isSendingTutorTurn) return

        val state = _uiState.value
        val childEntry = TutorChatEntry(
            id = "c_${System.currentTimeMillis()}",
            fromChild = true,
            textEn = clean,
        )
        _uiState.update {
            it.copy(
                chatEntries = it.chatEntries + childEntry,
                isSendingTutorTurn = true,
                micErrorVi = null,
            )
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val decision = state.currentDecision
            val request = TutorTurnRequest(
                anonymousSessionId = "anon_${state.learner.profile.id.hashCode()}",
                childNickname = state.learner.profile.nickname,
                age = state.learner.profile.age,
                ageStage = state.learner.profile.ageStage,
                cefrBand = state.learner.cefrBand,
                petSpecies = state.pet.species,
                petName = state.pet.customName,
                petMemoryHighlights = state.pet.memories.take(4).map { it.summaryVi },
                currentActivity = decision?.selectedActivity ?: ActivityType.GUIDED_CONVERSATION,
                targetWords = decision?.steps?.map { it.audioTextEn }?.take(3) ?: listOf("hello"),
                strugglePhonemes = state.learner.phonemeDifficulties.take(2).map { it.phonemeTag },
                learnerInterests = state.learner.profile.preferredInterests,
                learnerUtterance = clean,
                recentTurns = state.chatEntries.takeLast(4).map {
                    SanitizedTurn(speaker = if (it.fromChild) "child" else "pet", textEn = it.textEn)
                },
            )

            val response = container.gatewayClient.requestTutorTurn(
                gatewayBaseUrl = state.parentSettings.gatewayBaseUrl,
                cloudAiEnabled = state.parentSettings.cloudAiTutorEnabled,
                pet = state.pet,
                request = request,
            )

            val petEntry = TutorChatEntry(
                id = "p_${System.currentTimeMillis()}",
                fromChild = false,
                textEn = response.petReplyEn,
                textVi = response.petReplyVi,
                hintOrFeedbackVi = response.gentleHintOrFeedbackVi,
                suggestedReplies = response.suggestedChildReplies,
                servedByCloudAi = response.servedByCloudAi,
            )

            // Reward conversation effort & store any memory-worthy fact
            val convOutcome = StepAttemptOutcome(
                itemId = "chat_$now",
                conceptId = "conversation_turn",
                activityType = ActivityType.GUIDED_CONVERSATION,
                isCorrect = true,
                hintsUsed = 0,
                responseLatencyMs = 3000L,
                timestampEpochMs = now,
            )
            val updatedLearner = container.decisionEngine.evaluateAndUpdate(
                snapshot = state.learner,
                outcome = convOutcome,
                conceptLabel = "Conversation",
            )
            var (updatedPet, _) = container.petEngine.reactToLearningOutcome(
                pet = state.pet,
                outcome = convOutcome,
                conceptLabel = "English Chat",
                childNickname = state.learner.profile.nickname,
            )
            val memoryFact = response.memoryWorthyFactVi
            if (!memoryFact.isNullOrBlank()) {
                updatedPet = container.petEngine.recordFavoriteTopicMemory(updatedPet, memoryFact, now)
            }
            updatedPet = updatedPet.copy(emotion = response.petEmotion)

            container.learningRepository.saveLearnerSnapshot(updatedLearner, now)
            container.learningRepository.savePetState(updatedPet, now)

            speakEnglish(response.petReplyEn)
            _uiState.update {
                it.copy(
                    chatEntries = it.chatEntries + petEntry,
                    isSendingTutorTurn = false,
                )
            }
        }
    }

    // ==================== PARENT-CONTROLLED UPDATES ====================
    fun parentUpdateAge(newAge: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val current = _uiState.value.learner
            val updatedProfile = current.profile.copy(age = newAge.coerceIn(3, 15))
            val updated = current.copy(profile = updatedProfile)
            container.learningRepository.saveLearnerSnapshot(updated, now)
            startRecommendedSession()
        }
    }

    fun parentSwitchPet(species: PetSpecies) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updatedPet = _uiState.value.pet.copy(
                species = species,
                customName = species.defaultName,
            )
            container.learningRepository.savePetState(updatedPet, now)
        }
    }

    fun parentSetCloudAi(enabled: Boolean) {
        viewModelScope.launch { container.parentSettingsStore.updateCloudAiEnabled(enabled) }
    }

    fun parentSetGatewayUrl(url: String) {
        viewModelScope.launch { container.parentSettingsStore.updateGatewayUrl(url) }
    }

    fun parentSetMicEnabled(enabled: Boolean) {
        viewModelScope.launch { container.parentSettingsStore.updateExplicitMicEnabled(enabled) }
    }

    private fun recordStepOutcome(
        decision: PedagogicalDecision,
        step: com.englishquest.core.model.LearningStepItem,
        isCorrect: Boolean,
        pronunciationScore: Int?,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val state = _uiState.value
            val outcome = StepAttemptOutcome(
                itemId = step.id,
                conceptId = step.conceptId,
                activityType = decision.selectedActivity,
                isCorrect = isCorrect,
                hintsUsed = state.currentHintTier,
                responseLatencyMs = (now - stepStartedAtMs).coerceAtLeast(800L),
                pronunciationScore = pronunciationScore,
                phonemeFocus = step.phonemeFocus,
                grammarPatternId = step.grammarPatternId,
                mistakeType = if (!isCorrect) "needs_scaffolding" else null,
                timestampEpochMs = now,
            )
            val updatedLearner = container.decisionEngine.evaluateAndUpdate(
                snapshot = state.learner,
                outcome = outcome,
                conceptLabel = step.audioTextEn,
            )
            val (updatedPet, petLine) = container.petEngine.reactToLearningOutcome(
                pet = state.pet,
                outcome = outcome,
                conceptLabel = step.audioTextEn,
                childNickname = state.learner.profile.nickname,
            )
            container.learningRepository.saveLearnerSnapshot(updatedLearner, now)
            container.learningRepository.savePetState(updatedPet, now)
            _uiState.update { it.copy(activePetLine = petLine) }
        }
    }

    private fun normalize(text: String): String =
        text.lowercase().replace(Regex("[^a-z0-9\\s]"), "").replace(Regex("\\s+"), " ").trim()

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}

class EnglishQuestViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        EnglishQuestViewModel(container) as T
}
