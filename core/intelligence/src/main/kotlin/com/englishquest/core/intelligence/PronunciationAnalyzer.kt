package com.englishquest.core.intelligence

import com.englishquest.core.model.PhonemeDifficulty
import kotlin.math.max
import kotlin.math.min

/**
 * Evaluates child pronunciation attempts and tracks phoneme-level trouble spots
 * tailored to Vietnamese learners (e.g., final /t/, /s/, /θ/, /r/-/l/, /ʃ/).
 */
class PronunciationAnalyzer {

    fun scoreSpokenAttempt(expectedEnglish: String, recognizedTranscript: String): Int {
        val target = normalize(expectedEnglish)
        val spoken = normalize(recognizedTranscript)
        if (target.isEmpty() || spoken.isEmpty()) return 0
        if (target == spoken || spoken.contains(target)) return 100

        val distance = levenshtein(target, spoken)
        val maxLen = max(target.length, spoken.length)
        return (((maxLen - distance).toFloat() / maxLen) * 100f).toInt().coerceIn(0, 100)
    }

    fun updatePhonemeDifficulty(
        existing: List<PhonemeDifficulty>,
        phonemeTag: String,
        sampleWord: String,
        score: Int,
        nowEpochMs: Long,
    ): List<PhonemeDifficulty> {
        val current = existing.firstOrNull { it.phonemeTag == phonemeTag }
        val newSampleDifficulty = (1f - (score.coerceIn(0, 100) / 100f))
        val updated = if (current == null) {
            PhonemeDifficulty(
                phonemeTag = phonemeTag,
                sampleWord = sampleWord,
                difficultyScore = newSampleDifficulty,
                attempts = 1,
                lastScore = score,
                lastPracticedEpochMs = nowEpochMs,
            )
        } else {
            val blended = (current.difficultyScore * 0.65f + newSampleDifficulty * 0.35f).coerceIn(0f, 1f)
            current.copy(
                sampleWord = sampleWord,
                difficultyScore = blended,
                attempts = current.attempts + 1,
                lastScore = score,
                lastPracticedEpochMs = nowEpochMs,
            )
        }

        return (existing.filterNot { it.phonemeTag == phonemeTag } + updated)
            .sortedByDescending { it.difficultyScore }
    }

    fun gentleFeedbackVi(phonemeTag: String, score: Int): String = when {
        score >= 85 -> "Phát âm rất rõ và tự nhiên! Pet tự hào về bạn lắm!"
        score >= 65 -> "Gần chuẩn rồi! Chú ý bật rõ âm $phonemeTag một chút nữa nhé!"
        else -> "Không sao đâu! Hãy bấm nghe Pet đọc chậm và bật nhẹ âm $phonemeTag theo cùng nhé!"
    }

    private fun normalize(text: String): String =
        text.lowercase().replace(Regex("[^a-z0-9\\s]"), "").replace(Regex("\\s+"), " ").trim()

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost,
                )
            }
        }
        return dp[a.length][b.length]
    }
}
