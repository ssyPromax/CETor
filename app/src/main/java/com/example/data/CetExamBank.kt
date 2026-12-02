package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.AudioSourceType
import com.example.model.AudioTrack
import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ExamSection
import com.example.model.ListeningQuestion
import com.example.model.QuestionOption
import com.example.model.SectionKind
import com.example.model.TrackAudioSource
import com.example.model.TranscriptLine
import org.json.JSONArray
import org.json.JSONObject

/**
 * Past 4 years (2022–2025) CET-4 & CET-6 listening exam repository.
 * Every exam paper is strictly structured into separate Section A / B / C,
 * and every section is divided into individual [AudioTrack] recordings.
 */
object CetExamBank {
    private const val TAG = "CetExamBank"
    private val ASSET_FILES = listOf(
        "exams/cet4_2024_2025.json",
        "exams/cet4_2022_2023.json",
        "exams/cet6_2024_2025.json",
        "exams/cet6_2022_2023.json"
    )

    @Volatile
    private var cachedPapers: List<ExamPaper> = emptyList()

    @Volatile
    private var cachedBundledAudio: Map<String, TrackAudioSource> = emptyMap()

    @Volatile
    private var isLoaded: Boolean = false

    fun ensureLoaded(context: Context) {
        if (isLoaded && cachedPapers.isNotEmpty()) return
        synchronized(this) {
            if (isLoaded && cachedPapers.isNotEmpty()) return
            val parsed = mutableListOf<ExamPaper>()
            val assets = context.applicationContext.assets
            for (assetPath in ASSET_FILES) {
                try {
                    val jsonText = assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    parsed += parsePapersJson(jsonText)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to load exam asset: $assetPath", e)
                }
            }
            cachedPapers = parsed.sortedWith(
                compareByDescending<ExamPaper> { it.year }
                    .thenByDescending { it.month }
                    .thenBy { it.level.ordinal }
                    .thenBy { it.setNumber }
            )
            val audioFiles = runCatching { assets.list("audio")?.toSet() ?: emptySet() }
                .getOrDefault(emptySet())
            val bundled = LinkedHashMap<String, TrackAudioSource>()
            for (paper in cachedPapers) {
                for (track in paper.allTracks) {
                    val fileName = "${track.id}.mp3"
                    if (fileName in audioFiles) {
                        bundled[track.id] = TrackAudioSource(
                            trackId = track.id,
                            paperId = paper.id,
                            sourceUri = "audio/$fileName",
                            sourceType = AudioSourceType.BUNDLED_ASSET,
                            displayName = "${track.title} · 内置离线音频"
                        )
                    }
                }
            }
            cachedBundledAudio = bundled
            isLoaded = true
        }
    }

    val allPapers: List<ExamPaper>
        get() = cachedPapers

    val bundledAudioSources: Map<String, TrackAudioSource>
        get() = cachedBundledAudio

    fun papersByLevel(level: ExamLevel): List<ExamPaper> =
        cachedPapers.filter { it.level == level }

    fun availableYears(level: ExamLevel): List<Int> =
        papersByLevel(level).map { it.year }.distinct().sortedDescending()

    fun getPaperById(paperId: String): ExamPaper? =
        cachedPapers.firstOrNull { it.id == paperId }

    fun findTrackContext(paperId: String, trackId: String): Pair<ExamPaper, AudioTrack>? {
        val paper = getPaperById(paperId) ?: return null
        val track = paper.findTrackById(trackId) ?: paper.allTracks.firstOrNull() ?: return null
        return paper to track
    }

    fun findQuestionContext(paperId: String, questionId: String): Triple<ExamPaper, AudioTrack, ListeningQuestion>? {
        val paper = getPaperById(paperId) ?: return null
        for (section in paper.sections) {
            for (track in section.tracks) {
                val question = track.questions.firstOrNull { it.id == questionId }
                if (question != null) {
                    return Triple(paper, track, question)
                }
            }
        }
        return null
    }

