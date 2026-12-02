package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.model.AudioTrack
import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.TrackAudioSource
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OxfordIndigo
import com.example.viewmodel.UiState

@Composable
fun ExamLibraryScreen(
    selectedLevel: ExamLevel?,
    onSelectLevel: (ExamLevel?) -> Unit,
    progressState: UiState<Map<String, ExamProgress>>,
    audioSourcesMap: Map<String, TrackAudioSource>,
    unmasteredMistakeCount: Int,
    vocabCount: Int,
    onOpenPaperDetail: (ExamPaper) -> Unit,
    onResumeTrack: (paper: ExamPaper, track: AudioTrack, questionId: String?, audioPositionMs: Long) -> Unit
) {
    val progressMap = (progressState as? UiState.Success)?.data ?: emptyMap()

    if (selectedLevel != null) {
        BackHandler { onSelectLevel(null) }
        ExamLevelListView(
            level = selectedLevel,
            progressMap = progressMap,
            audioSourcesMap = audioSourcesMap,
            onBackToHub = { onSelectLevel(null) },
            onOpenPaperDetail = onOpenPaperDetail
        )
    } else {
        ExamHubView(
            progressState = progressState,
            progressMap = progressMap,
            audioSourcesMap = audioSourcesMap,
            unmasteredMistakeCount = unmasteredMistakeCount,
            vocabCount = vocabCount,
            onEnterLevel = { onSelectLevel(it) },
            onOpenPaperDetail = onOpenPaperDetail,
            onResumeTrack = onResumeTrack
        )
    }
}

