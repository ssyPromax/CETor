package com.example.data

import android.util.Log
import com.example.model.AiOverallDiagnosis
import com.example.model.AiWrongAnalysisResult
import com.example.model.AudioTrack
import com.example.model.ExamPaper
import com.example.model.ListeningQuestion
import com.example.model.WrongAnswerRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "CetAiService"
private const val AI_TIMEOUT_MS = 60_000L
private const val DEEPSEEK_ENDPOINT = "https://api.deepseek.com/chat/completions"

/**
 * DeepSeek-powered intelligent wrong-answer analysis & overall weakness diagnosis.
 * Users supply their own DeepSeek API key on the home screen.
 * Note: Word lookup is 100% offline via [CetDictionary] and does not use AI.
 */
class CetAiService(
    private val apiKeyProvider: () -> String = { "" },
    private val modelProvider: () -> String = { AppPreferences.DEFAULT_DEEPSEEK_MODEL }
) {

    suspend fun testConnection(apiKey: String, model: String = AppPreferences.DEFAULT_DEEPSEEK_MODEL): Result<String> {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return Result.failure(IllegalArgumentException("请输入 DeepSeek API Key"))
        }
        return try {
            val content = withTimeout(20_000L) {
                callDeepSeekJson(
                    apiKey = cleanKey,
                    model = model.trim().ifBlank { AppPreferences.DEFAULT_DEEPSEEK_MODEL },
                    systemPrompt = "You are a connectivity checker. Reply strictly with JSON: {\"status\":\"ok\"}.",
                    userPrompt = "ping",
                    maxTokens = 32
                )
            }
            if (content.isNotBlank()) {
                Result.success("DeepSeek API 连接成功（$model）")
            } else {
                Result.failure(IllegalStateException("DeepSeek 未返回内容"))
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("连接超时，请检查网络后重试"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "连接失败，请检查 API Key 与网络"))
        }
    }

    suspend fun analyzeWrongAnswer(
        paper: ExamPaper,
        track: AudioTrack,
        question: ListeningQuestion,
        selectedOption: String
    ): Result<AiWrongAnalysisResult> {
        val apiKey = apiKeyProvider().trim()
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("请先在首页输入 DeepSeek API Key 以开启 AI 错题剖析"))
        }
        val model = modelProvider().trim().ifBlank { AppPreferences.DEFAULT_DEEPSEEK_MODEL }

        val optionsBlock = question.options.joinToString("\n") { opt ->
            "${opt.letter}. ${opt.textEn} (${opt.textZh})"
        }
        val transcriptBlock = track.transcript.joinToString("\n") { line ->
            "${line.speaker}: ${line.textEn}"
        }
        val systemPrompt = """
            你是一位资深的大学英语四六级（CET-4/CET-6）听力辅导专家。
            请严格仅输出一个合法 JSON 对象（不要输出 Markdown 代码块或任何多余文字），包含以下字段：
            {
              "errorCategory": "错因分类标签，如：同义替换未识别、细节漏听、原词干扰陷阱、逻辑转折忽略",
              "analysisSummary": "结合听力原文证据句，深入对比用户误选选项与正确答案的差异（120-260字中文）",
              "keyTrap": "点明本题最核心的命题干扰陷阱（一句话总结）",
              "listeningTip": "针对此类四六级听力题型的可落地提分技巧（一句话建议）",
              "keyWords": ["核心考点词1", "核心考点词2", "核心考点词3"]
            }
        """.trimIndent()

        val userPrompt = """
            请用精准、易懂的中文为考生做智能错题诊断：

            【试卷】${paper.title}（${paper.level.badgeText}）
            【板块与音频】${track.sectionCode} · ${track.title}（${track.topicTitle}）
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
            val rawContent = withTimeout(AI_TIMEOUT_MS) {
                callDeepSeekJson(
                    apiKey = apiKey,
                    model = model,
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    maxTokens = 700
                )
            }
            val json = parseJsonObject(rawContent)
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
            Result.failure(Exception("DeepSeek 分析超时（60秒），请检查网络后重试"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Wrong answer AI analysis failed", e)
            Result.failure(Exception(e.message ?: "DeepSeek 错题分析失败，请稍后重试"))
        }
    }

    suspend fun analyzeOverallWeakness(
        records: List<WrongAnswerRecord>
    ): Result<AiOverallDiagnosis> {
        val apiKey = apiKeyProvider().trim()
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("请先在首页输入 DeepSeek API Key 以开启 AI 综合诊断"))
        }
        if (records.isEmpty()) {
            return Result.failure(IllegalArgumentException("暂无错题记录可供诊断"))
        }
        val model = modelProvider().trim().ifBlank { AppPreferences.DEFAULT_DEEPSEEK_MODEL }

        val summaryLines = records.take(20).joinToString("\n") { rec ->
            "- [${rec.examLevel}] ${rec.paperTitle} · ${rec.sectionTitle} 第${rec.questionNumber}题：" +
                "误选${rec.selectedOption}（正解${rec.correctOption}），错因：${rec.errorCategory ?: "待分析"}，已掌握：${if (rec.mastered) "是" else "否"}"
        }
        val systemPrompt = """
            你是一位资深的大学英语四六级（CET-4/CET-6）听力辅导专家。
            请严格仅输出一个合法 JSON 对象（不要输出 Markdown 代码块或任何多余文字），包含以下字段：
            {
              "weakCategory": "当前最突出的薄弱环节名称",
              "summary": "基于用户错题记录的整体听力水平诊断总结（100-180字中文）",
              "focusAreas": ["重点突破方向1", "重点突破方向2", "重点突破方向3"],
              "dailyPlan": "适合四六级备考生的每日15分钟精听训练建议"
            }
        """.trimIndent()

        val userPrompt = """
            请根据这位 CETor 考生的近期四六级听力错题记录，生成一份简洁、精准、有针对性的中文智能错题诊断报告：
            $summaryLines
            请总结最突出的薄弱题型/错因，提炼3个重点突破方向，并给出每日15分钟精听练习方案。
        """.trimIndent()

        return try {
            val rawContent = withTimeout(AI_TIMEOUT_MS) {
                callDeepSeekJson(
                    apiKey = apiKey,
                    model = model,
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    maxTokens = 700
                )
            }
            val json = parseJsonObject(rawContent)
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
                    dailyPlan = json.optString("dailyPlan", "每日精听1段错题录音：盲听1遍 → 对照原文点词离线查义 → 1.25x速复听巩固。")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Overall diagnosis timed out", e)
            Result.failure(Exception("DeepSeek 综合诊断超时，请重试"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Overall diagnosis failed", e)
            Result.failure(Exception(e.message ?: "DeepSeek 综合诊断失败，请稍后重试"))
        }
    }

    private suspend fun callDeepSeekJson(
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int
    ): String = withContext(Dispatchers.IO) {
        val url = URL(DEEPSEEK_ENDPOINT)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 50_000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val body = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.3)
            put("max_tokens", maxTokens)
            if (model != "deepseek-reasoner") {
                put("response_format", JSONObject().put("type", "json_object"))
            }
            put("stream", false)
        }

        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }

            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val responseText = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }

            if (status !in 200..299) {
                val friendlyError = when (status) {
                    401 -> "DeepSeek API Key 无效或已过期，请检查后重新输入"
                    402 -> "DeepSeek 账户余额不足，请前往 DeepSeek 开放平台充值"
                    429 -> "DeepSeek 请求过于频繁，请稍后再试"
                    else -> {
                        val apiMsg = runCatching {
                            JSONObject(responseText).optJSONObject("error")?.optString("message")
                        }.getOrNull()
                        if (!apiMsg.isNullOrBlank()) "DeepSeek 错误($status)：$apiMsg"
                        else "DeepSeek 请求失败（HTTP $status）"
                    }
                }
                throw IllegalStateException(friendlyError)
            }

            val root = JSONObject(responseText)
            val choices = root.optJSONArray("choices")
            val message = choices?.optJSONObject(0)?.optJSONObject("message")
            val content = message?.optString("content")?.trim().orEmpty()
            if (content.isBlank()) {
                throw IllegalStateException("DeepSeek 未返回有效内容")
            }
            content
        } finally {
            conn.disconnect()
        }
    }

    private fun parseJsonObject(raw: String): JSONObject {
        val cleaned = raw
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val startIdx = cleaned.indexOf('{')
        val endIdx = cleaned.lastIndexOf('}')
        val jsonSlice = if (startIdx >= 0 && endIdx > startIdx) {
            cleaned.substring(startIdx, endIdx + 1)
        } else {
            cleaned
        }
        return JSONObject(jsonSlice)
    }
}
