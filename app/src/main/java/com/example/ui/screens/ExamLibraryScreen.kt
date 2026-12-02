package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CetExamBank
import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OxfordIndigo
import com.example.viewmodel.UiState
import com.google.firebase.Timestamp

@Composable
fun ExamLibraryScreen(
    progressState: UiState<Map<String, ExamProgress>>,
    unmasteredMistakeCount: Int,
    vocabCount: Int,
    onOpenPaper: (paper: ExamPaper, resumeQuestionIndex: Int, resumeAudioMs: Long) -> Unit
) {
    var selectedLevel by remember { mutableStateOf<ExamLevel?>(null) }
    val allPapers = remember { CetExamBank.allPapers }
    val filteredPapers = remember(selectedLevel) { CetExamBank.papersByLevel(selectedLevel) }

    val progressMap = (progressState as? UiState.Success)?.data ?: emptyMap()

    // Find most recently practiced paper for top "继续上次练习" resume banner
    val latestProgress = remember(progressMap) {
        progressMap.values
            .filter { it.answeredCount > 0 || it.lastAudioPositionMs > 0L }
            .maxByOrNull { (it.updatedAt ?: it.createdAt ?: Timestamp(0, 0)).seconds }
    }
    val latestPaper = remember(latestProgress) {
        latestProgress?.let { CetExamBank.getPaperById(it.id) }
    }

    val totalAnswered = remember(progressMap) { progressMap.values.sumOf { it.answeredCount } }
    val totalCorrect = remember(progressMap) { progressMap.values.sumOf { it.correctCount } }
    val overallAccuracy = if (totalAnswered > 0) (totalCorrect * 100) / totalAnswered else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Resume Last Position Card OR Hero Welcome Banner
        item(key = "hero_or_resume") {
            if (latestProgress != null && latestPaper != null) {
                ResumeLastPracticeCard(
                    paper = latestPaper,
                    progress = latestProgress,
                    onContinue = {
                        onOpenPaper(
                            latestPaper,
                            latestProgress.lastQuestionIndex,
                            latestProgress.lastAudioPositionMs
                        )
                    }
                )
            } else {
                FirstLaunchHeroCard(
                    onStartFirst = {
                        val first = allPapers.first()
                        onOpenPaper(first, 0, 0L)
                    }
                )
            }
        }

        // 2. Study Overview Strip
        item(key = "stats_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCard(
                    label = "已练题数",
                    value = "$totalAnswered",
                    accent = CobaltAccent,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = "正确率",
                    value = if (totalAnswered > 0) "$overallAccuracy%" else "--",
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = "待攻克错题",
                    value = "$unmasteredMistakeCount",
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = "生词收藏",
                    value = "$vocabCount",
                    accent = AmberGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Error / Loading banner if Firestore stream errored
        if (progressState is UiState.Error) {
            item(key = "progress_error") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "云端进度同步提示：${progressState.message}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else if (progressState is UiState.Loading) {
            item(key = "progress_loading") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "正在同步云端真题进度…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Filter Chips Header
        item(key = "filter_row") {
            Column {
                Text(
                    text = "历年四六级听力真题库",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("全部真题 (${allPapers.size})") },
                            modifier = Modifier.testTag("filter_all_papers")
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedLevel == ExamLevel.CET4,
                            onClick = { selectedLevel = ExamLevel.CET4 },
                            label = { Text("四级 CET-4 (${CetExamBank.papersByLevel(ExamLevel.CET4).size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("filter_cet4_papers")
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedLevel == ExamLevel.CET6,
                            onClick = { selectedLevel = ExamLevel.CET6 },
                            label = { Text("六级 CET-6 (${CetExamBank.papersByLevel(ExamLevel.CET6).size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier.testTag("filter_cet6_papers")
                        )
                    }
                }
            }
        }

        // 5. Exam Paper Cards
        items(filteredPapers, key = { it.id }) { paper ->
            val progress = progressMap[paper.id]
            ExamPaperCard(
                paper = paper,
                progress = progress,
                onClick = {
                    val resumeIdx = progress?.lastQuestionIndex ?: 0
                    val resumeAudio = progress?.lastAudioPositionMs ?: 0L
                    onOpenPaper(paper, resumeIdx, resumeAudio)
                }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ResumeLastPracticeCard(
    paper: ExamPaper,
    progress: ExamProgress,
    onContinue: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = OxfordIndigo),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resume_last_practice_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_studio_1796177905793),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                alpha = 0.28f,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color(0xFFF59E0B).copy(alpha = 0.22f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "上次练习位置",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }

                    Text(
                        text = "${progress.completionPercent}% 完成",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily
                        ),
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = paper.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "做到第 ${progress.lastQuestionIndex + 1} 题 · ${progress.lastSectionTitle} · ${formatDurationMs(progress.lastAudioPositionMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDBEAFE)
                )

                Spacer(Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress.completionFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = Color(0xFFFBBF24),
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF59E0B),
                        contentColor = Color(0xFF162546)
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("resume_continue_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_continue_practice),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun FirstLaunchHeroCard(
    onStartFirst: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onStartFirst)
            .testTag("first_launch_hero_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_studio_1796177905793),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            OxfordIndigo.copy(alpha = 0.94f),
                            OxfordIndigo.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(20.dp)
                .fillMaxWidth(0.76f)
        ) {
            Surface(
                color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "CET-4 / CET-6 精选真题",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFBBF24),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "开启你的第一套听力精听",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "原文点词秒查 · 自动记忆进度 · AI 错题诊断",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFDBEAFE)
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "立即开始精听",
                        style = MaterialTheme.typography.labelLarge,
                        color = OxfordIndigo
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = OxfordIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExamPaperCard(
    paper: ExamPaper,
    progress: ExamProgress?,
    onClick: () -> Unit
) {
    val isCet6 = paper.level == ExamLevel.CET6
    val accentColor = if (isCet6) AmberGold else CobaltAccent
    val badgeBg = if (isCet6) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val badgeFg = if (isCet6) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    val answered = progress?.answeredCount ?: 0
    val total = paper.totalQuestions
    val fraction = progress?.completionFraction ?: 0f
    val percent = progress?.completionPercent ?: 0
    val isCompleted = progress?.completed == true
    val hasStarted = progress != null && (answered > 0 || progress.lastAudioPositionMs > 0L)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("exam_paper_card_${paper.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Editorial left stripe
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = badgeBg,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = paper.level.badgeText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${paper.totalDurationMin} 分钟 · $total 题",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isCompleted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "正确率 ${progress?.accuracyPercent ?: 0}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess
                            )
                        }
                    } else if (hasStarted && answered > 0) {
                        Text(
                            text = "正确率 ${progress?.accuracyPercent ?: 0}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = paper.difficultyLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = paper.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = paper.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Last Practiced Position Banner when started
                if (hasStarted && progress != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "上次做到：第 ${progress.lastQuestionIndex + 1} 题 · ${progress.lastSectionTitle} (${formatDurationMs(progress.lastAudioPositionMs)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Completion progress bar & CTA row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "完成度 $percent%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$answered / $total 题",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = if (isCompleted) EmeraldSuccess else accentColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    Surface(
                        color = if (hasStarted) accentColor else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = if (hasStarted) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isCompleted -> "复听回顾"
                                    hasStarted -> "继续练习"
                                    else -> "开始精听"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (hasStarted) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}
