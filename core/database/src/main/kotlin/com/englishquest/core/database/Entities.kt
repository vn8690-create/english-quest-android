package com.englishquest.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learner_state")
data class LearnerStateEntity(
    @PrimaryKey val id: String = "primary_child",
    val snapshotJson: String,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "pet_state")
data class PetStateEntity(
    @PrimaryKey val id: String = "primary_pet",
    val petJson: String,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "vocab_mastery")
data class VocabMasteryEntity(
    @PrimaryKey val itemId: String,
    val word: String,
    val familiarity: Float,
    val stabilityDays: Double,
    val nextReviewEpochMs: Long,
    val exposures: Int,
)

@Entity(tableName = "pet_memory")
data class PetMemoryEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val summaryVi: String,
    val englishAnchor: String,
    val createdAtEpochMs: Long,
)
