package com.englishquest.core.database

import com.englishquest.core.model.LearnerContextSnapshot
import com.englishquest.core.model.LearnerProfile
import com.englishquest.core.model.PetState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LearningStateRepository(
    private val dao: EnglishQuestDao,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun observeLearnerSnapshot(): Flow<LearnerContextSnapshot> =
        dao.observeLearnerState().map { entity ->
            if (entity == null) {
                LearnerContextSnapshot(profile = LearnerProfile())
            } else {
                runCatching { json.decodeFromString<LearnerContextSnapshot>(entity.snapshotJson) }
                    .getOrElse { LearnerContextSnapshot(profile = LearnerProfile()) }
            }
        }

    fun observePetState(): Flow<PetState> =
        dao.observePetState().map { entity ->
            if (entity == null) {
                PetState()
            } else {
                runCatching { json.decodeFromString<PetState>(entity.petJson) }
                    .getOrElse { PetState() }
            }
        }

    suspend fun saveLearnerSnapshot(snapshot: LearnerContextSnapshot, nowEpochMs: Long) {
        dao.upsertLearnerState(
            LearnerStateEntity(
                snapshotJson = json.encodeToString(snapshot),
                updatedAtEpochMs = nowEpochMs,
            ),
        )
        if (snapshot.vocabMasteries.isNotEmpty()) {
            dao.upsertVocabMasteries(
                snapshot.vocabMasteries.map {
                    VocabMasteryEntity(
                        itemId = it.itemId,
                        word = it.word,
                        familiarity = it.familiarity,
                        stabilityDays = it.stabilityDays,
                        nextReviewEpochMs = it.nextReviewEpochMs,
                        exposures = it.exposures,
                    )
                },
            )
        }
    }

    suspend fun savePetState(pet: PetState, nowEpochMs: Long) {
        dao.upsertPetState(
            PetStateEntity(
                petJson = json.encodeToString(pet),
                updatedAtEpochMs = nowEpochMs,
            ),
        )
        if (pet.memories.isNotEmpty()) {
            dao.upsertPetMemories(
                pet.memories.map {
                    PetMemoryEntity(
                        id = it.id,
                        kind = it.kind.name,
                        summaryVi = it.summaryVi,
                        englishAnchor = it.englishAnchor,
                        createdAtEpochMs = it.createdAtEpochMs,
                    )
                },
            )
        }
    }
}
