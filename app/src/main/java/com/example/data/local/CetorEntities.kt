package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ExamProgress
import com.example.model.VocabEntry
import com.example.model.WrongAnswerRecord
import org.json.JSONObject

@Entity(tableName = "exam_progress")
data class ExamProgressEntity(
    @PrimaryKey val paperId: String,
    val examLevel: String,
    val paperTitle: String,
    val answeredCount: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val lastQuestionIndex: Int,
    val lastSectionTitle: String,
    val lastAudioPositionMs: Long,
    val answersJson: String,
    val completed: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): ExamProgress {
        val parsedMap = mutableMapOf<String, String>()
        try {
            val obj = JSONObject(answersJson)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                parsedMap[k] = obj.optString(k)
            }
        } catch (_: Exception) {
        }
        return ExamProgress(
            id = paperId,
            examLevel = examLevel,
            paperTitle = paperTitle,
            answeredCount = answeredCount,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            lastQuestionIndex = lastQuestionIndex,
            lastSectionTitle = lastSectionTitle,
            lastAudioPositionMs = lastAudioPositionMs,
            answersMap = parsedMap,
            completed = completed,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
    }

    companion object {
        fun encodeAnswersMap(map: Map<String, String>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            return obj.toString()
        }
    }
}

@Entity(tableName = "wrong_answers")
data class WrongAnswerEntity(
    @PrimaryKey val recordId: String,
    val paperId: String,
    val paperTitle: String,
    val examLevel: String,
    val questionId: String,
    val questionNumber: Int,
    val sectionTitle: String,
    val selectedOption: String,
    val correctOption: String,
    val errorCategory: String?,
    val aiAnalysis: String?,
    val aiKeyTrap: String?,
    val aiListeningTip: String?,
    val mastered: Boolean,
    val attemptCount: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): WrongAnswerRecord = WrongAnswerRecord(
        id = recordId,
        paperId = paperId,
        paperTitle = paperTitle,
        examLevel = examLevel,
        questionId = questionId,
        questionNumber = questionNumber,
        sectionTitle = sectionTitle,
        selectedOption = selectedOption,
        correctOption = correctOption,
        errorCategory = errorCategory,
        aiAnalysis = aiAnalysis,
        aiKeyTrap = aiKeyTrap,
        aiListeningTip = aiListeningTip,
        mastered = mastered,
        attemptCount = attemptCount,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "vocab_book")
data class VocabEntryEntity(
    @PrimaryKey val wordKey: String,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaningZh: String,
    val exampleEn: String?,
    val exampleZh: String?,
    val sourcePaperTitle: String?,
    val mastered: Boolean,
    val lookupCount: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): VocabEntry = VocabEntry(
        id = wordKey,
        word = word,
        phonetic = phonetic,
        partOfSpeech = partOfSpeech,
        meaningZh = meaningZh,
        exampleEn = exampleEn,
        exampleZh = exampleZh,
        sourcePaperTitle = sourcePaperTitle,
        mastered = mastered,
        lookupCount = lookupCount,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}
