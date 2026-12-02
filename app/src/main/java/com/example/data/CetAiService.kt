package com.example.data

import android.util.Log
import com.example.model.AiOverallDiagnosis
import com.example.model.AiWrongAnalysisResult
import com.example.model.ExamPaper
import com.example.model.ListeningQuestion
import com.example.model.ListeningSection
import com.example.model.WordDefinition
import com.example.model.WrongAnswerRecord
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CetAiService"
private const val AI_TIMEOUT_MS = 60_000L

class CetAiService {

    private val wrongAnalysisSchema = Schema.obj(
        properties = mapOf(
            "errorCategory" to Schema.string(
                description = "错因分类标签，如：同义替换未识别、细节漏听、原词干扰陷阱、逻辑转折忽略、连读弱读障碍"
            ),
            "analysisSummary" to Schema.string(
                description = "结合听力原文证据句，深入对比用户误选选项与正确答案的差异（120-260字中文）"
            ),
            "keyTrap" to Schema.string(
                description = "点明本题最核心的命题干扰陷阱（一句话总结）"
            ),
            "listeningTip" to Schema.string(
                description = "针对此类四六级听力题型的可落地提分技巧（一句话建议）"
            ),
            "keyWords" to Schema.array(
                items = Schema.string(),
                description = "本题涉及的2至4个核心英语考点词或短语"
            )
        )
    )

    private val dictionarySchema = Schema.obj(
        properties = mapOf(
            "word" to Schema.string(description = "单词原形或标准拼写"),
            "phonetic" to Schema.string(description = "国际音标，如 /səˈsteɪnəbl/"),
            "partOfSpeech" to Schema.string(description = "词性简写，如 n. / v. / adj."),
            "meaningZh" to Schema.string(description = "简明准确的中文释义，优先突出四六级听力语境义"),
            "examTag" to Schema.string(description = "考纲标签，如 CET-4 核心 / CET-6 高频 / 听力高频词"),
            "exampleEn" to Schema.string(description = "简短地道的四六级风格英文例句"),
            "exampleZh" to Schema.string(description = "英文例句对应的中文翻译"),
            "collocations" to Schema.array(
                items = Schema.string(),
                description = "2至3个高频英文固定搭配"
            )
        )
    )

    private val overallDiagnosisSchema = Schema.obj(
        properties = mapOf(
            "weakCategory" to Schema.string(description = "当前最突出的薄弱环节名称"),
            "summary" to Schema.string(description = "基于用户错题记录的整体听力水平诊断总结（100-180字中文）"),
            "focusAreas" to Schema.array(
                items = Schema.string(),
                description = "3条具体需要重点突破的听力能力点"
            ),
            "dailyPlan" to Schema.string(description = "适合四六级备考生的每日15分钟精听训练建议")
        )
    )

