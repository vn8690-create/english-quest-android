package com.englishquest.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ActivityType(val titleVi: String) {
    VISUAL_RECOGNITION("Nhận diện hình & âm thanh"),
    SONG_CHANT_ECHO("Hát & đọc theo nhịp"),
    PHONICS_BLENDING("Ghép âm Phonics"),
    VOCAB_SPACED_REVIEW("Ôn từ thông minh"),
    SPEAKING_ECHO_GAME("Trò chơi luyện nói cùng Pet"),
    SENTENCE_CONSTRUCTION("Ghép câu phiêu lưu"),
    GRAMMAR_RESCUE("Giải mã ngữ pháp"),
    GRADED_READING("Đọc hiểu song ngữ"),
    GUIDED_CONVERSATION("Hội thoại nhập vai cùng Pet"),
    WRITING_AND_REASONING("Viết đoạn & lập luận"),
    MINI_PRESENTATION("Thuyết trình ngắn cùng Pet"),
}

@Serializable
data class DifficultyCalibration(
    val targetCefrBand: CefrBand,
    val targetSuccessProbability: Float = 0.80f,
    val optionCount: Int = 3,              // 2..4 choices based on ZPD + age
    val ttsSpeechRate: Float = 0.88f,
    val showVietnameseScaffold: Boolean = true,
    val showVisualCues: Boolean = true,
    val maxHintsBeforeModel: Int = 3,
)

/**
 * 3-tier non-punitive scaffolding ladder: hints are always provided before revealing an answer.
 */
@Serializable
data class HintLadder(
    val hint1VisualOrAudioVi: String,
    val hint2PartialScaffoldVi: String,
    val hint3GuidedModelEn: String,
    val hint3GuidedModelVi: String,
)

@Serializable
data class LearningStepItem(
    val id: String,
    val conceptId: String,
    val isReviewItem: Boolean,
    val promptEn: String,
    val promptVi: String,
    val audioTextEn: String,
    val visualEmoji: String,
    val expectedAnswer: String,
    val choices: List<String> = emptyList(),
    val wordTiles: List<String> = emptyList(),
    val phonemeFocus: String? = null,
    val grammarPatternId: String? = null,
    val hintLadder: HintLadder,
)

/**
 * Output of the 7-step Pedagogical Decision Engine for the next learning session/activity.
 */
@Serializable
data class PedagogicalDecision(
    val sessionId: String,
    val selectedActivity: ActivityType,
    val unitId: String,
    val unitTitleVi: String,
    val adventureHookVi: String,
    val rationaleVi: String,
    val calibration: DifficultyCalibration,
    val diagnosedStrengthsVi: List<String>,
    val detectedGapsVi: List<String>,
    val steps: List<LearningStepItem>,
    val interleavedReviewIds: List<String>,
)

@Serializable
data class StepAttemptOutcome(
    val itemId: String,
    val conceptId: String,
    val activityType: ActivityType,
    val isCorrect: Boolean,
    val hintsUsed: Int,
    val responseLatencyMs: Long,
    val pronunciationScore: Int? = null, // 0..100 when speaking step
    val phonemeFocus: String? = null,
    val grammarPatternId: String? = null,
    val mistakeType: String? = null,
    val timestampEpochMs: Long,
)
