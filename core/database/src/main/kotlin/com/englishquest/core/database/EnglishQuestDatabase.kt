package com.englishquest.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LearnerStateEntity::class,
        PetStateEntity::class,
        VocabMasteryEntity::class,
        PetMemoryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class EnglishQuestDatabase : RoomDatabase() {
    abstract fun dao(): EnglishQuestDao

    companion object {
        fun build(context: Context): EnglishQuestDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                EnglishQuestDatabase::class.java,
                "english_quest_pet_tutor.db",
            )
                // STRICT SAFETY RULE: Never use fallbackToDestructiveMigration()
                // so child learning progress and pet memories are never wiped.
                .build()
    }
}
