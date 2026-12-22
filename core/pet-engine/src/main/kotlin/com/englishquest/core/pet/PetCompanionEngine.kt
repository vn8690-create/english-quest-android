package com.englishquest.core.pet

import com.englishquest.core.model.ActivityType
import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.LearnerContextSnapshot
import com.englishquest.core.model.PetEmotionState
import com.englishquest.core.model.PetGrowthStage
import com.englishquest.core.model.PetMemoryEntry
import com.englishquest.core.model.PetMemoryKind
import com.englishquest.core.model.PetPersonalityTraits
import com.englishquest.core.model.PetState
import com.englishquest.core.model.StepAttemptOutcome
import com.englishquest.core.model.TutorTurnRequest
import com.englishquest.core.model.TutorTurnResponse

data class BilingualPetLine(
    val textEn: String,
    val textVi: String,
    val emotion: PetEmotionState,
)

/**
 * Manages the pet's evolving personality, persistent learning memory, emotional reactions,
 * growth stages, and offline context-aware conversations.
 *
 * STRICT SAFETY INVARIANT:
 * Friendship, learningXp, unlockedAdventures, and growthStage NEVER decrease
 * due to inactivity or mistakes.
 */
class PetCompanionEngine {

    companion object {
        private const val TWO_DAYS_MS = 2L * 86_400_000L
        private const val MAX_MEMORIES = 40
    }

    /**
     * Handles returning after any period of inactivity with warmth — ZERO decay.
     */
    fun welcomeAfterReturn(
        pet: PetState,
        snapshot: LearnerContextSnapshot,
        nowEpochMs: Long,
    ): Pair<PetState, BilingualPetLine> {
        val elapsedMs = if (pet.lastInteractionEpochMs > 0L) nowEpochMs - pet.lastInteractionEpochMs else 0L
        val childName = snapshot.profile.nickname
        val latestMemory = pet.memories.firstOrNull()

        val line = when {
            elapsedMs >= TWO_DAYS_MS -> BilingualPetLine(
                textEn = "Yay, $childName! I missed you so much! Ready for a fun 3-minute quest?",
                textVi = "Hoan hô, $childName đã quay lại! ${pet.customName} nhớ bạn lắm! Cùng chơi một nhiệm vụ 3 phút thật vui nhé!",
                emotion = PetEmotionState.CHEERING_PROUD,
            )
            latestMemory != null -> BilingualPetLine(
                textEn = "Hi $childName! Remember \"${latestMemory.englishAnchor}\"? Let’s go on our next adventure!",
                textVi = "Chào $childName! ${pet.customName} vẫn nhớ kỷ niệm: ${latestMemory.summaryVi}. Đi phiêu lưu tiếp nào!",
                emotion = PetEmotionState.ADVENTURE_READY,
            )
            else -> defaultGreetingForStage(pet, snapshot.profile.ageStage, childName)
        }

        // Strict non-decay: preserve exact XP, friendship, and adventures
        val refreshedPet = pet.copy(
            emotion = line.emotion,
            lastInteractionEpochMs = nowEpochMs,
        )
        return refreshedPet to line
    }

