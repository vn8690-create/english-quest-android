package com.englishquest.app

import android.app.Application
import com.englishquest.app.network.SecureAiGatewayClient
import com.englishquest.app.speech.AndroidSpeechController
import com.englishquest.core.curriculum.OfflineCurriculumRepository
import com.englishquest.core.database.EnglishQuestDatabase
import com.englishquest.core.database.LearningStateRepository
import com.englishquest.core.database.ParentSettingsStore
import com.englishquest.core.intelligence.PedagogicalDecisionEngine
import com.englishquest.core.intelligence.PronunciationAnalyzer
import com.englishquest.core.pet.PetCompanionEngine

class AppContainer(application: Application) {
    val database: EnglishQuestDatabase = EnglishQuestDatabase.build(application)
    val learningRepository = LearningStateRepository(database.dao())
    val parentSettingsStore = ParentSettingsStore(application)
    val curriculumRepository = OfflineCurriculumRepository()
    val pronunciationAnalyzer = PronunciationAnalyzer()
    val decisionEngine = PedagogicalDecisionEngine(pronunciationAnalyzer = pronunciationAnalyzer)
    val petEngine = PetCompanionEngine()
    val speechController = AndroidSpeechController(application)
    val gatewayClient = SecureAiGatewayClient(petEngine)
}

class EnglishQuestApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        container.speechController.release()
        super.onTerminate()
    }
}
