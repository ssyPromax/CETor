package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CetExamBank
import com.example.model.ExamPaper
import com.example.model.WrongAnswerRecord
import com.example.ui.components.ClickableWordText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.OxfordIndigo
import com.example.viewmodel.OverallDiagnosisUiState
import com.example.viewmodel.UiState

private enum class MistakeFilter(val label: String) {
    UNMASTERED("待攻克"),
    ALL("全部错题"),
    MASTERED("已掌握")
}

@Composable
fun MistakesScreen(
    wrongAnswersState: UiState<List<WrongAnswerRecord>>,
    analyzingRecordIds: Set<String>,
    overallDiagnosisState: OverallDiagnosisUiState,
    onAnalyzeSingle: (WrongAnswerRecord) -> Unit,
    onGenerateOverallDiagnosis: (List<WrongAnswerRecord>) -> Unit,
    onToggleMastered: (recordId: String, mastered: Boolean) -> Unit,
    onDeleteRecord: (recordId: String) -> Unit,
    onJumpToQuestion: (paper: ExamPaper, questionIndex: Int) -> Unit,
    onWordClick: (word: String, contextSentence: String) -> Unit
) {
    var filter by remember { mutableStateOf(MistakeFilter.UNMASTERED) }
    val allRecords = (wrongAnswersState as? UiState.Success)?.data ?: emptyList()

    val filteredRecords = remember(allRecords, filter) {
        when (filter) {
            MistakeFilter.UNMASTERED -> allRecords.filter { !it.mastered }
            MistakeFilter.ALL -> allRecords
            MistakeFilter.MASTERED -> allRecords.filter { it.mastered }
        }
    }

    val unmasteredCount = remember(allRecords) { allRecords.count { !it.mastered } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. AI Overall Listening Diagnosis Studio Card
        item(key = "ai_diagnosis_card") {
            AiDiagnosisBannerCard(
                totalCount = allRecords.size,
                unmasteredCount = unmasteredCount,
                diagnosisState = overallDiagnosisState,
                onGenerateDiagnosis = { onGenerateOverallDiagnosis(allRecords) }
            )
        }

        if (wrongAnswersState is UiState.Error) {
            item(key = "wrong_err") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = wrongAnswersState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 2. Filter chips
        item(key = "mistake_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MistakeFilter.entries) { option ->
                    val count = when (option) {
                        MistakeFilter.UNMASTERED -> unmasteredCount
                        MistakeFilter.ALL -> allRecords.size
                        MistakeFilter.MASTERED -> allRecords.size - unmasteredCount
                    }
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text("${option.label} ($count)") },
                        modifier = Modifier.testTag("mistake_filter_${option.name.lowercase()}")
                    )
                }
            }
        }

        // 3. Empty state or list
        if (wrongAnswersState is UiState.Loading) {
            item(key = "loading_mistakes") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("正在加载错题本…", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else if (filteredRecords.isEmpty()) {
            item(key = "empty_mistakes") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (allRecords.isEmpty()) "暂无错题记录" else "当前筛选下暂无错题",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "在真题库中做错的听力题会自动沉淀到这里，并支持 AI 逐题深度剖析与薄弱点诊断。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredRecords, key = { it.id }) { record ->
                val isAnalyzing = analyzingRecordIds.contains(record.id)
                WrongAnswerCard(
                    record = record,
                    isAnalyzing = isAnalyzing,
                    onAnalyze = { onAnalyzeSingle(record) },
                    onToggleMastered = { onToggleMastered(record.id, !record.mastered) },
                    onDelete = { onDeleteRecord(record.id) },
                    onJumpToQuestion = {
                        val paper = CetExamBank.getPaperById(record.paperId)
                        if (paper != null) {
                            val idx = paper.allQuestions.indexOfFirst { it.id == record.questionId }
                                .coerceAtLeast(0)
                            onJumpToQuestion(paper, idx)
                        }
                    },
                    onWordClick = onWordClick
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AiDiagnosisBannerCard(
    totalCount: Int,
    unmasteredCount: Int,
    diagnosisState: OverallDiagnosisUiState,
    onGenerateDiagnosis: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = OxfordIndigo),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "AI 智能错题诊断中心",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Text(
                    text = "待攻克 $unmasteredCount / $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF93C5FD)
                )
            }

            Spacer(Modifier.height(8.dp))

            when (diagnosisState) {
                is OverallDiagnosisUiState.Idle -> {
                    Text(
                        text = "基于你的历史误选模式与高频失分题型，生成个性化四六级听力薄弱项报告与每日精听方案。",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                }

                is OverallDiagnosisUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color(0xFFFBBF24),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "AI 正在分析你的历次听力错题规律…",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }

                is OverallDiagnosisUiState.Error -> {
                    Text(
                        text = diagnosisState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFDA4AF)
                    )
                }

                is OverallDiagnosisUiState.Success -> {
                    val d = diagnosisState.diagnosis
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "核心薄弱环节：${d.weakCategory}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFFBBF24)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = d.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            d.focusAreas.forEachIndexed { i, area ->
                                Text(
                                    text = "${i + 1}. $area",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFDBEAFE)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "每日精听建议：${d.dailyPlan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onGenerateDiagnosis,
                enabled = totalCount > 0 && diagnosisState !is OverallDiagnosisUiState.Loading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF59E0B),
                    contentColor = OxfordIndigo
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_overall_diagnosis_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (diagnosisState is OverallDiagnosisUiState.Success) "刷新 AI 薄弱诊断报告" else "生成 AI 综合错题诊断",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun WrongAnswerCard(
    record: WrongAnswerRecord,
    isAnalyzing: Boolean,
    onAnalyze: () -> Unit,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit,
    onJumpToQuestion: () -> Unit,
    onWordClick: (String, String) -> Unit
) {
    val context = remember(record.paperId, record.questionId) {
        CetExamBank.findQuestionContext(record.paperId, record.questionId)
    }
    val question = context?.third

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wrong_answer_card_${record.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (record.examLevel == "CET6") {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (record.examLevel == "CET6") "CET-6" else "CET-4",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (record.examLevel == "CET6") {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${record.paperTitle} · Q${record.questionNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "误选 ${record.selectedOption}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "正解 ${record.correctOption}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (!record.errorCategory.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = record.errorCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (question != null) {
                Spacer(Modifier.height(10.dp))
                ClickableWordText(
                    text = question.promptEn,
                    onWordClick = onWordClick,
                    style = MaterialTheme.typography.titleSmall,
                    textColor = MaterialTheme.colorScheme.onSurface
                )
                val correctOptObj = question.options.firstOrNull { it.letter == question.correctOption }
                if (correctOptObj != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "正解内容：${correctOptObj.letter}. ${correctOptObj.textEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSuccess
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (!record.aiAnalysis.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "AI 深度剖析",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AmberGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = record.aiAnalysis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!record.aiKeyTrap.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "陷阱：${record.aiKeyTrap}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoralError
                            )
                        }
                        if (!record.aiListeningTip.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "技巧：${record.aiListeningTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = onAnalyze,
                    enabled = !isAnalyzing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("analyze_wrong_${record.id}")
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("AI 深度剖析中…")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("立即生成 AI 错题分析")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onJumpToQuestion,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("jump_wrong_${record.id}")
                ) {
                    Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("回原题复听")
                }

                OutlinedButton(
                    onClick = onToggleMastered,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("master_wrong_${record.id}")
                ) {
                    Icon(
                        imageVector = if (record.mastered) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (record.mastered) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (record.mastered) "已掌握" else "标为掌握")
                }
            }
        }
    }
}
