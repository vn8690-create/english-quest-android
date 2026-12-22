package com.englishquest.app.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Offline-capable Android TextToSpeech (age-calibrated speed) +
 * strictly EXPLICIT-ACTION SpeechRecognizer (never background-listening).
 */
class AndroidSpeechController(context: Context) {

    private val appContext = context.applicationContext
    private var ttsReady = false
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ttsReady = true
            }
        }
    }

    fun speakEnglish(text: String, speechRate: Float = 0.88f) {
        if (!ttsReady || text.isBlank()) return
        tts?.setSpeechRate(speechRate.coerceIn(0.60f, 1.15f))
        tts?.setPitch(1.05f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "eq_${System.currentTimeMillis()}")
    }

    /**
     * MUST only be invoked directly from an explicit user button press.
     */
    fun startExplicitListening(
        onResult: (String) -> Unit,
        onErrorVi: (String) -> Unit,
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onErrorVi("Thiết bị hiện chưa hỗ trợ nhận diện giọng nói. Bạn vẫn có thể gõ hoặc chạm chọn đáp án nhé!")
            return
        }
        stopListening()
        val sr = SpeechRecognizer.createSpeechRecognizer(appContext)
        recognizer = sr
        _isListening.value = true

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                _isListening.value = false
            }

            override fun onError(error: Int) {
                _isListening.value = false
                val msg = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "Phụ huynh hãy cấp quyền Micro cho ứng dụng để bé luyện phát âm nhé!"
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        "Pet chưa nghe rõ giọng bạn. Nhấn nút Micro và đọc to hơn chút nhé!"
                    else ->
                        "Không nghe được lúc này. Bạn thử lại hoặc gõ câu trả lời nhé!"
                }
                onErrorVi(msg)
            }

            override fun onResults(results: Bundle?) {
                _isListening.value = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (spoken.isNotEmpty()) {
                    onResult(spoken)
                } else {
                    onErrorVi("Chưa nhận diện được từ nào. Hãy thử đọc lại nhé!")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        sr.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        recognizer?.stopListening()
        recognizer?.destroy()
        recognizer = null
    }

    fun release() {
        stopListening()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
