package com.example.data

import com.example.data.local.CetorDao
import com.example.data.local.ExamProgressEntity
import com.example.data.local.TrackAudioSourceEntity
import com.example.data.local.VocabEntryEntity
import com.example.data.local.WrongAnswerEntity
import com.example.model.AiWrongAnalysisResult
import com.example.model.AudioSourceType
import com.example.model.AudioTrack
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ListeningQuestion
import com.example.model.TrackAudioSource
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

    fun observeTrackAudioSources(): Flow<Map<String, TrackAudioSource>> =
        dao.observeAllAudioSources().map { list -> list.associate { it.trackId to it.toDomain() } }

    suspend fun bindTrackAudioSource(
        trackId: String,
        paperId: String,
        sourceUri: String,
        sourceType: AudioSourceType,
        displayName: String
    ): Result<Unit> = try {
        dao.upsertAudioSource(
            TrackAudioSourceEntity(
                trackId = trackId,
                paperId = paperId,
                sourceUri = sourceUri,
                sourceType = sourceType.name,
                displayName = displayName.ifBlank { "官方听力音频" },
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun bindTrackAudioSourcesBatch(sources: List<TrackAudioSource>): Result<Unit> = try {
        val now = System.currentTimeMillis()
        dao.upsertAudioSources(
            sources.map { src ->
                TrackAudioSourceEntity(
                    trackId = src.trackId,
                    paperId = src.paperId,
                    sourceUri = src.sourceUri,
                    sourceType = src.sourceType.name,
                    displayName = src.displayName.ifBlank { "官方听力音频" },
                    updatedAtMillis = now
                )
            }
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun clearTrackAudioSource(trackId: String): Result<Unit> = try {
        dao.deleteAudioSource(trackId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveExamProgress(
        paper: ExamPaper,
        track: AudioTrack,
        answersMap: Map<String, String>,
        lastQuestionIndex: Int,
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
            lastSectionTitle = track.sectionCode,
            lastTrackId = track.id,
            lastTrackTitle = "${track.sectionCode} · ${track.title}",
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
        track: AudioTrack,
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
            sectionTitle = "${track.sectionCode} · ${track.title}",
            trackId = track.id,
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
