package com.example.model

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
    LECTURE("讲座/讲话");

    companion object {
        fun fromCode(raw: String?): SectionKind =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PASSAGE
    }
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

data class QuestionOption(
    val letter: String,
    val textEn: String,
    val textZh: String
)

data class ListeningQuestion(
    val id: String,
    val number: Int,
    val sectionId: String,
    val sectionCode: String,
    val trackId: String,
    val trackTitle: String,
    val promptEn: String,
    val promptZh: String,
    val options: List<QuestionOption>,
    val correctOption: String,
    val officialExplanationZh: String,
    val keyVocabulary: List<String>,
    val evidenceLineId: String,
    val audioStartMs: Long = 0L,
    val audioEndMs: Long = 0L
)

/**
 * A single, independent listening recording inside a section
 * (e.g., News Report 1, Conversation 2, Passage 3, Recording 1).
 */
data class AudioTrack(
    val id: String,
    val paperId: String,
    val sectionId: String,
    val sectionCode: String,
    val trackNumber: Int,
    val title: String,
    val topicTitle: String,
    val kind: SectionKind,
    val durationMs: Long,
    val questionsStartMs: Long = 0L,
    val transcript: List<TranscriptLine>,
    val questions: List<ListeningQuestion>
) {
    val questionRangeLabel: String
        get() {
            val first = questions.firstOrNull()?.number ?: return ""
            val last = questions.lastOrNull()?.number ?: first
            return if (first == last) "Q$first" else "Q$first - Q$last"
        }
}

/**
 * One distinct exam section: Section A, Section B, or Section C.
 * Each section contains multiple separated [AudioTrack] recordings.
 */
data class ExamSection(
    val id: String,
    val code: String,
    val titleZh: String,
    val kind: SectionKind,
    val instructionsEn: String,
    val tracks: List<AudioTrack>
) {
    val allQuestions: List<ListeningQuestion>
        get() = tracks.flatMap { it.questions }

    val displayTitle: String
        get() = "$code · $titleZh"
}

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
    val sections: List<ExamSection>
) {
    val allTracks: List<AudioTrack>
        get() = sections.flatMap { it.tracks }

    val allQuestions: List<ListeningQuestion>
        get() = allTracks.flatMap { it.questions }

    val totalQuestions: Int
        get() = allQuestions.size

    fun findTrackById(trackId: String): AudioTrack? =
        allTracks.firstOrNull { it.id == trackId }

    fun findSectionById(sectionId: String): ExamSection? =
        sections.firstOrNull { it.id == sectionId }

    fun findTrackForQuestion(questionId: String): AudioTrack? =
        allTracks.firstOrNull { track -> track.questions.any { it.id == questionId } }
}

// --- OFFICIAL AUDIO BINDING MODEL ---

enum class AudioSourceType {
    BUNDLED_ASSET,
    LOCAL_URI,
    REMOTE_URL
}

data class TrackAudioSource(
    val trackId: String,
    val paperId: String,
    val sourceUri: String,
    val sourceType: AudioSourceType,
    val displayName: String,
    val updatedAtMillis: Long = 0L
)

// --- LOCAL PERSISTED DOMAIN MODELS ---

data class ExamProgress(
    val id: String = "",
    val examLevel: String = "CET4",
    val paperTitle: String = "",
    val answeredCount: Int = 0,
    val correctCount: Int = 0,
    val totalQuestions: Int = 1,
    val lastQuestionIndex: Int = 0,
    val lastSectionTitle: String = "",
    val lastTrackId: String = "",
    val lastTrackTitle: String = "",
    val lastAudioPositionMs: Long = 0L,
    val answersMap: Map<String, String> = emptyMap(),
    val completed: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val completionFraction: Float
        get() = if (totalQuestions <= 0) 0f else (answeredCount.toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f)

    val completionPercent: Int
        get() = (completionFraction * 100f).toInt()

    val accuracyPercent: Int
        get() = if (answeredCount <= 0) 0 else ((correctCount.toFloat() / answeredCount.toFloat()) * 100f).toInt()
}

data class WrongAnswerRecord(
    val id: String = "",
    val paperId: String = "",
    val paperTitle: String = "",
    val examLevel: String = "CET4",
    val questionId: String = "",
    val questionNumber: Int = 1,
    val sectionTitle: String = "",
    val trackId: String = "",
    val selectedOption: String = "A",
    val correctOption: String = "A",
    val errorCategory: String? = null,
    val aiAnalysis: String? = null,
    val aiKeyTrap: String? = null,
    val aiListeningTip: String? = null,
    val mastered: Boolean = false,
    val attemptCount: Int = 1,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class VocabEntry(
    val id: String = "",
    val word: String = "",
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val meaningZh: String = "",
    val exampleEn: String? = null,
    val exampleZh: String? = null,
    val sourcePaperTitle: String? = null,
    val mastered: Boolean = false,
    val lookupCount: Int = 1,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class WordDefinition(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaningZh: String,
    val examTag: String,
    val exampleEn: String = "",
    val exampleZh: String = "",
    val collocations: List<String> = emptyList(),
    val matchedFrom: String? = null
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
