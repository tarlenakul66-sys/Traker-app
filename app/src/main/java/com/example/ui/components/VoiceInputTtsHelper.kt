package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

private const val VOICE_TAG = "DecidelyVoice"

private val MARATHI_MARKERS = listOf(
    "आहे", "आहेत", "नाही", "तुम्ही", "तुमचे", "तुमच्या", "कसे", "कसा", "कशी",
    "काय", "किती", "कोणता", "कोणते", "घ्यावा", "घ्यावे", "करावा", "करावे",
    "मिळते", "मिळतो", "असते", "पाहिजे", "साठी", "आणि", "किंवा", "मध्ये", "किंमत"
)

fun detectLocaleForText(text: String): Locale {
    val hasDevanagari = text.any { it in '\u0900'..'\u097F' }
    if (!hasDevanagari) return Locale("en", "IN")
    val looksMarathi = MARATHI_MARKERS.any { text.contains(it) } ||
        text.contains('ळ')
    return if (looksMarathi) Locale("mr", "IN") else Locale("hi", "IN")
}

class VoiceAssistantController(
    private val context: Context
) {
    var isListening by mutableStateOf(false)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var speakingMessageId by mutableStateOf<String?>(null)
        private set
    var voiceError by mutableStateOf<String?>(null)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var ttsReady by mutableStateOf(false)
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                mainHandler.post {
                    ttsReady = (status == TextToSpeech.SUCCESS)
                    if (ttsReady) {
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                mainHandler.post { isSpeaking = true }
                            }

                            override fun onDone(utteranceId: String?) {
                                mainHandler.post {
                                    isSpeaking = false
                                    speakingMessageId = null
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                mainHandler.post {
                                    isSpeaking = false
                                    speakingMessageId = null
                                }
                            }
                        })
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(VOICE_TAG, "TTS init failed", e)
        }
    }

    fun isSpeechAvailable(): Boolean = try {
        SpeechRecognizer.isRecognitionAvailable(context)
    } catch (_: Exception) {
        false
    }

    fun reportPermissionDenied() {
        isListening = false
        voiceError = "Microphone permission denied. Enable it in Settings or type your question."
    }

    fun clearError() {
        voiceError = null
    }

    fun startListening(
        localeTag: String,
        onPartialOrFinal: (text: String, isFinal: Boolean) -> Unit
    ) {
        voiceError = null
        if (!isSpeechAvailable()) {
            voiceError = "Voice recognition is not available on this device."
            return
        }
        stopSpeaking()
        stopListening()

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }

                override fun onError(error: Int) {
                    isListening = false
                    voiceError = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech heard. Tap mic and try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Please try again."
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        else -> "Voice input stopped (code $error). You can type instead."
                    }
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    if (text.isNotEmpty()) {
                        onPartialOrFinal(text, true)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    if (text.isNotEmpty()) {
                        onPartialOrFinal(text, false)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            isListening = true
            recognizer.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            voiceError = "Could not start microphone: ${e.localizedMessage ?: "unavailable"}"
            Log.e(VOICE_TAG, "Speech start error", e)
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
            isListening = false
        }
    }

    fun speak(messageId: String, text: String, preferredLocaleTag: String? = null) {
        voiceError = null
        if (!ttsReady || tts == null) {
            voiceError = "Text-to-speech engine is not ready on this device."
            return
        }
        if (isSpeaking && speakingMessageId == messageId) {
            stopSpeaking()
            return
        }
        stopListening()
        val locale = if (preferredLocaleTag != null && preferredLocaleTag != "AUTO") {
            Locale.forLanguageTag(preferredLocaleTag)
        } else {
            detectLocaleForText(text)
        }
        val cleanText = text
            .replace("**", "")
            .replace("*", "")
            .replace("#", "")
            .take(3500)
        try {
            val langResult = tts?.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("en", "IN"))
            }
            speakingMessageId = messageId
            isSpeaking = true
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, messageId)
        } catch (e: Exception) {
            isSpeaking = false
            speakingMessageId = null
            voiceError = "Unable to play voice output."
            Log.e(VOICE_TAG, "TTS speak error", e)
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        } finally {
            isSpeaking = false
            speakingMessageId = null
        }
    }

    fun release() {
        stopListening()
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}

@Composable
fun rememberVoiceAssistantController(): VoiceAssistantController {
    val context = LocalContext.current
    val controller = remember(context) { VoiceAssistantController(context) }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}
