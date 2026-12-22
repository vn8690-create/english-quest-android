package com.englishquest.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnglishQuestDao {

    @Query("SELECT * FROM learner_state WHERE id = 'primary_child' LIMIT 1")
    fun observeLearnerState(): Flow<LearnerStateEntity?>

    @Query("SELECT * FROM learner_state WHERE id = 'primary_child' LIMIT 1")
    suspend fun getLearnerState(): LearnerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLearnerState(entity: LearnerStateEntity)

    @Query("SELECT * FROM pet_state WHERE id = 'primary_pet' LIMIT 1")
    fun observePetState(): Flow<PetStateEntity?>

    @Query("SELECT * FROM pet_state WHERE id = 'primary_pet' LIMIT 1")
    suspend fun getPetState(): PetStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPetState(entity: PetStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabMasteries(items: List<VocabMasteryEntity>)

    @Query("SELECT COUNT(*) FROM vocab_mastery WHERE familiarity >= 0.70")
    fun observeMasteredVocabCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPetMemories(items: List<PetMemoryEntity>)

    @Query("SELECT * FROM pet_memory ORDER BY createdAtEpochMs DESC LIMIT 20")
    fun observeRecentMemories(): Flow<List<PetMemoryEntity>>
}