    private val wrongAnalysisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = wrongAnalysisSchema
            }
        )
    }

    private val dictionaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dictionarySchema
            }
        )
    }

    private val diagnosisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = overallDiagnosisSchema
            }
        )
    }

    suspend fun analyzeWrongAnswer(
        paper: ExamPaper,
        section: ListeningSection,
        question: ListeningQuestion,
        selectedOption: String
    ): Result<AiWrongAnalysisResult> {
        val optionsBlock = question.options.joinToString("\n") { opt ->
            "${opt.letter}. ${opt.textEn} (${opt.textZh})"
        }
        val transcriptBlock = section.transcript.joinToString("\n") { line ->
            "${line.speaker}: ${line.textEn}"
        }
        val prompt = """
            你是一位资深的大学英语四六级（CET-4/CET-6）听力辅导专家。请用精准、易懂的中文为考生做智能错题诊断：

            【试卷】${paper.title}（${paper.level.badgeText}）
            【题型】${section.title} - ${section.subtitle}
            【题号】第 ${question.number} 题
            【题干】${question.promptEn}（${question.promptZh}）
            【选项】
            $optionsBlock

            【考生误选】$selectedOption
            【正确答案】${question.correctOption}

            【听力原文】
            $transcriptBlock

            请指出考生为什么容易误选 $selectedOption，定位原文关键信息与正确选项 ${question.correctOption} 的同义替换关系，提炼干扰项陷阱，并给出可立即执行的听力技巧。
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                wrongAnalysisModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("AI 未返回分析结果，请重试"))
            val json = JSONObject(jsonText)
            val keyWordsArr = json.optJSONArray("keyWords")
            val keyWords = buildList {
                if (keyWordsArr != null) {
                    for (i in 0 until keyWordsArr.length()) {
                        val item = keyWordsArr.optString(i).trim()
                        if (item.isNotBlank()) add(item)
                    }
                }
            }
            Result.success(
                AiWrongAnalysisResult(
                    errorCategory = json.optString("errorCategory", "同义替换未识别"),
                    analysisSummary = json.optString("analysisSummary", question.officialExplanationZh),
                    keyTrap = json.optString("keyTrap", "注意原词复现与题干限定词的偏差。"),
                    listeningTip = json.optString("listeningTip", "听前划出选项动词和修饰词，听中重点关注转折与因果信号词。"),
                    keyWords = keyWords.ifEmpty { question.keyVocabulary }
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Wrong answer AI analysis timed out", e)
            Result.failure(Exception("AI 分析超时（60秒），请检查网络后重试"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Wrong answer AI analysis failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI 错题分析失败，请稍后重试"))
        }
    }

    suspend fun lookupWordInContext(
        word: String,
        contextSentence: String? = null
    ): Result<WordDefinition> {
        val cleanWord = CetDictionary.normalizeWord(word)
        if (cleanWord.isBlank()) {
            return Result.failure(IllegalArgumentException("无效的单词"))
        }
        val contextHint = if (!contextSentence.isNullOrBlank()) {
            "\n所在听力原句：$contextSentence"
        } else {
            ""
        }
        val prompt = """
            请作为大学英语四六级（CET-4/CET-6）词典助手，快速准确地解析以下英文单词：
            单词：$cleanWord$contextHint
            要求：返回准确音标、词性、贴合语境的简洁中文释义、四六级考纲标签、一条简短例句及中文翻译，以及2-3个高频搭配。
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                dictionaryModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("词典查询未返回结果"))
            val json = JSONObject(jsonText)
            val collocationsArr = json.optJSONArray("collocations")
            val collocations = buildList {
                if (collocationsArr != null) {
                    for (i in 0 until collocationsArr.length()) {
                        val item = collocationsArr.optString(i).trim()
                        if (item.isNotBlank()) add(item)
                    }
                }
            }
            Result.success(
                WordDefinition(
                    word = json.optString("word", cleanWord).ifBlank { cleanWord },
                    phonetic = json.optString("phonetic", ""),
                    partOfSpeech = json.optString("partOfSpeech", "n./v."),
                    meaningZh = json.optString("meaningZh", "暂无释义"),
                    examTag = json.optString("examTag", "CET 词汇"),
                    exampleEn = json.optString("exampleEn", ""),
                    exampleZh = json.optString("exampleZh", ""),
                    collocations = collocations,
                    fromAi = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI word lookup timed out", e)
            Result.failure(Exception("查词超时，请重试"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI word lookup failed", e)
            Result.failure(Exception(e.localizedMessage ?: "在线查词失败，请稍后重试"))
        }
    }

    suspend fun analyzeOverallWeakness(
        records: List<WrongAnswerRecord>
    ): Result<AiOverallDiagnosis> {
        if (records.isEmpty()) {
            return Result.failure(IllegalArgumentException("暂无错题记录可供诊断"))
        }
        val summaryLines = records.take(20).joinToString("\n") { rec ->
            "- [${rec.examLevel}] ${rec.paperTitle} · ${rec.sectionTitle} 第${rec.questionNumber}题：" +
                "误选${rec.selectedOption}（正解${rec.correctOption}），错因：${rec.errorCategory ?: "待分析"}，已掌握：${if (rec.mastered) "是" else "否"}"
        }
        val prompt = """
            请根据这位 CETor 考生的近期四六级听力错题记录，生成一份简洁、精准、有针对性的中文智能错题诊断报告：
            $summaryLines
            请总结最突出的薄弱题型/错因，提炼3个重点突破方向，并给出每日15分钟精听练习方案。
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                diagnosisModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: return Result.failure(IllegalStateException("AI 诊断未返回结果"))
            val json = JSONObject(jsonText)
            val focusArr = json.optJSONArray("focusAreas")
            val focusAreas = buildList {
                if (focusArr != null) {
                    for (i in 0 until focusArr.length()) {
                        val item = focusArr.optString(i).trim()
                        if (item.isNotBlank()) add(item)
                    }
                }
            }
            Result.success(
                AiOverallDiagnosis(
                    weakCategory = json.optString("weakCategory", "同义替换与细节捕捉"),
                    summary = json.optString("summary", "建议针对高频错题段落进行逐句精听与干扰项对比。"),
                    focusAreas = focusAreas.ifEmpty {
                        listOf("听前圈画选项动词差异", "强化转折词后信息定位", "跟读复述高频核心词")
                    },
                    dailyPlan = json.optString("dailyPlan", "每日精听1篇错题原文：盲听1遍 → 对照原文点词查义 → 1.2x速跟读复听。")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Overall diagnosis timed out", e)
            Result.failure(Exception("AI 综合诊断超时，请重试"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Overall diagnosis failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI 综合诊断失败，请稍后重试"))
        }
    }
}