    private fun parsePapersJson(rawJson: String): List<ExamPaper> {
        val arr = JSONArray(rawJson)
        val result = ArrayList<ExamPaper>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result += parsePaper(obj)
        }
        return result
    }

    private fun parsePaper(obj: JSONObject): ExamPaper {
        val paperId = obj.getString("id")
        val sectionsArr = obj.getJSONArray("sections")
        val sections = ArrayList<ExamSection>(sectionsArr.length())
        for (i in 0 until sectionsArr.length()) {
            sections += parseSection(paperId, sectionsArr.getJSONObject(i))
        }
        return ExamPaper(
            id = paperId,
            level = ExamLevel.fromCode(obj.getString("level")),
            year = obj.getInt("year"),
            month = obj.getInt("month"),
            setNumber = obj.optInt("setNumber", 1),
            title = obj.getString("title"),
            subtitle = obj.getString("subtitle"),
            totalDurationMin = obj.optInt("totalDurationMin", 25),
            difficultyLabel = obj.optString("difficultyLabel", "标准真题"),
            topics = parseStringList(obj.optJSONArray("topics")),
            sections = sections
        )
    }

    private fun parseSection(paperId: String, obj: JSONObject): ExamSection {
        val sectionId = "${paperId}_${obj.getString("id")}"
        val sectionCode = obj.getString("code")
        val kind = SectionKind.fromCode(obj.getString("kind"))
        val tracksArr = obj.getJSONArray("tracks")
        val tracks = ArrayList<AudioTrack>(tracksArr.length())
        for (i in 0 until tracksArr.length()) {
            tracks += parseTrack(
                paperId = paperId,
                sectionId = sectionId,
                sectionCode = sectionCode,
                kind = kind,
                obj = tracksArr.getJSONObject(i)
            )
        }
        return ExamSection(
            id = sectionId,
            code = sectionCode,
            titleZh = obj.getString("titleZh"),
            kind = kind,
            instructionsEn = obj.optString("instructionsEn", ""),
            tracks = tracks
        )
    }

    private fun parseTrack(
        paperId: String,
        sectionId: String,
        sectionCode: String,
        kind: SectionKind,
        obj: JSONObject
    ): AudioTrack {
        val trackId = obj.getString("id")
        val trackTitle = obj.getString("title")

        val transcriptArr = obj.getJSONArray("transcript")
        val transcript = ArrayList<TranscriptLine>(transcriptArr.length())
        for (i in 0 until transcriptArr.length()) {
            val lineObj = transcriptArr.getJSONObject(i)
            val evidenceRaw = if (lineObj.isNull("evidenceForQuestionId")) {
                null
            } else {
                lineObj.optString("evidenceForQuestionId").takeIf { it.isNotBlank() }
            }
            transcript += TranscriptLine(
                id = "${trackId}_${lineObj.getString("id")}",
                speaker = lineObj.getString("speaker"),
                textEn = lineObj.getString("textEn"),
                textZh = lineObj.getString("textZh"),
                startMs = lineObj.getLong("startMs"),
                endMs = lineObj.getLong("endMs"),
                evidenceForQuestionId = evidenceRaw?.let { "${paperId}_$it" }
            )
        }

        val questionsArr = obj.getJSONArray("questions")
        val questions = ArrayList<ListeningQuestion>(questionsArr.length())
        for (i in 0 until questionsArr.length()) {
            val qObj = questionsArr.getJSONObject(i)
            val rawQId = qObj.getString("id")
            val optionsArr = qObj.getJSONArray("options")
            val options = ArrayList<QuestionOption>(optionsArr.length())
            for (j in 0 until optionsArr.length()) {
                val optObj = optionsArr.getJSONObject(j)
                options += QuestionOption(
                    letter = optObj.getString("letter"),
                    textEn = optObj.getString("textEn"),
                    textZh = optObj.getString("textZh")
                )
            }
            questions += ListeningQuestion(
                id = "${paperId}_$rawQId",
                number = qObj.getInt("number"),
                sectionId = sectionId,
                sectionCode = sectionCode,
                trackId = trackId,
                trackTitle = trackTitle,
                promptEn = qObj.getString("promptEn"),
                promptZh = qObj.getString("promptZh"),
                options = options,
                correctOption = qObj.getString("correctOption"),
                officialExplanationZh = qObj.getString("officialExplanationZh"),
                keyVocabulary = parseStringList(qObj.optJSONArray("keyVocabulary")),
                evidenceLineId = "${trackId}_${qObj.getString("evidenceLineId")}",
                audioStartMs = qObj.optLong("audioStartMs", 0L),
                audioEndMs = qObj.optLong("audioEndMs", 0L)
            )
        }

        return AudioTrack(
            id = trackId,
            paperId = paperId,
            sectionId = sectionId,
            sectionCode = sectionCode,
            trackNumber = obj.optInt("trackNumber", 1),
            title = trackTitle,
            topicTitle = obj.getString("topicTitle"),
            kind = kind,
            durationMs = obj.optLong("durationMs", 45_000L),
            questionsStartMs = obj.optLong("questionsStartMs", 0L),
            transcript = transcript,
            questions = questions
        )
    }

    private fun parseStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            list += arr.getString(i)
        }
        return list
    }
}
