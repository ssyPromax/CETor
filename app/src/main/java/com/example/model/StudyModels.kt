package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ExamLevel(val code: String, val labelZh: String, val badgeText: String) {
    CET4("CET4", "英语四级", "CET-4"),
    CET6("CET6", "英语六级", "CET-6");

    companion object {
        fun fromCode(raw: String?): ExamLevel =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: CET4
    }
}

enum class SectionKind(val labelZh: String) {
    NEWS_REPORT("新闻报道"),
    LONG_CONVERSATION("长对话"),
    PASSAGE("听力篇章"),
    LECTURE("讲座/讲话")
}

data class TranscriptLine(
    val id: String,
    val speaker: String,
    val textEn: String,
    val textZh: String,
    val startMs: Long,
    val endMs: Long,
    val evidenceForQuestionId: String? = null
)

data class ListeningQuestion(
    val id: String,
    val number: Int,
    val sectionId: String,
    val sectionTitle: String,
    val promptEn: String,
    val promptZh: String,
    val options: List<QuestionOption>,
    val correctOption: String,
    val officialExplanationZh: String,
    val keyVocabulary: List<String>,
    val evidenceLineId: String
)

data class QuestionOption(
    val letter: String,
    val textEn: String,
    val textZh: String
)

data class ListeningSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val kind: SectionKind,
    val instructionsEn: String,
    val durationMs: Long,
    val transcript: List<TranscriptLine>,
    val questions: List<ListeningQuestion>
)

data class ExamPaper(
    val id: String,
    val level: ExamLevel,
    val year: Int,
    val month: Int,
    val setNumber: Int,
    val title: String,
    val subtitle: String,
    val totalDurationMin: Int,
    val difficultyLabel: String,
    val topics: List<String>,
    val sections: List<ListeningSection>
) {
    val allQuestions: List<ListeningQuestion>
        get() = sections.flatMap { it.questions }

    val totalQuestions: Int
        get() = allQuestions.size

    fun findSectionForQuestion(questionId: String): ListeningSection? =
        sections.firstOrNull { sec -> sec.questions.any { it.id == questionId } }
}

// --- FIRESTORE PERSISTED MODELS ---

@Keep
@IgnoreExtraProperties
data class ExamProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examLevel: String = "CET4",
    val paperTitle: String = "",
    val answeredCount: Int = 0,
    val correctCount: Int = 0,
    val totalQuestions: Int = 1,
    val lastQuestionIndex: Int = 0,
    val lastSectionTitle: String = "",
    val lastAudioPositionMs: Long = 0L,
    val answersMap: Map<String, String> = emptyMap(),
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val completionFraction: Float
        get() = if (totalQuestions <= 0) 0f else (answeredCount.toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f)

    val completionPercent: Int
        get() = (completionFraction * 100f).toInt()

    val accuracyPercent: Int
        get() = if (answeredCount <= 0) 0 else ((correctCount.toFloat() / answeredCount.toFloat()) * 100f).toInt()
}

@Keep
@IgnoreExtraProperties
data class WrongAnswerRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val paperId: String = "",
    val paperTitle: String = "",
    val examLevel: String = "CET4",
    val questionId: String = "",
    val questionNumber: Int = 1,
    val sectionTitle: String = "",
    val selectedOption: String = "A",
    val correctOption: String = "A",
    val errorCategory: String? = null,
    val aiAnalysis: String? = null,
    val aiKeyTrap: String? = null,
    val aiListeningTip: String? = null,
    val mastered: Boolean = false,
    val attemptCount: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VocabEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val word: String = "",
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val meaningZh: String = "",
    val exampleEn: String? = null,
    val exampleZh: String? = null,
    val sourcePaperTitle: String? = null,
    val mastered: Boolean = false,
    val lookupCount: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class WordDefinition(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaningZh: String,
    val examTag: String,
    val exampleEn: String,
    val exampleZh: String,
    val collocations: List<String> = emptyList(),
    val fromAi: Boolean = false
)

data class AiWrongAnalysisResult(
    val errorCategory: String,
    val analysisSummary: String,
    val keyTrap: String,
    val listeningTip: String,
    val keyWords: List<String> = emptyList()
)

data class AiOverallDiagnosis(
    val weakCategory: String,
    val summary: String,
    val focusAreas: List<String>,
    val dailyPlan: String
)
