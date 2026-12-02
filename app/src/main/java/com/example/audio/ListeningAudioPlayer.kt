package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.TranscriptLine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

private const val TAG = "ListeningAudioPlayer"

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isTtsReady: Boolean = false,
    val isFallbackTimerMode: Boolean = false,
    val currentLineIndex: Int = 0,
    val currentPositionMs: Long = 0L,
    val totalDurationMs: Long = 1L,
    val playbackSpeed: Float = 1.0f,
    val loopSingleLine: Boolean = false,
    val currentSpeaker: String = ""
)

class ListeningAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var tts: TextToSpeech? = null
    private var lines: List<TranscriptLine> = emptyList()
    private var progressTickerJob: Job? = null
    private var fallbackJob: Job? = null
    private var activeSessionToken: Long = 0L

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val usResult = engine.setLanguage(Locale.US)
                    val ready = usResult != TextToSpeech.LANG_MISSING_DATA &&
                        usResult != TextToSpeech.LANG_NOT_SUPPORTED
                    val finalReady = if (ready) {
                        true
                    } else {
                        val ukResult = engine.setLanguage(Locale.UK)
                        ukResult != TextToSpeech.LANG_MISSING_DATA &&
                            ukResult != TextToSpeech.LANG_NOT_SUPPORTED
                    }
                    if (finalReady) {
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                // Handled on main thread when queued
                            }

                            override fun onDone(utteranceId: String?) {
                                val expectedToken = activeSessionToken
                                if (utteranceId?.startsWith("line_${expectedToken}_") == true) {
                                    scope.launch {
                                        if (activeSessionToken == expectedToken && _state.value.isPlaying) {
                                            advanceAfterLineComplete()
                                        }
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                val expectedToken = activeSessionToken
                                if (utteranceId?.startsWith("line_${expectedToken}_") == true) {
                                    scope.launch {
                                        if (activeSessionToken == expectedToken && _state.value.isPlaying) {
                                            Log.w(TAG, "TTS utterance error, switching to cadence playback")
                                            _state.update { it.copy(isFallbackTimerMode = true) }
                                            startFallbackLineTimer(_state.value.currentLineIndex)
                                        }
                                    }
                                }
                            }
                        })
                    }
                    _state.update {
                        it.copy(
                            isTtsReady = finalReady,
                            isFallbackTimerMode = !finalReady
                        )
                    }
                } else {
                    Log.w(TAG, "TTS init status=$status, using timed transcript sync fallback")
                    _state.update {
                        it.copy(isTtsReady = false, isFallbackTimerMode = true)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
            _state.update { it.copy(isTtsReady = false, isFallbackTimerMode = true) }
        }
    }

    fun loadTranscript(transcript: List<TranscriptLine>, resumePositionMs: Long = 0L) {
        stopInternal()
        lines = transcript
        val totalMs = transcript.lastOrNull()?.endMs?.coerceAtLeast(1000L) ?: 1000L
        val safePos = resumePositionMs.coerceIn(0L, totalMs)
        val startIndex = transcript.indexOfFirst { safePos in it.startMs..it.endMs }
            .takeIf { it >= 0 }
            ?: transcript.indexOfLast { it.startMs <= safePos }.coerceAtLeast(0)
        _state.update {
            it.copy(
                isPlaying = false,
                currentLineIndex = startIndex,
                currentPositionMs = safePos,
                totalDurationMs = totalMs,
                currentSpeaker = transcript.getOrNull(startIndex)?.speaker.orEmpty()
            )
        }
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) {
            pause()
        } else {
            playFromLine(_state.value.currentLineIndex)
        }
    }

    fun playFromLine(lineIndex: Int) {
        if (lines.isEmpty()) return
        val safeIndex = lineIndex.coerceIn(0, lines.lastIndex)
        stopInternal()
        val line = lines[safeIndex]
        _state.update {
            it.copy(
                isPlaying = true,
                currentLineIndex = safeIndex,
                currentPositionMs = line.startMs,
                currentSpeaker = line.speaker
            )
        }
        speakCurrentLine(safeIndex)
    }

    fun pause() {
        stopInternal()
        _state.update { it.copy(isPlaying = false) }
    }

    fun seekToFraction(fraction: Float) {
        if (lines.isEmpty()) return
        val clamped = fraction.coerceIn(0f, 1f)
        val targetMs = (clamped * _state.value.totalDurationMs).toLong()
        val targetIndex = lines.indexOfFirst { targetMs in it.startMs..it.endMs }
            .takeIf { it >= 0 }
            ?: lines.indexOfLast { it.startMs <= targetMs }.coerceAtLeast(0)
        val wasPlaying = _state.value.isPlaying
        stopInternal()
        _state.update {
            it.copy(
                currentLineIndex = targetIndex,
                currentPositionMs = targetMs,
                currentSpeaker = lines.getOrNull(targetIndex)?.speaker.orEmpty(),
                isPlaying = wasPlaying
            )
        }
        if (wasPlaying) {
            speakCurrentLine(targetIndex)
        }
    }

    fun skipLine(delta: Int) {
        if (lines.isEmpty()) return
        val nextIndex = (_state.value.currentLineIndex + delta).coerceIn(0, lines.lastIndex)
        val wasPlaying = _state.value.isPlaying
        if (wasPlaying) {
            playFromLine(nextIndex)
        } else {
            val line = lines[nextIndex]
            _state.update {
                it.copy(
                    currentLineIndex = nextIndex,
                    currentPositionMs = line.startMs,
                    currentSpeaker = line.speaker
                )
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.6f, 1.8f)
        val wasPlaying = _state.value.isPlaying
        _state.update { it.copy(playbackSpeed = safeSpeed) }
        if (wasPlaying) {
            playFromLine(_state.value.currentLineIndex)
        }
    }

    fun toggleLoopSingleLine() {
        _state.update { it.copy(loopSingleLine = !it.loopSingleLine) }
    }

    fun speakWord(word: String) {
        val clean = word.trim()
        if (clean.isBlank()) return
        if (_state.value.isPlaying) {
            pause()
        }
        val engine = tts
        if (engine != null && _state.value.isTtsReady) {
            try {
                engine.setSpeechRate(0.9f)
                engine.setPitch(1.0f)
                engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "word_${System.currentTimeMillis()}")
            } catch (e: Exception) {
                Log.w(TAG, "Word pronunciation failed", e)
            }
        }
    }

    private fun speakCurrentLine(index: Int) {
        val line = lines.getOrNull(index) ?: return
        activeSessionToken += 1
        val token = activeSessionToken

        startLineProgressTicker(line)

        val engine = tts
        if (engine != null && _state.value.isTtsReady && !_state.value.isFallbackTimerMode) {
            try {
                engine.setSpeechRate(_state.value.playbackSpeed)
                val pitch = when {
                    line.speaker.contains("Man", ignoreCase = true) -> 0.88f
                    line.speaker.contains("Woman", ignoreCase = true) -> 1.12f
                    else -> 1.0f
                }
                engine.setPitch(pitch)
                val res = engine.speak(
                    line.textEn,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "line_${token}_$index"
                )
                if (res != TextToSpeech.SUCCESS) {
                    _state.update { it.copy(isFallbackTimerMode = true) }
                    startFallbackLineTimer(index)
                }
            } catch (e: Exception) {
                Log.w(TAG, "TTS speak failed, falling back to timer", e)
                _state.update { it.copy(isFallbackTimerMode = true) }
                startFallbackLineTimer(index)
            }
        } else {
            startFallbackLineTimer(index)
        }
    }

    private fun startLineProgressTicker(line: TranscriptLine) {
        progressTickerJob?.cancel()
        val lineDuration = (line.endMs - line.startMs).coerceAtLeast(1500L)
        val speed = _state.value.playbackSpeed.coerceAtLeast(0.5f)
        val scaledDuration = (lineDuration / speed).toLong().coerceAtLeast(600L)
        val startClock = System.currentTimeMillis()
        progressTickerJob = scope.launch {
            while (_state.value.isPlaying) {
                val elapsed = System.currentTimeMillis() - startClock
                val ratio = (elapsed.toFloat() / scaledDuration.toFloat()).coerceIn(0f, 1f)
                val interpolatedMs = line.startMs + (lineDuration * ratio).toLong()
                _state.update { it.copy(currentPositionMs = interpolatedMs) }
                if (ratio >= 1f) break
                delay(120L)
            }
        }
    }

    private fun startFallbackLineTimer(index: Int) {
        fallbackJob?.cancel()
        val line = lines.getOrNull(index) ?: return
        val lineDuration = (line.endMs - line.startMs).coerceAtLeast(2200L)
        val speed = _state.value.playbackSpeed.coerceAtLeast(0.5f)
        val waitMs = (lineDuration / speed).toLong().coerceAtLeast(1000L)
        val token = activeSessionToken
        fallbackJob = scope.launch {
            delay(waitMs)
            if (activeSessionToken == token && _state.value.isPlaying) {
                advanceAfterLineComplete()
            }
        }
    }

    private fun advanceAfterLineComplete() {
        val stateNow = _state.value
        if (lines.isEmpty()) {
            pause()
            return
        }
        if (stateNow.loopSingleLine) {
            playFromLine(stateNow.currentLineIndex)
        } else if (stateNow.currentLineIndex < lines.lastIndex) {
            playFromLine(stateNow.currentLineIndex + 1)
        } else {
            stopInternal()
            _state.update {
                it.copy(
                    isPlaying = false,
                    currentPositionMs = it.totalDurationMs
                )
            }
        }
    }

    private fun stopInternal() {
        activeSessionToken += 1
        progressTickerJob?.cancel()
        progressTickerJob = null
        fallbackJob?.cancel()
        fallbackJob = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun release() {
        stopInternal()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        scope.cancel()
    }
}
