package com.example.data

import com.example.data.local.CetorDao
import com.example.data.local.ExamProgressEntity
import com.example.data.local.VocabEntryEntity
import com.example.data.local.WrongAnswerEntity
import com.example.model.AiWrongAnalysisResult
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ListeningQuestion
import com.example.model.VocabEntry
import com.example.model.WordDefinition
import com.example.model.WrongAnswerRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CetorLocalRepository(private val dao: CetorDao) {

    private fun sanitizeKey(raw: String): String {
        val cleaned = raw.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
        return cleaned.take(64).ifBlank { "item" }
    }

    fun observeExamProgress(): Flow<List<ExamProgress>> =
        dao.observeAllProgress().map { list -> list.map { it.toDomain() } }

    fun observeWrongAnswers(): Flow<List<WrongAnswerRecord>> =
        dao.observeAllWrongAnswers().map { list -> list.map { it.toDomain() } }

    fun observeVocabBook(): Flow<List<VocabEntry>> =
        dao.observeAllVocab().map { list -> list.map { it.toDomain() } }

    suspend fun saveExamProgress(
        paper: ExamPaper,
        answersMap: Map<String, String>,
        lastQuestionIndex: Int,
        lastSectionTitle: String,
        lastAudioPositionMs: Long
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val key = sanitizeKey(paper.id)
        val existing = dao.getProgressByPaperId(key)

        val safeTotal = paper.totalQuestions.coerceIn(1, 100)
        val safeAnswers = answersMap
            .filterKeys { qId -> paper.allQuestions.any { it.id == qId } }
            .filterValues { it in setOf("A", "B", "C", "D") }
        val answeredCount = safeAnswers.size.coerceIn(0, safeTotal)
        val correctCount = paper.allQuestions.count { q ->
            safeAnswers[q.id] == q.correctOption
        }.coerceIn(0, answeredCount)

        val entity = ExamProgressEntity(
            paperId = key,
            examLevel = paper.level.code,
            paperTitle = paper.title,
            answeredCount = answeredCount,
            correctCount = correctCount,
            totalQuestions = safeTotal,
            lastQuestionIndex = lastQuestionIndex.coerceIn(0, safeTotal - 1),
            lastSectionTitle = lastSectionTitle.ifBlank { "Section A" },
            lastAudioPositionMs = lastAudioPositionMs.coerceAtLeast(0L),
            answersJson = ExamProgressEntity.encodeAnswersMap(safeAnswers),
            completed = answeredCount >= safeTotal,
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now
        )
        dao.upsertProgress(entity)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun resetExamProgress(paperId: String): Result<Unit> = try {
        dao.deleteProgressByPaperId(sanitizeKey(paperId))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun recordWrongAnswer(
        paper: ExamPaper,
        question: ListeningQuestion,
        selectedOption: String
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val recordId = sanitizeKey("${paper.id}_${question.id}")
        val existing = dao.getWrongAnswerById(recordId)
        val entity = WrongAnswerEntity(
            recordId = recordId,
            paperId = paper.id,
            paperTitle = paper.title,
            examLevel = paper.level.code,
            questionId = question.id,
            questionNumber = question.number,
            sectionTitle = question.sectionTitle,
            selectedOption = selectedOption,
            correctOption = question.correctOption,
            errorCategory = existing?.errorCategory,
            aiAnalysis = existing?.aiAnalysis,
            aiKeyTrap = existing?.aiKeyTrap,
            aiListeningTip = existing?.aiListeningTip,
            mastered = false,
            attemptCount = ((existing?.attemptCount ?: 0) + 1).coerceAtMost(999),
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now
        )
        dao.upsertWrongAnswer(entity)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveWrongAnswerAiAnalysis(
        recordId: String,
        result: AiWrongAnalysisResult
    ): Result<Unit> = try {
        dao.updateWrongAnswerAiAnalysis(
            recordId = sanitizeKey(recordId),
            errorCategory = result.errorCategory,
            aiAnalysis = result.analysisSummary,
            aiKeyTrap = result.keyTrap,
            aiListeningTip = result.listeningTip,
            updatedAt = System.currentTimeMillis()
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleWrongAnswerMastered(recordId: String, mastered: Boolean): Result<Unit> = try {
        dao.updateWrongAnswerMastered(
            recordId = sanitizeKey(recordId),
            mastered = mastered,
            updatedAt = System.currentTimeMillis()
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteWrongAnswer(recordId: String): Result<Unit> = try {
        dao.deleteWrongAnswerById(sanitizeKey(recordId))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveOrUpdateVocabEntry(
        definition: WordDefinition,
        sourcePaperTitle: String?
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val key = sanitizeKey(definition.word)
        val existing = dao.getVocabByKey(key)
        val entity = VocabEntryEntity(
            wordKey = key,
            word = definition.word.trim(),
            phonetic = definition.phonetic,
            partOfSpeech = definition.partOfSpeech,
            meaningZh = definition.meaningZh.ifBlank { "暂无释义" },
            exampleEn = definition.exampleEn.ifBlank { existing?.exampleEn },
            exampleZh = definition.exampleZh.ifBlank { existing?.exampleZh },
            sourcePaperTitle = sourcePaperTitle?.ifBlank { null } ?: existing?.sourcePaperTitle,
            mastered = existing?.mastered ?: false,
            lookupCount = ((existing?.lookupCount ?: 0) + 1).coerceAtMost(999),
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now
        )
        dao.upsertVocab(entity)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleVocabMastered(wordKey: String, mastered: Boolean): Result<Unit> = try {
        dao.updateVocabMastered(
            wordKey = sanitizeKey(wordKey),
            mastered = mastered,
            updatedAt = System.currentTimeMillis()
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteVocabEntry(wordKey: String): Result<Unit> = try {
        dao.deleteVocabByKey(sanitizeKey(wordKey))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