@Composable
private fun ExamHubView(
    progressState: UiState<Map<String, ExamProgress>>,
    progressMap: Map<String, ExamProgress>,
    audioSourcesMap: Map<String, TrackAudioSource>,
    unmasteredMistakeCount: Int,
    vocabCount: Int,
    onEnterLevel: (ExamLevel) -> Unit,
    onOpenPaperDetail: (ExamPaper) -> Unit,
    onResumeTrack: (paper: ExamPaper, track: AudioTrack, questionId: String?, audioPositionMs: Long) -> Unit
) {
    val cet4Papers = remember { CetExamBank.papersByLevel(ExamLevel.CET4) }
    val cet6Papers = remember { CetExamBank.papersByLevel(ExamLevel.CET6) }

    val latestProgress = remember(progressMap) {
        progressMap.values
            .filter { it.answeredCount > 0 || it.lastAudioPositionMs > 0L || it.lastTrackId.isNotBlank() }
            .maxByOrNull { it.updatedAtMillis }
    }
    val latestPaper = remember(latestProgress) {
        latestProgress?.let { CetExamBank.getPaperById(it.id) }
    }

    val recentPapers = remember(progressMap) {
        progressMap.values
            .filter { it.answeredCount > 0 || it.lastAudioPositionMs > 0L || it.lastTrackId.isNotBlank() }
            .sortedByDescending { it.updatedAtMillis }
            .mapNotNull { prog ->
                CetExamBank.getPaperById(prog.id)?.let { paper -> paper to prog }
            }
    }

    val totalAnswered = remember(progressMap) { progressMap.values.sumOf { it.answeredCount } }
    val totalCorrect = remember(progressMap) { progressMap.values.sumOf { it.correctCount } }
    val overallAccuracy = if (totalAnswered > 0) (totalCorrect * 100) / totalAnswered else 0

    val cet4TotalQ = remember(cet4Papers) { cet4Papers.sumOf { it.totalQuestions } }
    val cet4AnsweredQ = remember(cet4Papers, progressMap) {
        cet4Papers.sumOf { progressMap[it.id]?.answeredCount ?: 0 }
    }
    val cet4CompletedPapers = remember(cet4Papers, progressMap) {
        cet4Papers.count { progressMap[it.id]?.completed == true }
    }

    val cet6TotalQ = remember(cet6Papers) { cet6Papers.sumOf { it.totalQuestions } }
    val cet6AnsweredQ = remember(cet6Papers, progressMap) {
        cet6Papers.sumOf { progressMap[it.id]?.answeredCount ?: 0 }
    }
    val cet6CompletedPapers = remember(cet6Papers, progressMap) {
        cet6Papers.count { progressMap[it.id]?.completed == true }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Resume Last Practiced Card (only when user has progress)
        if (latestProgress != null && latestPaper != null) {
            item(key = "resume_card") {
                ResumeLastPracticeCard(
                    paper = latestPaper,
                    progress = latestProgress,
                    onContinue = {
                        val targetTrack = latestProgress.lastTrackId
                            .takeIf { it.isNotBlank() }
                            ?.let { latestPaper.findTrackById(it) }
                            ?: latestPaper.allQuestions.getOrNull(latestProgress.lastQuestionIndex)
                                ?.let { latestPaper.findTrackForQuestion(it.id) }
                            ?: latestPaper.allTracks.firstOrNull()
                        if (targetTrack != null) {
                            val targetQId = latestPaper.allQuestions
                                .getOrNull(latestProgress.lastQuestionIndex)?.id
                            onResumeTrack(
                                latestPaper,
                                targetTrack,
                                targetQId,
                                latestProgress.lastAudioPositionMs
                            )
                        } else {
                            onOpenPaperDetail(latestPaper)
                        }
                    }
                )
            }
        }

        // 2. Separated CET-4 and CET-6 Entry Cards
        item(key = "separated_entries") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "选择备考级别 (2022–2025 真题)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LevelEntryPortalCard(
                        level = ExamLevel.CET4,
                        title = "英语四级听力",
                        paperCount = cet4Papers.size,
                        completedPapers = cet4CompletedPapers,
                        answeredQuestions = cet4AnsweredQ,
                        totalQuestions = cet4TotalQ,
                        gradientColors = listOf(OxfordIndigo, CobaltAccent),
                        accentColor = Color(0xFF93C5FD),
                        onClick = { onEnterLevel(ExamLevel.CET4) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("entry_cet4_card")
                    )

                    LevelEntryPortalCard(
                        level = ExamLevel.CET6,
                        title = "英语六级听力",
                        paperCount = cet6Papers.size,
                        completedPapers = cet6CompletedPapers,
                        answeredQuestions = cet6AnsweredQ,
                        totalQuestions = cet6TotalQ,
                        gradientColors = listOf(Color(0xFF451A03), AmberGold),
                        accentColor = Color(0xFFFDE68A),
                        onClick = { onEnterLevel(ExamLevel.CET6) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("entry_cet6_card")
                    )
                }
            }
        }

        // 3. Compact Local Study Metrics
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

        if (progressState is UiState.Error) {
            item(key = "progress_error") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = progressState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 4. Recent Practice Progress List (if any)
        if (recentPapers.isNotEmpty()) {
            item(key = "recent_header") {
                Text(
                    text = "最近练习记录",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(recentPapers, key = { "recent_${it.first.id}" }) { (paper, progress) ->
                val importedCount = paper.allTracks.count { audioSourcesMap.containsKey(it.id) }
                ExamPaperCard(
                    paper = paper,
                    progress = progress,
                    importedAudioCount = importedCount,
                    onClick = { onOpenPaperDetail(paper) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExamLevelListView(
    level: ExamLevel,
    progressMap: Map<String, ExamProgress>,
    audioSourcesMap: Map<String, TrackAudioSource>,
    onBackToHub: () -> Unit,
    onOpenPaperDetail: (ExamPaper) -> Unit
) {
    val allLevelPapers = remember(level) { CetExamBank.papersByLevel(level) }
    val years = remember(level) { CetExamBank.availableYears(level) }
    var selectedYear by rememberSaveable(level.code) { mutableStateOf<Int?>(null) }

    val filteredPapers = remember(allLevelPapers, selectedYear) {
        if (selectedYear == null) allLevelPapers else allLevelPapers.filter { it.year == selectedYear }
    }

    val isCet6 = level == ExamLevel.CET6
    val headerBg = if (isCet6) Color(0xFF451A03) else OxfordIndigo

    val totalQuestions = remember(allLevelPapers) { allLevelPapers.sumOf { it.totalQuestions } }
    val answeredQuestions = remember(allLevelPapers, progressMap) {
        allLevelPapers.sumOf { progressMap[it.id]?.answeredCount ?: 0 }
    }
    val levelFraction = if (totalQuestions > 0) {
        (answeredQuestions.toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "level_header") {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = headerBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onBackToHub,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("level_back_to_hub_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${level.badgeText} ${level.labelZh}听力真题库",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "收录 2022–2025 共 ${allLevelPapers.size} 套真题 · $answeredQuestions/$totalQuestions 题已完成",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { levelFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (isCet6) Color(0xFFFBBF24) else Color(0xFF60A5FA),
                        trackColor = Color.White.copy(alpha = 0.22f)
                    )
                }
            }
        }

        // Year filter row
        item(key = "year_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedYear == null,
                        onClick = { selectedYear = null },
                        label = { Text("全部年份 (${allLevelPapers.size})") },
                        modifier = Modifier.testTag("year_filter_all")
                    )
                }
                items(years) { yr ->
                    val count = allLevelPapers.count { it.year == yr }
                    FilterChip(
                        selected = selectedYear == yr,
                        onClick = { selectedYear = yr },
                        label = { Text("${yr}年 ($count)") },
                        modifier = Modifier.testTag("year_filter_$yr")
                    )
                }
            }
        }

        items(filteredPapers, key = { it.id }) { paper ->
            val progress = progressMap[paper.id]
            val importedCount = paper.allTracks.count { audioSourcesMap.containsKey(it.id) }
            ExamPaperCard(
                paper = paper,
                progress = progress,
                importedAudioCount = importedCount,
                onClick = { onOpenPaperDetail(paper) }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun LevelEntryPortalCard(
    level: ExamLevel,
    title: String,
    paperCount: Int,
    completedPapers: Int,
    answeredQuestions: Int,
    totalQuestions: Int,
    gradientColors: List<Color>,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fraction = if (totalQuestions > 0) {
        (answeredQuestions.toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val percent = (fraction * 100f).toInt()

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .height(196.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = level.badgeText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "$paperCount 套真题 · 已完 $completedPapers 套",
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "进度 $percent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "$answeredQuestions/$totalQuestions 题",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "进入题库",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumeLastPracticeCard(
    paper: ExamPaper,
    progress: ExamProgress,
    onContinue: () -> Unit
) {
    val whereText = buildString {
        append("做到第 ${progress.lastQuestionIndex + 1} 题")
        val loc = progress.lastTrackTitle.ifBlank { progress.lastSectionTitle }
        if (loc.isNotBlank()) {
            append(" · ")
            append(loc)
        }
        if (progress.lastAudioPositionMs > 0L) {
            append(" · ")
            append(formatDurationMs(progress.lastAudioPositionMs))
        }
    }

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
                alpha = 0.24f,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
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

                Spacer(Modifier.height(10.dp))

                Text(
                    text = paper.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = whereText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDBEAFE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { progress.completionFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = Color(0xFFFBBF24),
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF59E0B),
                        contentColor = Color(0xFF162546)
                    ),
                    modifier = Modifier
                        .height(46.dp)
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
    importedAudioCount: Int,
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
    val totalTracks = paper.allTracks.size
    val fraction = progress?.completionFraction ?: 0f
    val percent = progress?.completionPercent ?: 0
    val isCompleted = progress?.completed == true
    val hasStarted = progress != null && (answered > 0 || progress.lastAudioPositionMs > 0L || progress.lastTrackId.isNotBlank())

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
                            text = "${paper.sections.size}板块 · ${totalTracks}段音频 · ${total}题",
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AudioFile,
                                contentDescription = null,
                                tint = if (importedAudioCount > 0) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "音频 $importedAudioCount/$totalTracks",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (importedAudioCount > 0) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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

                if (hasStarted && progress != null) {
                    Spacer(Modifier.height(10.dp))
                    val loc = progress.lastTrackTitle.ifBlank { progress.lastSectionTitle }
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
                                text = "上次做到：第 ${progress.lastQuestionIndex + 1} 题 · $loc",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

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
                                text = "分板块练习",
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
