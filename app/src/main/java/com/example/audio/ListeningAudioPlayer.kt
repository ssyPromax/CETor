package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.model.AudioSourceType
import com.example.model.AudioTrack
import com.example.model.ListeningQuestion
import com.example.model.TrackAudioSource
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "OfficialAudioPlayer"

data class AudioPlaybackState(
    val trackId: String = "",
    val hasAudioSource: Boolean = false,
    val sourceDisplayName: String = "",
    val sourceType: AudioSourceType? = null,
    val isPreparing: Boolean = false,
    val isPrepared: Boolean = false,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val totalDurationMs: Long = 1L,
    val playbackSpeed: Float = 1.0f,
    val activeLineIndex: Int = 0,
    val isInQuestionsPhase: Boolean = false,
    val activeQuestionId: String? = null,
    val loopSingleLine: Boolean = false,
    val errorMessage: String? = null
)

/**
 * High-definition MediaPlayer engine for official CET-4 / CET-6 audio files (MP3 / M4A / WAV / AAC).
 * Zero machine TTS — plays real human studio recordings imported locally via SAF or bound via HTTPS URL.
 */
class OfficialAudioPlayer(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: AudioTrack? = null
    private var currentSource: TrackAudioSource? = null
    private var pendingSeekMs: Long = 0L
    private var autoPlayAfterPrepare: Boolean = false
    private var tickerJob: Job? = null

    fun bindTrack(
        track: AudioTrack,
        audioSource: TrackAudioSource?,
        resumePositionMs: Long = 0L
    ) {
        val sameTrack = currentTrack?.id == track.id
        val sameSource = currentSource?.sourceUri == audioSource?.sourceUri &&
            currentSource?.sourceType == audioSource?.sourceType

        if (sameTrack && sameSource) {
            if (resumePositionMs > 0L && _state.value.currentPositionMs == 0L) {
                seekTo(resumePositionMs)
            }
            return
        }

        stopAndReleasePlayer()
        currentTrack = track
        currentSource = audioSource
        pendingSeekMs = resumePositionMs.coerceAtLeast(0L)
        autoPlayAfterPrepare = false

        val fallbackDuration = track.durationMs.coerceAtLeast(1_000L)
        if (audioSource == null) {
            _state.value = AudioPlaybackState(
                trackId = track.id,
                hasAudioSource = false,
                sourceDisplayName = "",
                sourceType = null,
                isPreparing = false,
                isPrepared = false,
                isPlaying = false,
                currentPositionMs = 0L,
                totalDurationMs = fallbackDuration,
                playbackSpeed = _state.value.playbackSpeed,
                activeLineIndex = 0,
                loopSingleLine = false,
                errorMessage = null
            )
            return
        }

        _state.value = AudioPlaybackState(
            trackId = track.id,
            hasAudioSource = true,
            sourceDisplayName = audioSource.displayName,
            sourceType = audioSource.sourceType,
            isPreparing = true,
            isPrepared = false,
            isPlaying = false,
            currentPositionMs = pendingSeekMs,
            totalDurationMs = fallbackDuration,
            playbackSpeed = _state.value.playbackSpeed,
            activeLineIndex = findLineIndexForPosition(track, pendingSeekMs, fallbackDuration),
            isInQuestionsPhase = isQuestionsPhase(track, pendingSeekMs, fallbackDuration),
            activeQuestionId = findActiveQuestionId(track, pendingSeekMs, fallbackDuration),
            loopSingleLine = false,
            errorMessage = null
        )

        preparePlayer(track, audioSource)
    }

    private fun preparePlayer(track: AudioTrack, source: TrackAudioSource) {
        val player = MediaPlayer()
        mediaPlayer = player

        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            when (source.sourceType) {
                AudioSourceType.BUNDLED_ASSET -> {
                    appContext.assets.openFd(source.sourceUri).use { afd ->
                        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                }
                AudioSourceType.LOCAL_URI -> {
                    player.setDataSource(appContext, Uri.parse(source.sourceUri))
                }
                AudioSourceType.REMOTE_URL -> {
                    player.setDataSource(source.sourceUri)
                }
            }

            player.setOnPreparedListener { mp ->
                if (mediaPlayer !== mp) return@setOnPreparedListener
                val realDuration = mp.duration.toLong().takeIf { it > 0L } ?: track.durationMs.coerceAtLeast(1_000L)
                val targetPos = pendingSeekMs.coerceIn(0L, (realDuration - 300L).coerceAtLeast(0L))
                if (targetPos > 0L) {
                    runCatching { mp.seekTo(targetPos.toInt()) }
                }
                applySpeedToPlayer(mp, _state.value.playbackSpeed)
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPrepared = true,
                        totalDurationMs = realDuration,
                        currentPositionMs = targetPos,
                        activeLineIndex = findLineIndexForPosition(track, targetPos, realDuration),
                        isInQuestionsPhase = isQuestionsPhase(track, targetPos, realDuration),
                        activeQuestionId = findActiveQuestionId(track, targetPos, realDuration),
                        errorMessage = null
                    )
                }
                if (autoPlayAfterPrepare) {
                    autoPlayAfterPrepare = false
                    startPlaybackInternal()
                }
            }

            player.setOnCompletionListener { mp ->
                if (mediaPlayer !== mp) return@setOnCompletionListener
                stopTicker()
                val total = _state.value.totalDurationMs
                _state.update {
                    it.copy(
                        isPlaying = false,
                        currentPositionMs = total
                    )
                }
            }

            player.setOnErrorListener { mp, what, extra ->
                if (mediaPlayer !== mp) return@setOnErrorListener true
                Log.e(TAG, "MediaPlayer error what=$what extra=$extra uri=${source.sourceUri}")
                stopTicker()
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPrepared = false,
                        isPlaying = false,
                        errorMessage = when (source.sourceType) {
                            AudioSourceType.BUNDLED_ASSET -> "内置离线听力音频加载失败，请重试"
                            AudioSourceType.LOCAL_URI -> "音频文件无法读取或已被移动，请重新导入官方音频"
                            AudioSourceType.REMOTE_URL -> "网络音频加载失败，请检查链接是否可直连 MP3/M4A"
                        }
                    )
                }
                true
            }

            player.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaPlayer for ${source.sourceUri}", e)
            stopAndReleasePlayer()
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPrepared = false,
                    isPlaying = false,
                    errorMessage = "无法打开该音频源，请确认格式为 MP3/M4A/WAV 或重新导入"
                )
            }
        }
    }

    fun togglePlayPause(): Boolean {
        val st = _state.value
        if (!st.hasAudioSource) return false
        if (st.isPlaying) {
            pause()
            return true
        }
        if (st.isPreparing) {
            autoPlayAfterPrepare = true
            return true
        }
        if (!st.isPrepared) {
            val track = currentTrack ?: return false
            val src = currentSource ?: return false
            autoPlayAfterPrepare = true
            _state.update { it.copy(isPreparing = true, errorMessage = null) }
            stopAndReleasePlayer()
            preparePlayer(track, src)
            return true
        }
        startPlaybackInternal()
        return true
    }

    private fun startPlaybackInternal() {
        val mp = mediaPlayer ?: return
        val st = _state.value
        if (!st.isPrepared) return
        try {
            if (st.currentPositionMs >= st.totalDurationMs - 350L) {
                mp.seekTo(0)
                _state.update { it.copy(currentPositionMs = 0L, activeLineIndex = 0) }
            }
            applySpeedToPlayer(mp, st.playbackSpeed)
            mp.start()
            _state.update { it.copy(isPlaying = true, errorMessage = null) }
            startTicker()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start playback", e)
            _state.update { it.copy(isPlaying = false, errorMessage = "播放启动失败，请重试") }
        }
    }

    fun pause() {
        autoPlayAfterPrepare = false
        stopTicker()
        val mp = mediaPlayer
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) {
                    mp.pause()
                }
            }
        }
        _state.update { it.copy(isPlaying = false) }
    }

    fun seekTo(positionMs: Long) {
        val track = currentTrack ?: return
        val total = _state.value.totalDurationMs.coerceAtLeast(1L)
        val clamped = positionMs.coerceIn(0L, total)
        pendingSeekMs = clamped
        val mp = mediaPlayer
        if (mp != null && _state.value.isPrepared) {
            runCatching { mp.seekTo(clamped.toInt()) }
        }
        _state.update {
            it.copy(
                currentPositionMs = clamped,
                activeLineIndex = findLineIndexForPosition(track, clamped, total),
                isInQuestionsPhase = isQuestionsPhase(track, clamped, total),
                activeQuestionId = findActiveQuestionId(track, clamped, total)
            )
        }
    }

    fun seekBy(deltaMs: Long) {
        seekTo(_state.value.currentPositionMs + deltaMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val mp = mediaPlayer
        if (mp != null && _state.value.isPrepared) {
            applySpeedToPlayer(mp, clamped)
        }
    }

    fun toggleLoopSingleLine() {
        _state.update { it.copy(loopSingleLine = !it.loopSingleLine) }
    }

    fun playFromLine(lineIndex: Int) {
        val track = currentTrack ?: return
        if (lineIndex !in track.transcript.indices) return
        val total = _state.value.totalDurationMs.coerceAtLeast(1L)
        val scaledStart = mapNominalMs(track, track.transcript[lineIndex].startMs, total)
        seekTo(scaledStart)
        if (_state.value.hasAudioSource && !_state.value.isPlaying) {
            togglePlayPause()
        }
    }

    fun playFromQuestion(question: ListeningQuestion) {
        val track = currentTrack ?: return
        if (question.audioStartMs <= 0L) return
        val total = _state.value.totalDurationMs.coerceAtLeast(1L)
        val scaledStart = mapNominalMs(track, question.audioStartMs, total)
        seekTo(scaledStart)
        if (_state.value.hasAudioSource && !_state.value.isPlaying) {
            togglePlayPause()
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                val track = currentTrack
                if (mp == null || track == null || !_state.value.isPlaying) {
                    break
                }
                val pos = runCatching { mp.currentPosition.toLong() }.getOrDefault(_state.value.currentPositionMs)
                val total = _state.value.totalDurationMs.coerceAtLeast(1L)

                if (_state.value.loopSingleLine && _state.value.activeLineIndex in track.transcript.indices) {
                    val loopIdx = _state.value.activeLineIndex
                    val line = track.transcript[loopIdx]
                    val startMs = mapNominalMs(track, line.startMs, total)
                    val endMs = mapNominalMs(track, line.endMs, total)
                    if (pos >= endMs - 100L) {
                        runCatching { mp.seekTo(startMs.toInt()) }
                        _state.update { it.copy(currentPositionMs = startMs) }
                        delay(120L)
                        continue
                    }
                    _state.update { it.copy(currentPositionMs = pos) }
                } else {
                    val idx = findLineIndexForPosition(track, pos, total)
                    val inQ = isQuestionsPhase(track, pos, total)
                    val activeQ = findActiveQuestionId(track, pos, total)
                    _state.update {
                        it.copy(
                            currentPositionMs = pos,
                            activeLineIndex = idx,
                            isInQuestionsPhase = inQ,
                            activeQuestionId = activeQ
                        )
                    }
                }
                delay(120L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun applySpeedToPlayer(mp: MediaPlayer, speed: Float) {
        runCatching {
            val wasPlaying = mp.isPlaying
            val params = mp.playbackParams
            params.speed = speed
            mp.playbackParams = params
            if (!wasPlaying && mp.isPlaying) {
                mp.pause()
            }
        }.onFailure { e ->
            Log.w(TAG, "Unable to set playback speed=$speed", e)
        }
    }

    private fun mapNominalMs(track: AudioTrack, nominalMs: Long, actualTotalMs: Long): Long {
        val nominal = track.durationMs.coerceAtLeast(1L)
        return ((nominalMs.toDouble() / nominal.toDouble()) * actualTotalMs).toLong()
            .coerceIn(0L, actualTotalMs)
    }

    private fun isQuestionsPhase(
        track: AudioTrack,
        positionMs: Long,
        actualTotalMs: Long
    ): Boolean {
        if (track.questionsStartMs <= 0L) return false
        return positionMs >= mapNominalMs(track, track.questionsStartMs, actualTotalMs)
    }

    private fun findActiveQuestionId(
        track: AudioTrack,
        positionMs: Long,
        actualTotalMs: Long
    ): String? {
        for (q in track.questions) {
            if (q.audioStartMs > 0L && q.audioEndMs > q.audioStartMs) {
                val s = mapNominalMs(track, q.audioStartMs, actualTotalMs)
                val e = mapNominalMs(track, q.audioEndMs, actualTotalMs)
                if (positionMs in s until e) {
                    return q.id
                }
            }
        }
        return null
    }

    private fun findLineIndexForPosition(
        track: AudioTrack,
        positionMs: Long,
        actualTotalMs: Long
    ): Int {
        if (track.transcript.isEmpty()) return -1
        if (isQuestionsPhase(track, positionMs, actualTotalMs)) return -1
        val idx = track.transcript.indexOfFirst { line ->
            positionMs < mapNominalMs(track, line.endMs, actualTotalMs)
        }
        return if (idx >= 0) idx else track.transcript.lastIndex
    }

    private fun stopAndReleasePlayer() {
        stopTicker()
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
    }

    fun release() {
        stopAndReleasePlayer()
        scope.cancel()
    }
}
