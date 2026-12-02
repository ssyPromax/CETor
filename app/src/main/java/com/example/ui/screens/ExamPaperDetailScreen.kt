package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AudioSourceType
import com.example.model.AudioTrack
import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ExamSection
import com.example.model.TrackAudioSource
import com.example.ui.components.OfficialAudioImportDialog
import com.example.ui.components.queryAudioDisplayName
import com.example.ui.components.takePersistableAudioReadPermission
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OxfordIndigo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamPaperDetailScreen(
    paper: ExamPaper,
    savedProgress: ExamProgress?,
    audioSourcesMap: Map<String, TrackAudioSource>,
    onOpenTrack: (AudioTrack) -> Unit,
    onBindTrackLocalAudio: (track: AudioTrack, uriString: String, displayName: String) -> Unit,
    onBindTrackAudioUrl: (track: AudioTrack, url: String) -> Unit,
    onBatchBindSectionAudio: (section: ExamSection, pickedFiles: List<Pair<String, String>>) -> Unit,
    onRemoveTrackAudio: (AudioTrack) -> Unit,
    onResetPaper: () -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    val initialSectionIdx = remember(paper.id, savedProgress?.lastTrackId) {
        val lastTrackId = savedProgress?.lastTrackId
        if (!lastTrackId.isNullOrBlank()) {
            paper.sections.indexOfFirst { sec -> sec.tracks.any { it.id == lastTrackId } }
                .coerceAtLeast(0)
        } else {
            0
        }
    }
    var selectedSectionIndex by rememberSaveable(paper.id) { mutableIntStateOf(initialSectionIdx) }
    val safeSectionIdx = selectedSectionIndex.coerceIn(0, (paper.sections.size - 1).coerceAtLeast(0))
    val currentSection = paper.sections.getOrNull(safeSectionIdx)

    var audioDialogTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val singleAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val target = audioDialogTrack
        if (uri != null && target != null) {
            takePersistableAudioReadPermission(context, uri)
            val name = queryAudioDisplayName(context, uri)
            onBindTrackLocalAudio(target, uri.toString(), name)
            audioDialogTrack = null
        }
    }

    val batchAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val sec = currentSection
        if (uris.isNotEmpty() && sec != null) {
            val pairs = uris.map { uri ->
                takePersistableAudioReadPermission(context, uri)
                uri.toString() to queryAudioDisplayName(context, uri)
            }
            onBatchBindSectionAudio(sec, pairs)
        }
    }

    val answersMap = savedProgress?.answersMap ?: emptyMap()
    val totalTracks = paper.allTracks.size
    val importedTrackCount = remember(paper.id, audioSourcesMap) {
        paper.allTracks.count { audioSourcesMap.containsKey(it.id) }
    }
    val isCet6 = paper.level == ExamLevel.CET6
    val accentColor = if (isCet6) AmberGold else CobaltAccent
    val headerBg = if (isCet6) Color(0xFF451A03) else OxfordIndigo

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("paper_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = paper.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${paper.level.badgeText} · 分板块独立音频精听",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.testTag("paper_detail_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "重置本套进度"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Paper overview & official audio readiness card
            item(key = "paper_summary") {
                val answered = answersMap.size
                val totalQ = paper.totalQuestions.coerceAtLeast(1)
                val fraction = (answered.toFloat() / totalQ.toFloat()).coerceIn(0f, 1f)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = headerBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "完成度 ${(fraction * 100).toInt()}% ($answered/$totalQ 题)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AudioFile,
                                        contentDescription = null,
                                        tint = if (importedTrackCount == totalTracks) Color(0xFF6EE7B7) else Color(0xFFFDE68A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "官方音频 $importedTrackCount/$totalTracks 段",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { fraction },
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

            // 2. Strictly separated Section A / Section B / Section C selector tabs
            item(key = "section_tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    paper.sections.forEachIndexed { idx, section ->
                        val isSelected = idx == safeSectionIdx
                        val secTotalQ = section.allQuestions.size
                        val secDoneQ = section.allQuestions.count { answersMap.containsKey(it.id) }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) accentColor else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedSectionIndex = idx }
                                .testTag("section_tab_${section.code.replace(" ", "_").lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = section.code,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = section.titleZh,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "${section.tracks.size}段 · $secDoneQ/$secTotalQ",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else accentColor
                                )
                            }
                        }
                    }
                }
            }

            // 3. Current Section Banner + Batch Import Official Audio Button
            if (currentSection != null) {
                item(key = "section_banner_${currentSection.id}") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentSection.displayTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "共 ${currentSection.tracks.size} 段独立音频，互不混播",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                OutlinedButton(
                                    onClick = { batchAudioLauncher.launch(arrayOf("audio/*")) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("batch_import_section_audio_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "批量导入音频",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = currentSection.instructionsEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 4. Individual Separated AudioTrack Cards
                itemsIndexed(
                    items = currentSection.tracks,
                    key = { _, track -> track.id }
                ) { idx, track ->
                    val audioSource = audioSourcesMap[track.id]
                    val answeredInTrack = track.questions.count { answersMap.containsKey(it.id) }
                    val correctInTrack = track.questions.count { q ->
                        answersMap[q.id] == q.correctOption
                    }
                    val isLastVisited = savedProgress?.lastTrackId == track.id

                    SeparatedAudioTrackCard(
                        index = idx + 1,
                        track = track,
                        answeredCount = answeredInTrack,
                        correctCount = correctInTrack,
                        audioSource = audioSource,
                        isLastVisited = isLastVisited,
                        accentColor = accentColor,
                        onOpenTrack = { onOpenTrack(track) },
                        onImportAudio = { audioDialogTrack = track }
                    )
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    val dialogTarget = audioDialogTrack
    if (dialogTarget != null) {
        OfficialAudioImportDialog(
            track = dialogTarget,
            currentSource = audioSourcesMap[dialogTarget.id],
            onDismiss = { audioDialogTrack = null },
            onPickLocalFile = { singleAudioLauncher.launch(arrayOf("audio/*")) },
            onBindUrl = { url -> onBindTrackAudioUrl(dialogTarget, url) },
            onRemoveAudio = { onRemoveTrackAudio(dialogTarget) }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("重置本套真题进度？") },
            text = { Text("将清除本套真题全部已选答案与上次做到位置（已导入的官方音频绑定会保留）。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetPaper()
                    }
                ) {
                    Text("确认重置", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun SeparatedAudioTrackCard(
    index: Int,
    track: AudioTrack,
    answeredCount: Int,
    correctCount: Int,
    audioSource: TrackAudioSource?,
    isLastVisited: Boolean,
    accentColor: Color,
    onOpenTrack: () -> Unit,
    onImportAudio: () -> Unit
) {
    val totalQ = track.questions.size
    val isDone = totalQ > 0 && answeredCount >= totalQ

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isLastVisited) BorderStroke(1.5.dp, accentColor) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenTrack)
            .testTag("audio_track_card_${track.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "音频 $index",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isLastVisited) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "上次做到",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = track.questionRangeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = track.topicTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Official audio status pill (tappable to import/change)
                Surface(
                    color = if (audioSource != null) {
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onImportAudio)
                        .testTag("import_track_audio_${track.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (audioSource != null) Icons.Default.CheckCircle else Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = if (audioSource != null) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (audioSource?.sourceType) {
                                AudioSourceType.BUNDLED_ASSET -> "内置音频就绪"
                                AudioSourceType.LOCAL_URI, AudioSourceType.REMOTE_URL -> "自定义音频就绪"
                                null -> "导入官方音频"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (audioSource != null) EmeraldSuccess else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Completion status + Enter Practice button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = when {
                            isDone -> "已完成 · 对$correctCount/$totalQ"
                            answeredCount > 0 -> "已答 $answeredCount/$totalQ"
                            else -> "未开始"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDone) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = accentColor,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "进入精听",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
