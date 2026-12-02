package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CetAiService
import com.example.data.CetDictionary
import com.example.data.CetExamBank
import com.example.data.CetorLocalRepository
import com.example.model.AiOverallDiagnosis
import com.example.model.AudioSourceType
import com.example.model.AudioTrack
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ExamSection
import com.example.model.ListeningQuestion
import com.example.model.TrackAudioSource
import com.example.model.VocabEntry
import com.example.model.WordDefinition
import com.example.model.WrongAnswerRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CetorViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface WordLookupUiState {
    data object Hidden : WordLookupUiState
    data class Ready(
        val definition: WordDefinition,
        val contextSentence: String?,
        val sourcePaperTitle: String?
    ) : WordLookupUiState

    data class NotFound(
        val word: String,
        val contextSentence: String?,
        val sourcePaperTitle: String?
    ) : WordLookupUiState
}

sealed interface OverallDiagnosisUiState {
    data object Idle : OverallDiagnosisUiState
    data object Loading : OverallDiagnosisUiState
    data class Success(val diagnosis: AiOverallDiagnosis) : OverallDiagnosisUiState
    data class Error(val message: String) : OverallDiagnosisUiState
}

class CetorViewModel(
    private val repository: CetorLocalRepository,
    private val aiService: CetAiService
) : ViewModel() {

    val examProgressState: StateFlow<UiState<Map<String, ExamProgress>>> =
        repository.observeExamProgress()
            .map<List<ExamProgress>, UiState<Map<String, ExamProgress>>> { list ->
                UiState.Success(list.associateBy { it.id })
            }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing local exam progress", error)
                emit(UiState.Error(error.message ?: "无法读取本地真题进度"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val wrongAnswersState: StateFlow<UiState<List<WrongAnswerRecord>>> =
        repository.observeWrongAnswers()
            .map<List<WrongAnswerRecord>, UiState<List<WrongAnswerRecord>>> { list ->
                UiState.Success(list)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing local wrong answers", error)
                emit(UiState.Error(error.message ?: "无法读取本地错题记录"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val vocabBookState: StateFlow<UiState<List<VocabEntry>>> =
        repository.observeVocabBook()
            .map<List<VocabEntry>, UiState<List<VocabEntry>>> { list ->
                UiState.Success(list)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing local vocab book", error)
                emit(UiState.Error(error.message ?: "无法读取本地生词本"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val trackAudioSourcesState: StateFlow<Map<String, TrackAudioSource>> =
        repository.observeTrackAudioSources()
            .map { userSources ->
                CetExamBank.bundledAudioSources + userSources
            }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing track audio sources", error)
                emit(CetExamBank.bundledAudioSources)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CetExamBank.bundledAudioSources
            )

    private val _wordLookupState = MutableStateFlow<WordLookupUiState>(WordLookupUiState.Hidden)
    val wordLookupState: StateFlow<WordLookupUiState> = _wordLookupState.asStateFlow()

    private val _analyzingRecordIds = MutableStateFlow<Set<String>>(emptySet())
    val analyzingRecordIds: StateFlow<Set<String>> = _analyzingRecordIds.asStateFlow()

    private val _overallDiagnosisState =
        MutableStateFlow<OverallDiagnosisUiState>(OverallDiagnosisUiState.Idle)
    val overallDiagnosisState: StateFlow<OverallDiagnosisUiState> =
        _overallDiagnosisState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    // --- Official Audio Source Binding ---

    fun bindTrackAudioLocal(
        track: AudioTrack,
        uriString: String,
        displayName: String
    ) {
        viewModelScope.launch {
            val res = repository.bindTrackAudioSource(
                trackId = track.id,
                paperId = track.paperId,
                sourceUri = uriString,
                sourceType = AudioSourceType.LOCAL_URI,
                displayName = displayName
            )
            _snackbarMessage.value = if (res.isSuccess) {
                "已导入「${track.title}」官方音频"
            } else {
                "导入音频失败，请重试"
            }
        }
    }

    fun bindTrackAudioUrl(
        track: AudioTrack,
        rawUrl: String
    ) {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("http://", ignoreCase = true)
        ) {
            _snackbarMessage.value = "请输入以 http:// 或 https:// 开头的直连音频链接"
            return
        }
        val cleanName = trimmed.substringAfterLast('/').substringBefore('?').ifBlank { "在线高清音频" }
        viewModelScope.launch {
            val res = repository.bindTrackAudioSource(
                trackId = track.id,
                paperId = track.paperId,
                sourceUri = trimmed,
                sourceType = AudioSourceType.REMOTE_URL,
                displayName = cleanName
            )
            _snackbarMessage.value = if (res.isSuccess) {
                "已绑定「${track.title}」高清音频链接"
            } else {
                "绑定链接失败，请重试"
            }
        }
    }

    fun batchBindSectionAudio(
        paper: ExamPaper,
        section: ExamSection,
        pickedFiles: List<Pair<String, String>>
    ) {
        if (pickedFiles.isEmpty()) return
        val sorted = pickedFiles.sortedBy { it.second.lowercase() }
        val count = minOf(sorted.size, section.tracks.size)
        val bindings = buildList {
            for (i in 0 until count) {
                val track = section.tracks[i]
                val (uriStr, fileName) = sorted[i]
                add(
                    TrackAudioSource(
                        trackId = track.id,
                        paperId = paper.id,
                        sourceUri = uriStr,
                        sourceType = AudioSourceType.LOCAL_URI,
                        displayName = fileName
                    )
                )
            }
        }
        viewModelScope.launch {
            val res = repository.bindTrackAudioSourcesBatch(bindings)
            _snackbarMessage.value = if (res.isSuccess) {
                "已为 ${section.code} 批量绑定 $count 段官方音频"
            } else {
                "批量导入音频失败，请重试"
            }
        }
    }

    fun removeTrackAudio(track: AudioTrack) {
        viewModelScope.launch {
            val res = repository.clearTrackAudioSource(track.id)
            _snackbarMessage.value = if (res.isSuccess) {
                "已解除「${track.title}」音频绑定"
            } else {
                "解除绑定失败"
            }
        }
    }

    // --- Answer & Resume Persistence ---

    fun submitAnswer(
        paper: ExamPaper,
        track: AudioTrack,
        question: ListeningQuestion,
        selectedOption: String,
        updatedAnswersMap: Map<String, String>,
        globalQuestionIndex: Int,
        audioPositionMs: Long
    ) {
        viewModelScope.launch {
            val saveRes = repository.saveExamProgress(
                paper = paper,
                track = track,
                answersMap = updatedAnswersMap,
                lastQuestionIndex = globalQuestionIndex,
                lastAudioPositionMs = audioPositionMs
            )
            if (saveRes.isFailure) {
                _snackbarMessage.value = "本地进度保存失败"
            }

            if (selectedOption != question.correctOption) {
                val wrongRes = repository.recordWrongAnswer(
                    paper = paper,
                    track = track,
                    question = question,
                    selectedOption = selectedOption
                )
                if (wrongRes.isFailure) {
                    _snackbarMessage.value = "错题记录保存失败"
                }
            }
        }
    }

    fun saveResumeCursor(
        paper: ExamPaper,
        track: AudioTrack,
        answersMap: Map<String, String>,
        globalQuestionIndex: Int,
        audioPositionMs: Long
    ) {
        viewModelScope.launch {
            repository.saveExamProgress(
                paper = paper,
                track = track,
                answersMap = answersMap,
                lastQuestionIndex = globalQuestionIndex,
                lastAudioPositionMs = audioPositionMs
            )
        }
    }

    fun resetExamProgress(paperId: String) {
        viewModelScope.launch {
            val res = repository.resetExamProgress(paperId)
            _snackbarMessage.value = if (res.isSuccess) {
                "已重置本套真题进度"
            } else {
                "重置失败，请重试"
            }
        }
    }

    // --- AI Wrong Answer Analysis ---

    fun analyzeWrongAnswer(
        paper: ExamPaper,
        track: AudioTrack,
        question: ListeningQuestion,
        selectedOption: String
    ) {
        val recordId = "${paper.id}_${question.id}".lowercase()
        if (_analyzingRecordIds.value.contains(recordId)) return

        viewModelScope.launch {
            _analyzingRecordIds.update { it + recordId }
            try {
                repository.recordWrongAnswer(paper, track, question, selectedOption)

                val aiResult = aiService.analyzeWrongAnswer(
                    paper = paper,
                    track = track,
                    question = question,
                    selectedOption = selectedOption
                )
                aiResult.fold(
                    onSuccess = { analysis ->
                        val persistRes = repository.saveWrongAnswerAiAnalysis(recordId, analysis)
                        if (persistRes.isFailure) {
                            _snackbarMessage.value = "AI 分析完成，但本地保存失败"
                        }
                    },
                    onFailure = { err ->
                        _snackbarMessage.value = err.message ?: "AI 错题分析失败"
                    }
                )
            } finally {
                _analyzingRecordIds.update { it - recordId }
            }
        }
    }

    fun analyzeWrongRecordById(record: WrongAnswerRecord) {
        val context = CetExamBank.findQuestionContext(record.paperId, record.questionId)
        if (context == null) {
            _snackbarMessage.value = "未找到对应真题原文"
            return
        }
        val (paper, track, question) = context
        val recordId = record.id.ifBlank { "${record.paperId}_${record.questionId}".lowercase() }
        if (_analyzingRecordIds.value.contains(recordId)) return

        viewModelScope.launch {
            _analyzingRecordIds.update { it + recordId }
            try {
                val aiResult = aiService.analyzeWrongAnswer(
                    paper = paper,
                    track = track,
                    question = question,
                    selectedOption = record.selectedOption
                )
                aiResult.fold(
                    onSuccess = { analysis ->
                        val persistRes = repository.saveWrongAnswerAiAnalysis(recordId, analysis)
                        if (persistRes.isFailure) {
                            _snackbarMessage.value = "AI 分析完成，但保存失败"
                        }
                    },
                    onFailure = { err ->
                        _snackbarMessage.value = err.message ?: "AI 错题分析失败"
                    }
                )
            } finally {
                _analyzingRecordIds.update { it - recordId }
            }
        }
    }

    fun generateOverallDiagnosis(records: List<WrongAnswerRecord>) {
        if (records.isEmpty()) {
            _snackbarMessage.value = "完成几道真题并积累错题后即可生成综合诊断"
            return
        }
        viewModelScope.launch {
            _overallDiagnosisState.value = OverallDiagnosisUiState.Loading
            val res = aiService.analyzeOverallWeakness(records)
            res.fold(
                onSuccess = { diagnosis ->
                    _overallDiagnosisState.value = OverallDiagnosisUiState.Success(diagnosis)
                },
                onFailure = { err ->
                    _overallDiagnosisState.value =
                        OverallDiagnosisUiState.Error(err.message ?: "生成诊断报告失败")
                }
            )
        }
    }

    fun toggleWrongAnswerMastered(recordId: String, mastered: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleWrongAnswerMastered(recordId, mastered)
            if (res.isFailure) {
                _snackbarMessage.value = "更新掌握状态失败"
            }
        }
    }

    fun deleteWrongAnswer(recordId: String) {
        viewModelScope.launch {
            val res = repository.deleteWrongAnswer(recordId)
            if (res.isFailure) {
                _snackbarMessage.value = "删除错题失败"
            }
        }
    }

    // --- 100% Offline Dictionary Lookup ---

    fun lookupWord(
        rawWord: String,
        contextSentence: String? = null,
        sourcePaperTitle: String? = null
    ) {
        val clean = CetDictionary.normalizeWord(rawWord)
        if (clean.length < 2) return

        val localHit = CetDictionary.lookupLocal(rawWord)
        if (localHit != null) {
            _wordLookupState.value = WordLookupUiState.Ready(
                definition = localHit,
                contextSentence = contextSentence,
                sourcePaperTitle = sourcePaperTitle
            )
        } else {
            _wordLookupState.value = WordLookupUiState.NotFound(
                word = clean,
                contextSentence = contextSentence,
                sourcePaperTitle = sourcePaperTitle
            )
        }
    }

    fun dismissWordLookup() {
        _wordLookupState.value = WordLookupUiState.Hidden
    }

    fun saveWordToVocabBook(definition: WordDefinition, sourcePaperTitle: String?) {
        viewModelScope.launch {
            val res = repository.saveOrUpdateVocabEntry(definition, sourcePaperTitle)
            _snackbarMessage.value = if (res.isSuccess) {
                "已将「${definition.word}」收入生词本"
            } else {
                "保存生词失败，请重试"
            }
        }
    }

    fun toggleVocabMastered(wordKey: String, mastered: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleVocabMastered(wordKey, mastered)
            if (res.isFailure) {
                _snackbarMessage.value = "更新单词状态失败"
            }
        }
    }

    fun deleteVocabEntry(wordKey: String) {
        viewModelScope.launch {
            val res = repository.deleteVocabEntry(wordKey)
            if (res.isFailure) {
                _snackbarMessage.value = "删除单词失败"
            }
        }
    }
}
