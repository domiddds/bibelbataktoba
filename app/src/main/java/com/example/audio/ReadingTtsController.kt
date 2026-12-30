package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class ReadingSegment(
    val label: String,
    val reference: String,
    val spokenText: String
)

data class TtsPlaybackState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val currentSegmentIndex: Int = 0,
    val currentLabel: String = "",
    val currentRef: String = "",
    val totalSegments: Int = 0,
    val speed: Float = 1.0f,
    val statusMessage: String? = null
)

/**
 * Real offline on-device TextToSpeech controller backing the "Dengarkan bacaan" button
 * on Beranda and Reading Detail screens.
 */
class ReadingTtsController(context: Context) {
    private var tts: TextToSpeech? = null
    private var segments: List<ReadingSegment> = emptyList()
    private val _state = MutableStateFlow(TtsPlaybackState())
    val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) {
                        val nextIdx = _state.value.currentSegmentIndex + 1
                        if (_state.value.isPlaying && nextIdx < segments.size) {
                            speakSegment(nextIdx)
                        } else {
                            _state.value = _state.value.copy(isPlaying = false, statusMessage = null)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            statusMessage = "Audio tidak tersedia pada perangkat ini."
                        )
                    }
                })
                _state.value = _state.value.copy(isReady = true)
            } else {
                _state.value = _state.value.copy(
                    isReady = false,
                    statusMessage = "Mesin suara (TTS) perangkat tidak tersedia."
                )
            }
        }
    }

    fun playSegments(newSegments: List<ReadingSegment>, language: AppLanguage, startIndex: Int = 0) {
        if (newSegments.isEmpty()) return
        segments = newSegments
        val locale = when (language) {
            AppLanguage.INDONESIAN, AppLanguage.BATAK_TOBA -> Locale.forLanguageTag("id-ID")
            AppLanguage.ENGLISH -> Locale.US
            AppLanguage.LATIN -> Locale.forLanguageTag("it-IT") // clear classical syllable cadence fallback
        }
        val engine = tts
        if (engine == null || !_state.value.isReady) {
            _state.value = _state.value.copy(
                isPlaying = false,
                statusMessage = "Menyiapkan suara perangkat... silakan coba sesaat lagi."
            )
            return
        }
        val res = engine.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.getDefault())
        }
        engine.setSpeechRate(_state.value.speed)
        speakSegment(startIndex.coerceIn(0, newSegments.lastIndex))
    }

    private fun speakSegment(index: Int) {
        val seg = segments.getOrNull(index) ?: return
        _state.value = _state.value.copy(
            isPlaying = true,
            currentSegmentIndex = index,
            currentLabel = seg.label,
            currentRef = seg.reference,
            totalSegments = segments.size,
            statusMessage = null
        )
        val params = Bundle()
        tts?.speak(seg.spokenText, TextToSpeech.QUEUE_FLUSH, params, "reading_$index")
    }

    fun next(language: AppLanguage) {
        if (segments.isEmpty()) return
        val nextIdx = (_state.value.currentSegmentIndex + 1).coerceAtMost(segments.lastIndex)
        playSegments(segments, language, nextIdx)
    }

    fun previous(language: AppLanguage) {
        if (segments.isEmpty()) return
        val prevIdx = (_state.value.currentSegmentIndex - 1).coerceAtLeast(0)
        playSegments(segments, language, prevIdx)
    }

    fun cycleSpeed() {
        val nextSpeed = when {
            _state.value.speed < 0.95f -> 1.0f
            _state.value.speed < 1.15f -> 1.25f
            else -> 0.85f
        }
        _state.value = _state.value.copy(speed = nextSpeed)
        tts?.setSpeechRate(nextSpeed)
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(isPlaying = false, statusMessage = null)
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