    /**
     * Updates pet XP, friendship, personality traits, emotion, and persistent memory from a learning step.
     * Even mistakes gently reward effort and encourage trying with hints!
     */
    fun reactToLearningOutcome(
        pet: PetState,
        outcome: StepAttemptOutcome,
        conceptLabel: String,
        childNickname: String,
    ): Pair<PetState, BilingualPetLine> {
        val prevStage = pet.growthStage

        val xpGain = when {
            outcome.isCorrect && outcome.hintsUsed == 0 -> 24
            outcome.isCorrect && outcome.hintsUsed == 1 -> 18
            outcome.isCorrect -> 14
            else -> 4 // Effort reward: mistakes never reduce XP or friendship
        }
        val friendshipGain = when {
            outcome.isCorrect -> 6
            else -> 2
        }

        val nextXp = pet.learningXp + xpGain
        val nextFriendship = pet.friendshipPoints + friendshipGain
        val nextStage = PetGrowthStage.forXp(nextXp)
        val unlocked = (pet.unlockedAdventures + nextStage.unlockedAdventureVi).distinct()

        val nextPersonality = evolvePersonality(pet.personality, outcome.activityType, outcome.isCorrect)
        val nextEmotion = when {
            nextStage.stageNumber > prevStage.stageNumber -> PetEmotionState.CHEERING_PROUD
            outcome.isCorrect && outcome.activityType == ActivityType.SONG_CHANT_ECHO -> PetEmotionState.SINGING_RHYTHM
            outcome.isCorrect -> PetEmotionState.CHEERING_PROUD
            else -> PetEmotionState.ENCOURAGING_GENTLE
        }

        val updatedMemories = buildUpdatedMemories(
            current = pet.memories,
            outcome = outcome,
            conceptLabel = conceptLabel,
            petName = pet.customName,
            childNickname = childNickname,
            stageUp = if (nextStage.stageNumber > prevStage.stageNumber) nextStage else null,
        )

        val updatedPet = pet.copy(
            learningXp = nextXp,
            friendshipPoints = nextFriendship,
            emotion = nextEmotion,
            personality = nextPersonality,
            unlockedAdventures = unlocked,
            memories = updatedMemories,
            lastInteractionEpochMs = outcome.timestampEpochMs,
        )

        val pronScore = outcome.pronunciationScore
        val line = when {
            nextStage.stageNumber > prevStage.stageNumber -> BilingualPetLine(
                textEn = "Woohoo! I grew into ${nextStage.titleEn}! We unlocked ${nextStage.unlockedAdventureVi}!",
                textVi = "Tuyệt vời quá $childNickname ơi! ${pet.customName} vừa lớn lên thành ${nextStage.titleVi} và mở khóa ${nextStage.unlockedAdventureVi}!",
                emotion = PetEmotionState.CHEERING_PROUD,
            )
            outcome.isCorrect && pronScore != null && pronScore >= 80 -> BilingualPetLine(
                textEn = "Awesome pronunciation, $childNickname! You sounded super clear!",
                textVi = "Phát âm đỉnh quá $childNickname ơi! ${pet.customName} nghe rõ từng âm luôn!",
                emotion = PetEmotionState.CHEERING_PROUD,
            )
            outcome.isCorrect -> BilingualPetLine(
                textEn = "Great job, $childNickname! Learning \"$conceptLabel\" made me stronger!",
                textVi = "Giỏi lắm $childNickname! Học được \"$conceptLabel\" giúp ${pet.customName} thêm năng lượng!",
                emotion = PetEmotionState.CHEERING_PROUD,
            )
            else -> BilingualPetLine(
                textEn = "Nice try, $childNickname! Let’s use a little hint and solve it together!",
                textVi = "Cố gắng rất đáng khen $childNickname ơi! Cùng mở gợi ý nhỏ của ${pet.customName} để chinh phục nhé!",
                emotion = PetEmotionState.ENCOURAGING_GENTLE,
            )
        }

        return updatedPet to line
    }

    fun recordFavoriteTopicMemory(
        pet: PetState,
        topic: String,
        nowEpochMs: Long,
    ): PetState {
        val entry = PetMemoryEntry(
            id = "mem_fav_${nowEpochMs}",
            kind = PetMemoryKind.FAVORITE_TOPIC,
            summaryVi = "Bạn nhỏ rất thích chủ đề \"$topic\"",
            englishAnchor = topic,
            createdAtEpochMs = nowEpochMs,
        )
        return pet.copy(
            memories = (listOf(entry) + pet.memories).distinctBy { it.summaryVi }.take(MAX_MEMORIES),
            lastInteractionEpochMs = nowEpochMs,
        )
    }

