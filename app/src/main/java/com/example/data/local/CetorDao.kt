package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CetorDao {
    // --- Exam Progress ---
    @Query("SELECT * FROM exam_progress ORDER BY updatedAtMillis DESC")
    fun observeAllProgress(): Flow<List<ExamProgressEntity>>

    @Query("SELECT * FROM exam_progress WHERE paperId = :paperId LIMIT 1")
    suspend fun getProgressByPaperId(paperId: String): ExamProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: ExamProgressEntity)

    @Query("DELETE FROM exam_progress WHERE paperId = :paperId")
    suspend fun deleteProgressByPaperId(paperId: String)

    // --- Wrong Answers ---
    @Query("SELECT * FROM wrong_answers ORDER BY updatedAtMillis DESC")
    fun observeAllWrongAnswers(): Flow<List<WrongAnswerEntity>>

    @Query("SELECT * FROM wrong_answers WHERE recordId = :recordId LIMIT 1")
    suspend fun getWrongAnswerById(recordId: String): WrongAnswerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWrongAnswer(entity: WrongAnswerEntity)

    @Query(
        "UPDATE wrong_answers SET errorCategory = :errorCategory, aiAnalysis = :aiAnalysis, " +
            "aiKeyTrap = :aiKeyTrap, aiListeningTip = :aiListeningTip, updatedAtMillis = :updatedAt " +
            "WHERE recordId = :recordId"
    )
    suspend fun updateWrongAnswerAiAnalysis(
        recordId: String,
        errorCategory: String,
        aiAnalysis: String,
        aiKeyTrap: String,
        aiListeningTip: String,
        updatedAt: Long
    )

    @Query("UPDATE wrong_answers SET mastered = :mastered, updatedAtMillis = :updatedAt WHERE recordId = :recordId")
    suspend fun updateWrongAnswerMastered(recordId: String, mastered: Boolean, updatedAt: Long)

    @Query("DELETE FROM wrong_answers WHERE recordId = :recordId")
    suspend fun deleteWrongAnswerById(recordId: String)

    // --- Vocabulary Book ---
    @Query("SELECT * FROM vocab_book ORDER BY updatedAtMillis DESC")
    fun observeAllVocab(): Flow<List<VocabEntryEntity>>

    @Query("SELECT * FROM vocab_book WHERE wordKey = :wordKey LIMIT 1")
    suspend fun getVocabByKey(wordKey: String): VocabEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocab(entity: VocabEntryEntity)

    @Query("UPDATE vocab_book SET mastered = :mastered, updatedAtMillis = :updatedAt WHERE wordKey = :wordKey")
    suspend fun updateVocabMastered(wordKey: String, mastered: Boolean, updatedAt: Long)

    @Query("DELETE FROM vocab_book WHERE wordKey = :wordKey")
    suspend fun deleteVocabByKey(wordKey: String)

    // --- Official Track Audio Sources ---
    @Query("SELECT * FROM track_audio_sources ORDER BY updatedAtMillis DESC")
    fun observeAllAudioSources(): Flow<List<TrackAudioSourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioSource(entity: TrackAudioSourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioSources(entities: List<TrackAudioSourceEntity>)

    @Query("DELETE FROM track_audio_sources WHERE trackId = :trackId")
    suspend fun deleteAudioSource(trackId: String)
}
