package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CetAiService
import com.example.data.CetDictionary
import com.example.data.CetExamBank
import com.example.data.CetorFirestoreRepository
import com.example.model.AiOverallDiagnosis
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ListeningQuestion
import com.example.model.ListeningSection
import com.example.model.VocabEntry
import com.example.model.WordDefinition
import com.example.model.WrongAnswerRecord
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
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
    data class Loading(val word: String, val contextSentence: String?) : WordLookupUiState
    data class Ready(
        val definition: WordDefinition,
        val contextSentence: String?,
        val sourcePaperTitle: String?,
        val isEnhancingWithAi: Boolean = false
    ) : WordLookupUiState
    data class Error(
        val word: String,
        val message: String,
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
    private val repository: CetorFirestoreRepository,
    private val aiService: CetAiService,
    private val currentUserId: String
) : ViewModel() {

    val examProgressState: StateFlow<UiState<Map<String, ExamProgress>>> =
        repository.observeExamProgress(currentUserId)
            .map<List<ExamProgress>, UiState<Map<String, ExamProgress>>> { list ->
                UiState.Success(list.associateBy { it.id })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing exam progress", rootError)
                emit(UiState.Error(rootError.message ?: "无法加载真题进度"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val wrongAnswersState: StateFlow<UiState<List<WrongAnswerRecord>>> =
        repository.observeWrongAnswers(currentUserId)
            .map<List<WrongAnswerRecord>, UiState<List<WrongAnswerRecord>>> { list ->
                val sorted = list.sortedByDescending {
                    it.updatedAt ?: it.createdAt ?: Timestamp(0, 0)
                }
                UiState.Success(sorted)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing wrong answers", rootError)
                emit(UiState.Error(rootError.message ?: "无法加载错题记录"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val vocabBookState: StateFlow<UiState<List<VocabEntry>>> =
        repository.observeVocabBook(currentUserId)
            .map<List<VocabEntry>, UiState<List<VocabEntry>>> { list ->
                val sorted = list.sortedByDescending {
                    it.updatedAt ?: it.createdAt ?: Timestamp(0, 0)
                }
                UiState.Success(sorted)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing vocab book", rootError)
                emit(UiState.Error(rootError.message ?: "无法加载生词本"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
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

    fun submitAnswer(
        paper: ExamPaper,
        section: ListeningSection,
        question: ListeningQuestion,
        selectedOption: String,
        updatedAnswersMap: Map<String, String>,
        questionIndex: Int,
        audioPositionMs: Long
    ) {
        viewModelScope.launch {
            val saveRes = repository.saveExamProgress(
                paper = paper,
                answersMap = updatedAnswersMap,
                lastQuestionIndex = questionIndex,
                lastSectionTitle = section.title,
                lastAudioPositionMs = audioPositionMs
            )
            if (saveRes.isFailure) {
                _snackbarMessage.value = "进度保存失败，请检查网络连接"
            }

            if (selectedOption != question.correctOption) {
                val wrongRes = repository.recordWrongAnswer(
                    paper = paper,
                    question = question,
                    selectedOption = selectedOption
                )
                if (wrongRes.isFailure) {
                    _snackbarMessage.value = "错题同步失败，请稍后重试"
                }
            }
        }
    }

    fun saveResumeCursor(
        paper: ExamPaper,
        answersMap: Map<String, String>,
        questionIndex: Int,
        sectionTitle: String,
        audioPositionMs: Long
    ) {
        viewModelScope.launch {
            repository.saveExamProgress(
                paper = paper,
                answersMap = answersMap,
                lastQuestionIndex = questionIndex,
                lastSectionTitle = sectionTitle,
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

    fun analyzeWrongAnswer(
        paper: ExamPaper,
        section: ListeningSection,
        question: ListeningQuestion,
        selectedOption: String
    ) {
        val recordId = "${paper.id}_${question.id}".lowercase()
        if (_analyzingRecordIds.value.contains(recordId)) return

        viewModelScope.launch {
            _analyzingRecordIds.update { it + recordId }
            try {
                // Ensure record exists before attaching AI analysis
                repository.recordWrongAnswer(paper, question, selectedOption)

                val aiResult = aiService.analyzeWrongAnswer(
                    paper = paper,
                    section = section,
                    question = question,
                    selectedOption = selectedOption
                )
                aiResult.fold(
                    onSuccess = { analysis ->
                        val persistRes = repository.saveWrongAnswerAiAnalysis(recordId, analysis)
                        if (persistRes.isFailure) {
                            _snackbarMessage.value = "AI 分析完成，但写入云端失败"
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
        val (paper, section, question) = context
        val recordId = record.id.ifBlank { "${record.paperId}_${record.questionId}".lowercase() }
        if (_analyzingRecordIds.value.contains(recordId)) return

        viewModelScope.launch {
            _analyzingRecordIds.update { it + recordId }
            try {
                val aiResult = aiService.analyzeWrongAnswer(
                    paper = paper,
                    section = section,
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

    // --- TAP-TO-LOOKUP DICTIONARY ---

    fun lookupWord(
        rawWord: String,
        contextSentence: String? = null,
        sourcePaperTitle: String? = null
    ) {
        val clean = CetDictionary.normalizeWord(rawWord)
        if (clean.length < 2) return

        val localHit = CetDictionary.lookupLocal(clean)
        if (localHit != null) {
            _wordLookupState.value = WordLookupUiState.Ready(
                definition = localHit,
                contextSentence = contextSentence,
                sourcePaperTitle = sourcePaperTitle,
                isEnhancingWithAi = false
            )
            return
        }

        // Fallback to Firebase AI Logic instant contextual dictionary
        viewModelScope.launch {
            _wordLookupState.value = WordLookupUiState.Loading(clean, contextSentence)
            val result = aiService.lookupWordInContext(clean, contextSentence)
            result.fold(
                onSuccess = { def ->
                    _wordLookupState.value = WordLookupUiState.Ready(
                        definition = def,
                        contextSentence = contextSentence,
                        sourcePaperTitle = sourcePaperTitle,
                        isEnhancingWithAi = false
                    )
                },
                onFailure = { err ->
                    _wordLookupState.value = WordLookupUiState.Error(
                        word = clean,
                        message = err.message ?: "暂未查询到该词释义",
                        contextSentence = contextSentence,
                        sourcePaperTitle = sourcePaperTitle
                    )
                }
            )
        }
    }

    fun enhanceCurrentWordWithAi() {
        val current = _wordLookupState.value as? WordLookupUiState.Ready ?: return
        if (current.isEnhancingWithAi) return
        viewModelScope.launch {
            _wordLookupState.value = current.copy(isEnhancingWithAi = true)
            val result = aiService.lookupWordInContext(
                word = current.definition.word,
                contextSentence = current.contextSentence
            )
            result.fold(
                onSuccess = { enhanced ->
                    _wordLookupState.value = WordLookupUiState.Ready(
                        definition = enhanced,
                        contextSentence = current.contextSentence,
                        sourcePaperTitle = current.sourcePaperTitle,
                        isEnhancingWithAi = false
                    )
                },
                onFailure = { err ->
                    _wordLookupState.value = current.copy(isEnhancingWithAi = false)
                    _snackbarMessage.value = err.message ?: "AI 语境精讲失败"
                }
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