    /**
     * Context-aware offline pet tutor reply used whenever the device is offline
     * or when the parent has turned off Cloud AI in Parent Zone.
     */
    fun buildOfflineTutorReply(
        pet: PetState,
        request: TutorTurnRequest,
    ): TutorTurnResponse {
        val targetWord = request.targetWords.firstOrNull() ?: "hello"
        val cleanInput = request.learnerUtterance.trim()
        val memoryRef = pet.memories.firstOrNull()?.englishAnchor

        val (replyEn, replyVi, hintVi, suggestions) = when (request.ageStage) {
            AgeStage.EARLY_3_5 -> Quad(
                "Yay ${request.childNickname}! Can you say \"$targetWord\" with ${pet.customName}?",
                "Hoan hô ${request.childNickname}! Cùng ${pet.customName} đọc to từ \"$targetWord\" nhé!",
                "Chế độ ngoại tuyến thân thiện: Chạm nút Loa để nghe rồi đọc theo từng tiếng thật chậm nhé!",
                listOf(targetWord, "Hello ${pet.customName}!", "I like it!"),
            )
            AgeStage.PRIMARY_6_8 -> Quad(
                "Cool, ${request.childNickname}! You said \"$cleanInput\". Let’s try using \"$targetWord\" in a short sentence!",
                "Hay quá ${request.childNickname}! Bạn vừa nói \"$cleanInput\". Thử đặt một câu ngắn với \"$targetWord\" nhé!",
                if (request.strugglePhonemes.isNotEmpty()) {
                    "Mẹo nhỏ từ ${pet.customName}: Nhớ bật rõ âm ${request.strugglePhonemes.first()} khi đọc nhé!"
                } else {
                    "Gợi ý mẫu câu: \"I see a $targetWord!\" hoặc \"I like $targetWord!\""
                },
                listOf("I like $targetWord!", "Look at the $targetWord!", "Can you help me?"),
            )
            AgeStage.UPPER_9_11 -> Quad(
                "Nice thought, ${request.childNickname}! ${if (memoryRef != null) "It reminds me of $memoryRef! " else ""}Can you tell me WHY using \"$targetWord\"?",
                "Ý tưởng hay lắm ${request.childNickname}! Bạn thử giải thích thêm lý do bằng từ \"because\" và \"$targetWord\" nhé!",
                "Thử nối câu với \"because\" hoặc \"and\" để câu nói sinh động hơn nhé!",
                listOf("I like $targetWord because it is fun!", "Let’s explore more!", "Give me a hint, ${pet.customName}!"),
            )
            AgeStage.TEEN_12_15 -> Quad(
                "Interesting perspective, ${request.childNickname}! How would you connect \"$cleanInput\" with \"$targetWord\" in a real-life example?",
                "Góc nhìn rất thú vị, ${request.childNickname}! Thử liên kết ý của bạn với \"$targetWord\" kèm một ví dụ thực tế nhé.",
                "Mẹo diễn đạt B1: Dùng cụm \"In my opinion, ...\" hoặc \"For instance, ...\" để lập luận tự nhiên hơn.",
                listOf("In my opinion, $targetWord is really useful.", "For instance, I use it every day.", "Can you challenge me with a harder question?"),
            )
        }

        return TutorTurnResponse(
            petReplyEn = replyEn,
            petReplyVi = replyVi,
            petEmotion = PetEmotionState.ENCOURAGING_GENTLE,
            gentleHintOrFeedbackVi = hintVi,
            suggestedChildReplies = suggestions,
            memoryWorthyFactVi = null,
            servedByCloudAi = false,
            safetyFiltered = false,
        )
    }

    private fun evolvePersonality(
        current: PetPersonalityTraits,
        activity: ActivityType,
        isCorrect: Boolean,
    ): PetPersonalityTraits {
        val step = if (isCorrect) 0.03f else 0.01f
        return when (activity) {
            ActivityType.SONG_CHANT_ECHO, ActivityType.SPEAKING_ECHO_GAME ->
                current.copy(
                    playfulness = (current.playfulness + step).coerceAtMost(1f),
                    bravery = (current.bravery + step * 0.7f).coerceAtMost(1f),
                )
            ActivityType.GRADED_READING, ActivityType.WRITING_AND_REASONING ->
                current.copy(
                    curiosity = (current.curiosity + step).coerceAtMost(1f),
                    creativity = (current.creativity + step).coerceAtMost(1f),
                )
            ActivityType.MINI_PRESENTATION, ActivityType.GUIDED_CONVERSATION ->
                current.copy(
                    bravery = (current.bravery + step).coerceAtMost(1f),
                    encouragement = (current.encouragement + step * 0.5f).coerceAtMost(1f),
                )
            else ->
                current.copy(
                    curiosity = (current.curiosity + step * 0.6f).coerceAtMost(1f),
                    encouragement = (current.encouragement + step * 0.6f).coerceAtMost(1f),
                )
        }
    }

