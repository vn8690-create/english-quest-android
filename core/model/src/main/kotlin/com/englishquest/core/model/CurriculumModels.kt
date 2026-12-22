package com.englishquest.core.model

import kotlinx.serialization.Serializable

@Serializable
data class VocabCard(
    val id: String,
    val word: String,
    val ipa: String,
    val meaningVi: String,
    val emoji: String,
    val phonemeTag: String,
    val exampleEn: String,
    val exampleVi: String,
    val songLineEn: String? = null,
)

@Serializable
data class GrammarPattern(
    val id: String,
    val titleVi: String,
    val ruleVi: String,
    val promptEn: String,
    val promptVi: String,
    val correctSentence: String,
    val scrambledWords: List<String>,
)

@Serializable
data class ReadingStory(
    val id: String,
    val titleEn: String,
    val titleVi: String,
    val paragraphsEn: List<String>,
    val paragraphsVi: List<String>,
    val questionEn: String,
    val questionVi: String,
    val options: List<String>,
    val correctIndex: Int,
)

@Serializable
data class SpeakingScenario(
    val id: String,
    val titleVi: String,
    val petOpeningEn: String,
    val petOpeningVi: String,
    val targetPhrases: List<String>,
    val adventureContextEn: String,
)

@Serializable
data class WritingChallenge(
    val id: String,
    val titleVi: String,
    val promptEn: String,
    val scaffoldVi: String,
    val modelResponseEn: String,
)

@Serializable
data class CurriculumUnit(
    val id: String,
    val targetStage: AgeStage,
    val minCefr: CefrBand,
    val interestTag: String,
    val titleEn: String,
    val titleVi: String,
    val adventureHookVi: String,
    val icon: String,
    val vocab: List<VocabCard>,
    val grammarPatterns: List<GrammarPattern>,
    val reading: ReadingStory,
    val speakingScenario: SpeakingScenario,
    val writingChallenge: WritingChallenge? = null,
)
