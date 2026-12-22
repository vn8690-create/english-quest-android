package com.englishquest.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class PetSpecies(
    val defaultName: String,
    val titleVi: String,
    val baseTraitSummaryVi: String,
) {
    MOCHI("Mochi", "Mèo Mochi Thông Thái", "Dịu dàng, giàu trí tưởng tượng và thích kể chuyện song ngữ"),
    BOBA("Boba", "Cún Corgi Boba Năng Động", "Vui vẻ, thích trò chơi phát âm và luôn cổ vũ nhiệt tình"),
    PIKO("Piko", "Rồng Sao Piko Khám Phá", "Tò mò khoa học, yêu vũ trụ và biến tiếng Anh thành phép thuật"),
}

@Serializable
enum class PetEmotionState(val labelVi: String) {
    IDLE_COZY("Thư giãn vui vẻ"),
    LISTENING_ATTENTIVE("Đang lắng nghe chăm chú"),
    THINKING_CURIOUS("Đang suy nghĩ gợi ý"),
    CHEERING_PROUD("Tự hào cổ vũ"),
    ENCOURAGING_GENTLE("Động viên dịu dàng"),
    SINGING_RHYTHM("Đang hát theo nhịp"),
    ADVENTURE_READY("Sẵn sàng phiêu lưu"),
}

@Serializable
enum class PetGrowthStage(
    val stageNumber: Int,
    val minXp: Int,
    val titleVi: String,
    val titleEn: String,
    val unlockedAdventureVi: String,
) {
    BABY_COMPANION(1, 0, "Bé Pet Mới Nở", "Baby Companion", "Khu Vườn Chữ Cái"),
    CURIOUS_BUDDY(2, 120, "Bạn Đồng Hành Tò Mò", "Curious Buddy", "Tiệm Bánh Phép Thuật"),
    ADVENTURE_PARTNER(3, 320, "Bạn Phiêu Lưu Dũng Cảm", "Adventure Partner", "Đảo Khoa Học & Vũ Trụ"),
    STAR_MENTOR(4, 650, "Người Bạn Ngôi Sao", "Star Mentor", "Thành Phố Quốc Tế"),
    ENGLISH_LEGEND(5, 1100, "Huyền Thoại English Quest", "English Quest Legend", "Học Viện Khám Phá Toàn Cầu");

    companion object {
        fun forXp(xp: Int): PetGrowthStage =
            entries.lastOrNull { xp >= it.minXp } ?: BABY_COMPANION
    }
}

/**
 * Evolving personality traits (0.0 .. 1.0) shaped organically by how the child learns.
 */
@Serializable
data class PetPersonalityTraits(
    val curiosity: Float = 0.55f,
    val playfulness: Float = 0.60f,
    val encouragement: Float = 0.70f,
    val bravery: Float = 0.50f,
    val creativity: Float = 0.55f,
)

@Serializable
enum class PetMemoryKind {
    FAVORITE_TOPIC,
    SHARED_MILESTONE,
    GENTLE_BREAKTHROUGH,
    ADVENTURE_CHAPTER,
}

@Serializable
data class PetMemoryEntry(
    val id: String,
    val kind: PetMemoryKind,
    val summaryVi: String,
    val englishAnchor: String,
    val createdAtEpochMs: Long,
)

/**
 * Persistent Pet state.
 * STRICT INVARIANT: friendshipPoints, learningXp, and growthStage NEVER decrease
 * due to inactivity or mistakes.
 */
@Serializable
data class PetState(
    val species: PetSpecies = PetSpecies.MOCHI,
    val customName: String = "Mochi",
    val learningXp: Int = 0,
    val friendshipPoints: Int = 10,
    val emotion: PetEmotionState = PetEmotionState.IDLE_COZY,
    val personality: PetPersonalityTraits = PetPersonalityTraits(),
    val unlockedAdventures: List<String> = listOf("Khu Vườn Chữ Cái"),
    val memories: List<PetMemoryEntry> = emptyList(),
    val lastInteractionEpochMs: Long = 0L,
) {
    val growthStage: PetGrowthStage get() = PetGrowthStage.forXp(learningXp)

    val nextStageXp: Int
        get() {
            val next = PetGrowthStage.entries.firstOrNull { it.minXp > learningXp }
            return next?.minXp ?: (learningXp + 200)
        }
}
