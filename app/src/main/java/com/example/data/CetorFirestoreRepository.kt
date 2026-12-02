package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiWrongAnalysisResult
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ListeningQuestion
import com.example.model.VocabEntry
import com.example.model.WordDefinition
import com.example.model.WrongAnswerRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CetorFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("请先使用 Google 账号登录")
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
        return cleaned.take(64).ifBlank { "item" }
    }

    // --- REALTIME SNAPSHOT OBSERVERS ---

    fun observeExamProgress(userId: String): Flow<List<ExamProgress>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/examProgress"
        emitAll(
            db.collection("users").document(userId).collection("examProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ExamProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWrongAnswers(userId: String): Flow<List<WrongAnswerRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/wrongAnswers"
        emitAll(
            db.collection("users").document(userId).collection("wrongAnswers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WrongAnswerRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeVocabBook(userId: String): Flow<List<VocabEntry>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/vocabBook"
        emitAll(
            db.collection("users").document(userId).collection("vocabBook")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VocabEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- EXAM PROGRESS MUTATIONS ---

    suspend fun saveExamProgress(
        paper: ExamPaper,
        answersMap: Map<String, String>,
        lastQuestionIndex: Int,
        lastSectionTitle: String,
        lastAudioPositionMs: Long
    ): Result<Unit> {
        val docId = sanitizeDocId(paper.id)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/examProgress/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("examProgress").document(docId)
            path = docRef.path

            val safeTotal = paper.totalQuestions.coerceIn(1, 100)
            val safeAnswers = answersMap
                .filterKeys { key -> paper.allQuestions.any { it.id == key } }
                .filterValues { it in setOf("A", "B", "C", "D") }
            val answeredCount = safeAnswers.size.coerceIn(0, safeTotal)
            val correctCount = paper.allQuestions.count { q ->
                safeAnswers[q.id] == q.correctOption
            }.coerceIn(0, answeredCount)
            val safeQuestionIndex = lastQuestionIndex.coerceIn(0, safeTotal - 1)
            val safeSectionTitle = lastSectionTitle.take(80).ifBlank { "Section A" }
            val safeAudioMs = lastAudioPositionMs.coerceIn(0L, 7_200_000L)
            val completed = answeredCount >= safeTotal

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "paperTitle" to paper.title.take(120),
                        "answeredCount" to answeredCount,
                        "correctCount" to correctCount,
                        "totalQuestions" to safeTotal,
                        "lastQuestionIndex" to safeQuestionIndex,
                        "lastSectionTitle" to safeSectionTitle,
                        "lastAudioPositionMs" to safeAudioMs,
                        "answersMap" to safeAnswers,
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "examLevel" to paper.level.code,
                        "paperTitle" to paper.title.take(120),
                        "answeredCount" to answeredCount,
                        "correctCount" to correctCount,
                        "totalQuestions" to safeTotal,
                        "lastQuestionIndex" to safeQuestionIndex,
                        "lastSectionTitle" to safeSectionTitle,
                        "lastAudioPositionMs" to safeAudioMs,
                        "answersMap" to safeAnswers,
                        "completed" to completed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetExamProgress(paperId: String): Result<Unit> {
        val docId = sanitizeDocId(paperId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/examProgress/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("examProgress").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- WRONG ANSWERS MUTATIONS ---

    suspend fun recordWrongAnswer(
        paper: ExamPaper,
        question: ListeningQuestion,
        selectedOption: String
    ): Result<Unit> {
        val recordId = sanitizeDocId("${paper.id}_${question.id}")
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wrongAnswers/$recordId"
        return try {
            val uid = requireUserId()
            require(selectedOption in setOf("A", "B", "C", "D")) { "Invalid option" }
            val docRef = db.collection("users").document(uid)
                .collection("wrongAnswers").document(recordId)
            path = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val prevCount = (existingSnap.getLong("attemptCount") ?: 1L).toInt()
                val nextCount = (prevCount + 1).coerceAtMost(999)
                docRef.update(
                    mapOf(
                        "selectedOption" to selectedOption,
                        "mastered" to false,
                        "attemptCount" to nextCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "paperId" to paper.id.take(64),
                        "paperTitle" to paper.title.take(120),
                        "examLevel" to paper.level.code,
                        "questionId" to question.id.take(64),
                        "questionNumber" to question.number.coerceIn(1, 100),
                        "sectionTitle" to question.sectionTitle.take(80),
                        "selectedOption" to selectedOption,
                        "correctOption" to question.correctOption,
                        "mastered" to false,
                        "attemptCount" to 1,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveWrongAnswerAiAnalysis(
        recordId: String,
        result: AiWrongAnalysisResult
    ): Result<Unit> {
        val docId = sanitizeDocId(recordId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wrongAnswers/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("wrongAnswers").document(docId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "errorCategory" to result.errorCategory.take(60),
                    "aiAnalysis" to result.analysisSummary.take(4000),
                    "aiKeyTrap" to result.keyTrap.take(600),
                    "aiListeningTip" to result.listeningTip.take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWrongAnswerMastered(recordId: String, mastered: Boolean): Result<Unit> {
        val docId = sanitizeDocId(recordId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wrongAnswers/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("wrongAnswers").document(docId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "mastered" to mastered,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWrongAnswer(recordId: String): Result<Unit> {
        val docId = sanitizeDocId(recordId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/wrongAnswers/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("wrongAnswers").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- VOCABULARY BOOK MUTATIONS ---

    suspend fun saveOrUpdateVocabEntry(
        definition: WordDefinition,
        sourcePaperTitle: String?
    ): Result<Unit> {
        val wordKey = sanitizeDocId(definition.word)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocabBook/$wordKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("vocabBook").document(wordKey)
            path = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val prevCount = (existingSnap.getLong("lookupCount") ?: 1L).toInt()
                val updatePayload = mapOf<String, Any?>(
                    "phonetic" to definition.phonetic.take(80),
                    "partOfSpeech" to definition.partOfSpeech.take(40),
                    "meaningZh" to definition.meaningZh.take(500).ifBlank { "暂无释义" },
                    "exampleEn" to definition.exampleEn.take(400).ifBlank { null },
                    "exampleZh" to definition.exampleZh.take(400).ifBlank { null },
                    "sourcePaperTitle" to sourcePaperTitle?.take(120)?.ifBlank { null },
                    "lookupCount" to (prevCount + 1).coerceAtMost(999),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                docRef.update(updatePayload as Map<String, Any>).await()
            } else {
                val createPayload = mapOf<String, Any?>(
                    "userId" to uid,
                    "word" to definition.word.trim().take(60),
                    "phonetic" to definition.phonetic.take(80),
                    "partOfSpeech" to definition.partOfSpeech.take(40),
                    "meaningZh" to definition.meaningZh.take(500).ifBlank { "暂无释义" },
                    "exampleEn" to definition.exampleEn.take(400).ifBlank { null },
                    "exampleZh" to definition.exampleZh.take(400).ifBlank { null },
                    "sourcePaperTitle" to sourcePaperTitle?.take(120)?.ifBlank { null },
                    "mastered" to false,
                    "lookupCount" to 1,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleVocabMastered(wordKey: String, mastered: Boolean): Result<Unit> {
        val docId = sanitizeDocId(wordKey)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocabBook/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("vocabBook").document(docId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "mastered" to mastered,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVocabEntry(wordKey: String): Result<Unit> {
        val docId = sanitizeDocId(wordKey)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vocabBook/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("vocabBook").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