    private fun buildUpdatedMemories(
        current: List<PetMemoryEntry>,
        outcome: StepAttemptOutcome,
        conceptLabel: String,
        petName: String,
        childNickname: String,
        stageUp: PetGrowthStage?,
    ): List<PetMemoryEntry> {
        val additions = mutableListOf<PetMemoryEntry>()
        if (stageUp != null) {
            additions += PetMemoryEntry(
                id = "mem_stage_${stageUp.stageNumber}_${outcome.timestampEpochMs}",
                kind = PetMemoryKind.ADVENTURE_CHAPTER,
                summaryVi = "$childNickname và $petName đạt cấp ${stageUp.titleVi}, mở khóa ${stageUp.unlockedAdventureVi}",
                englishAnchor = stageUp.titleEn,
                createdAtEpochMs = outcome.timestampEpochMs,
            )
        }
        if (outcome.isCorrect && (outcome.pronunciationScore ?: 0) >= 85) {
            additions += PetMemoryEntry(
                id = "mem_pron_${outcome.conceptId}_${outcome.timestampEpochMs}",
                kind = PetMemoryKind.GENTLE_BREAKTHROUGH,
                summaryVi = "$childNickname phát âm siêu chuẩn từ \"$conceptLabel\" (${outcome.pronunciationScore}%)",
                englishAnchor = conceptLabel,
                createdAtEpochMs = outcome.timestampEpochMs,
            )
        } else if (outcome.isCorrect && outcome.hintsUsed == 0 && current.size < 6) {
            additions += PetMemoryEntry(
                id = "mem_mile_${outcome.conceptId}_${outcome.timestampEpochMs}",
                kind = PetMemoryKind.SHARED_MILESTONE,
                summaryVi = "Cùng nhau chinh phục \"$conceptLabel\" không cần gợi ý!",
                englishAnchor = conceptLabel,
                createdAtEpochMs = outcome.timestampEpochMs,
            )
        }
        if (additions.isEmpty()) return current
        return (additions + current).distinctBy { it.summaryVi }.take(MAX_MEMORIES)
    }

    private fun defaultGreetingForStage(
        pet: PetState,
        stage: AgeStage,
        childName: String,
    ): BilingualPetLine = when (stage) {
        AgeStage.EARLY_3_5 -> BilingualPetLine(
            textEn = "Hi $childName! I am ${pet.customName}! Let’s listen and play!",
            textVi = "Chào $childName! Tớ là ${pet.customName}! Cùng nghe và chơi thật vui nhé!",
            emotion = PetEmotionState.IDLE_COZY,
        )
        AgeStage.PRIMARY_6_8 -> BilingualPetLine(
            textEn = "Hello $childName! Ready for our English quest today?",
            textVi = "Chào $childName! Sẵn sàng cho chuyến phiêu lưu tiếng Anh hôm nay chưa?",
            emotion = PetEmotionState.ADVENTURE_READY,
        )
        AgeStage.UPPER_9_11 -> BilingualPetLine(
            textEn = "Hey $childName! I planned a smart quest just for your level today!",
            textVi = "Chào $childName! ${pet.customName} vừa chuẩn bị một nhiệm vụ đúng trình độ của bạn hôm nay!",
            emotion = PetEmotionState.ADVENTURE_READY,
        )
        AgeStage.TEEN_12_15 -> BilingualPetLine(
            textEn = "Hey $childName! Ready to sharpen your speaking and thinking in English?",
            textVi = "Chào $childName! Sẵn sàng nâng cấp phản xạ nói và tư duy tiếng Anh hôm nay chưa?",
            emotion = PetEmotionState.ADVENTURE_READY,
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
