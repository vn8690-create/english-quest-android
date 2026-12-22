package com.englishquest.core.intelligence

import com.englishquest.core.model.GrammarPattern
import com.englishquest.core.model.HintLadder
import com.englishquest.core.model.VocabCard

/**
 * Generates supportive 3-tier hints so the tutor ALWAYS scaffolds before showing an answer.
 */
class HintLadderGenerator {

    fun forVocab(card: VocabCard, petName: String): HintLadder {
        val firstLetter = card.word.firstOrNull()?.uppercaseChar() ?: 'A'
        return HintLadder(
            hint1VisualOrAudioVi = "$petName gợi ý nhỏ: Nhìn biểu tượng ${card.emoji} và bấm nghe lại âm \"${card.phonemeTag}\" nhé!",
            hint2PartialScaffoldVi = "Từ này bắt đầu bằng chữ \"$firstLetter...\" và có nghĩa là \"${card.meaningVi}\".",
            hint3GuidedModelEn = "${card.word}! ${card.exampleEn}",
            hint3GuidedModelVi = "Cùng đọc theo $petName nhé: \"${card.word}\" nghĩa là \"${card.meaningVi}\" (${card.exampleVi}).",
        )
    }

    fun forGrammar(pattern: GrammarPattern, petName: String): HintLadder {
        val words = pattern.correctSentence.split(" ")
        val opening = words.take(2).joinToString(" ")
        return HintLadder(
            hint1VisualOrAudioVi = "$petName nhắc nhẹ quy tắc: ${pattern.ruleVi}",
            hint2PartialScaffoldVi = "Câu đúng bắt đầu bằng: \"$opening ...\" (${words.size} từ).",
            hint3GuidedModelEn = pattern.correctSentence,
            hint3GuidedModelVi = "$petName làm mẫu cùng bạn nhé: \"${pattern.correctSentence}\". Thử đọc to lại câu này nào!",
        )
    }
}
