package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.OfficialAudioPlayer
import com.example.model.AudioSourceType
import com.example.model.AudioTrack
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ListeningQuestion
import com.example.model.TrackAudioSource
import com.example.model.TranscriptLine
import com.example.model.WrongAnswerRecord
import com.example.ui.components.ClickableWordText
import com.example.ui.components.OfficialAudioImportDialog
import com.example.ui.components.queryAudioDisplayName
import com.example.ui.components.takePersistableAudioReadPermission
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OxfordIndigo

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    paper: ExamPaper,
    track: AudioTrack,
    initialQuestionId: String?,
    initialAudioPositionMs: Long,
    savedProgress: ExamProgress?,
    audioSource: TrackAudioSource?,
    wrongRecordsMap: Map<String, WrongAnswerRecord>,
    analyzingRecordIds: Set<String>,
    audioPlayer: OfficialAudioPlayer,
    onWordClick: (word: String, contextSentence: String) -> Unit,
    onSubmitAnswer: (
        track: AudioTrack,
        question: ListeningQuestion,
        selectedOption: String,
        answersMap: Map<String, String>,
        globalQuestionIndex: Int,
        audioPositionMs: Long
    ) -> Unit,
    onSaveResumeCursor: (
        track: AudioTrack,
        answersMap: Map<String, String>,
        globalQuestionIndex: Int,
        audioPositionMs: Long
    ) -> Unit,
    onRequestAiAnalysis: (
        track: AudioTrack,
        question: ListeningQuestion,
        selectedOption: String
    ) -> Unit,
    onBindTrackLocalAudio: (track: AudioTrack, uriString: String, displayName: String) -> Unit,
    onBindTrackAudioUrl: (track: AudioTrack, url: String) -> Unit,
    onRemoveTrackAudio: (AudioTrack) -> Unit,
    onSwitchTrack: (AudioTrack) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val allPaperQuestions = remember(paper.id) { paper.allQuestions }
    val allPaperTracks = remember(paper.id) { paper.allTracks }
    val currentTrackGlobalIdx = remember(paper.id, track.id) {
        allPaperTracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
    }
    val prevTrack = allPaperTracks.getOrNull(currentTrackGlobalIdx - 1)
    val nextTrack = allPaperTracks.getOrNull(currentTrackGlobalIdx + 1)

    val trackQuestions = track.questions
    val initialLocalIdx = remember(track.id, initialQuestionId) {
        if (!initialQuestionId.isNullOrBlank()) {
            trackQuestions.indexOfFirst { it.id == initialQuestionId }.coerceAtLeast(0)
        } else {
            0
        }
    }
    var localQuestionIndex by remember(track.id, initialQuestionId) {
        mutableIntStateOf(initialLocalIdx)
    }
    val safeLocalIdx = localQuestionIndex.coerceIn(0, (trackQuestions.size - 1).coerceAtLeast(0))
    val currentQuestion = trackQuestions.getOrNull(safeLocalIdx)

    val localAnswers = remember(paper.id) {
        mutableStateMapOf<String, String>().apply {
            savedProgress?.answersMap?.let { putAll(it) }
        }
    }
    LaunchedEffect(savedProgress?.answersMap) {
        val persisted = savedProgress?.answersMap ?: return@LaunchedEffect
        if (persisted.isEmpty() && localAnswers.isNotEmpty()) {
            localAnswers.clear()
        } else {
            persisted.forEach { (k, v) ->
                if (localAnswers[k] != v) localAnswers[k] = v
            }
        }
    }

    var showTranscript by remember(track.id) { mutableStateOf(false) }
    var showBilingualZh by remember { mutableStateOf(true) }
    var showAudioDialog by remember { mutableStateOf(false) }

    val audioState by audioPlayer.state.collectAsStateWithLifecycle()

    LaunchedEffect(track.id, audioSource?.sourceUri, audioSource?.sourceType) {
        audioPlayer.bindTrack(
            track = track,
            audioSource = audioSource,
            resumePositionMs = if (audioState.trackId != track.id) initialAudioPositionMs else audioState.currentPositionMs
        )
    }

    // Auto-focus the question chip whose prompt is currently being read aloud after the passage
    LaunchedEffect(audioState.activeQuestionId) {
        val activeQId = audioState.activeQuestionId ?: return@LaunchedEffect
        if (audioState.isPlaying) {
            val targetIdx = trackQuestions.indexOfFirst { it.id == activeQId }
            if (targetIdx >= 0 && targetIdx != localQuestionIndex) {
                localQuestionIndex = targetIdx
            }
        }
    }

    val singleAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            takePersistableAudioReadPermission(context, uri)
            val name = queryAudioDisplayName(context, uri)
            onBindTrackLocalAudio(track, uri.toString(), name)
            showAudioDialog = false
        }
    }

    fun computeGlobalQuestionIdx(): Int {
        val q = currentQuestion ?: return 0
        return allPaperQuestions.indexOfFirst { it.id == q.id }.coerceAtLeast(0)
    }

    fun saveAndPause() {
        audioPlayer.pause()
        onSaveResumeCursor(
            track,
            localAnswers.toMap(),
            computeGlobalQuestionIdx(),
            audioState.currentPositionMs
        )
    }

    DisposableEffect(track.id) {
        onDispose {
            audioPlayer.pause()
        }
    }

    BackHandler {
        saveAndPause()
        onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            saveAndPause()
                            onNavigateBack()
                        },
                        modifier = Modifier.testTag("practice_back_button")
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
                            text = "${track.sectionCode} · ${track.title}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.topicTitle} (${track.questionRangeLabel})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (prevTrack != null) {
                                saveAndPause()
                                onSwitchTrack(prevTrack)
                            }
                        },
                        enabled = prevTrack != null,
                        modifier = Modifier.testTag("practice_prev_track_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "上一段音频"
                        )
                    }
                    IconButton(
                        onClick = {
                            if (nextTrack != null) {
                                saveAndPause()
                                onSwitchTrack(nextTrack)
                            }
                        },
                        enabled = nextTrack != null,
                        modifier = Modifier.testTag("practice_next_track_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "下一段音频"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        // Official HD Audio Player Console pinned cleanly BELOW the questions!
        bottomBar = {
            BottomOfficialAudioConsole(
                track = track,
                audioState = audioState,
                onImportAudioClick = { showAudioDialog = true },
                onTogglePlayPause = { audioPlayer.togglePlayPause() },
                onSeekTo = { audioPlayer.seekTo(it) },
                onSeekBy = { audioPlayer.seekBy(it) },
                onCycleSpeed = {
                    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
                    val curIdx = speeds.indexOfFirst { kotlin.math.abs(it - audioState.playbackSpeed) < 0.05f }
                    val next = speeds[(curIdx + 1) % speeds.size]
                    audioPlayer.setPlaybackSpeed(next)
                },
                onToggleLoopLine = { audioPlayer.toggleLoopSingleLine() }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Track-scoped Question Chips right at the very top
            item(key = "track_question_chips") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(trackQuestions) { idx, q ->
                            val isSelected = idx == safeLocalIdx
                            val chosen = localAnswers[q.id]
                            val isCorrect = chosen != null && chosen == q.correctOption
                            val isWrong = chosen != null && chosen != q.correctOption

                            val chipBg = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                isWrong -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val chipFg = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isCorrect -> MaterialTheme.colorScheme.onTertiaryContainer
                                isWrong -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = chipBg,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { localQuestionIndex = idx }
                                    .testTag("question_chip_${q.number}")
                            ) {
                                Text(
                                    text = "Q${q.number}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = chipFg,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "点词离线秒查",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 2. Question Card IMMEDIATELY visible at the top — zero scrolling required!
            if (currentQuestion != null) {
                item(key = "question_card_${currentQuestion.id}") {
                    val selectedOption = localAnswers[currentQuestion.id]
                    val recordId = "${paper.id}_${currentQuestion.id}".lowercase()
                    val wrongRecord = wrongRecordsMap[recordId]
                    val isAnalyzing = analyzingRecordIds.contains(recordId)

                    QuestionPracticeCard(
                        question = currentQuestion,
                        localIndex = safeLocalIdx,
                        totalInTrack = trackQuestions.size,
                        selectedOption = selectedOption,
                        wrongRecord = wrongRecord,
                        isAnalyzing = isAnalyzing,
                        isReadingThisQuestion = audioState.hasAudioSource && audioState.activeQuestionId == currentQuestion.id,
                        isInQuestionsPhase = audioState.hasAudioSource && audioState.isInQuestionsPhase,
                        canPlayQuestionAudio = audioState.hasAudioSource && currentQuestion.audioStartMs > 0L,
                        onPlayQuestionAudio = { audioPlayer.playFromQuestion(currentQuestion) },
                        onWordClick = onWordClick,
                        onSelectOption = { optLetter ->
                            localAnswers[currentQuestion.id] = optLetter
                            val globalIdx = allPaperQuestions.indexOfFirst { it.id == currentQuestion.id }
                                .coerceAtLeast(0)
                            onSubmitAnswer(
                                track,
                                currentQuestion,
                                optLetter,
                                localAnswers.toMap(),
                                globalIdx,
                                audioState.currentPositionMs
                            )
                        },
                        onRequestAiAnalysis = {
                            if (selectedOption != null) {
                                onRequestAiAnalysis(track, currentQuestion, selectedOption)
                            }
                        },
                        onPrevQuestion = {
                            if (safeLocalIdx > 0) localQuestionIndex = safeLocalIdx - 1
                        },
                        onNextQuestion = {
                            if (safeLocalIdx < trackQuestions.lastIndex) {
                                localQuestionIndex = safeLocalIdx + 1
                            } else if (nextTrack != null) {
                                saveAndPause()
                                onSwitchTrack(nextTrack)
                            }
                        },
                        hasNextTrack = nextTrack != null
                    )
                }
            }

            // 3. Collapsible Bilingual Transcript for THIS individual AudioTrack
            item(key = "transcript_toggle") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showTranscript = !showTranscript }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("toggle_transcript_button"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Subtitles,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (showTranscript) "收起本段听力原文" else "展开本段双语原文精听（${track.transcript.size} 句）",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (showTranscript) {
                                    TextButton(
                                        onClick = { showBilingualZh = !showBilingualZh },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Translate,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = if (showBilingualZh) "隐藏译文" else "显示译文",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (showTranscript) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AnimatedVisibility(visible = showTranscript) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 10.dp)
                            ) {
                                val answeredCurrent = currentQuestion != null && localAnswers.containsKey(currentQuestion.id)
                                track.transcript.forEachIndexed { lineIdx, line ->
                                    val isActiveLine = audioState.hasAudioSource && audioState.activeLineIndex == lineIdx
                                    val isEvidence = answeredCurrent &&
                                        currentQuestion.evidenceLineId == line.id
                                    TranscriptLineRow(
                                        line = line,
                                        isActive = isActiveLine,
                                        isEvidence = isEvidence,
                                        showZh = showBilingualZh,
                                        canSeek = audioState.hasAudioSource,
                                        onTapLine = { audioPlayer.playFromLine(lineIdx) },
                                        onWordClick = onWordClick
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showAudioDialog) {
        OfficialAudioImportDialog(
            track = track,
            currentSource = audioSource,
            onDismiss = { showAudioDialog = false },
            onPickLocalFile = { singleAudioLauncher.launch(arrayOf("audio/*")) },
            onBindUrl = { url -> onBindTrackAudioUrl(track, url) },
            onRemoveAudio = { onRemoveTrackAudio(track) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionPracticeCard(
    question: ListeningQuestion,
    localIndex: Int,
    totalInTrack: Int,
    selectedOption: String?,
    wrongRecord: WrongAnswerRecord?,
    isAnalyzing: Boolean,
    isReadingThisQuestion: Boolean,
    isInQuestionsPhase: Boolean,
    canPlayQuestionAudio: Boolean,
    onPlayQuestionAudio: () -> Unit,
    onWordClick: (String, String) -> Unit,
    onSelectOption: (String) -> Unit,
    onRequestAiAnalysis: () -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    hasNextTrack: Boolean
) {
    val hasAnswered = selectedOption != null
    val isCorrect = hasAnswered && selectedOption == question.correctOption

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("question_card_${question.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Question Header (Stem is hidden before answering to mirror real CET exam papers)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "第 ${question.number} 题",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (hasAnswered) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (isCorrect) EmeraldSuccess else CoralError,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isCorrect) "回答正确" else "选 $selectedOption · 正解 ${question.correctOption}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isCorrect) EmeraldSuccess else CoralError
                        )
                    }
                } else if (canPlayQuestionAudio) {
                    Surface(
                        color = if (isReadingThisQuestion) AmberGold.copy(alpha = 0.18f) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onPlayQuestionAudio)
                            .testTag("play_question_audio_${question.number}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (isReadingThisQuestion) AmberGold else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isReadingThisQuestion) "正在播报本题" else "听本题题目",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isReadingThisQuestion) AmberGold else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (hasAnswered) {
                ClickableWordText(
                    text = question.promptEn,
                    onWordClick = onWordClick,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    textColor = MaterialTheme.colorScheme.onSurface
                )

                if (question.promptZh.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = question.promptZh,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Surface(
                    color = if (isReadingThisQuestion) {
                        AmberGold.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = if (isReadingThisQuestion) BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = if (isReadingThisQuestion) Icons.AutoMirrored.Filled.VolumeUp else Icons.Default.Headphones,
                            contentDescription = null,
                            tint = if (isReadingThisQuestion) AmberGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                isReadingThisQuestion -> "正在播报第 ${question.number} 题题目，请听题并选择答案"
                                isInQuestionsPhase -> "已进入题目播报阶段，请听题作答（作答后显示题干）"
                                else -> "真题模拟：题干不显示，播放完原文后将自动播报题目"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isReadingThisQuestion) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 4 Selectable Options
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEach { option ->
                    val isUserChoice = selectedOption == option.letter
                    val isRightChoice = option.letter == question.correctOption

                    val containerColor = when {
                        !hasAnswered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        isRightChoice -> EmeraldSuccess.copy(alpha = 0.14f)
                        isUserChoice && !isRightChoice -> CoralError.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                    }
                    val borderColor = when {
                        !hasAnswered -> MaterialTheme.colorScheme.outlineVariant
                        isRightChoice -> EmeraldSuccess
                        isUserChoice && !isRightChoice -> CoralError
                        else -> Color.Transparent
                    }
                    val badgeBg = when {
                        !hasAnswered -> MaterialTheme.colorScheme.surface
                        isRightChoice -> EmeraldSuccess
                        isUserChoice && !isRightChoice -> CoralError
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeFg = when {
                        hasAnswered && (isRightChoice || isUserChoice) -> Color.White
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = containerColor,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectOption(option.letter) }
                            .testTag("option_${question.id}_${option.letter}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(badgeBg)
                            ) {
                                Text(
                                    text = option.letter,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = badgeFg
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.textEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (hasAnswered && option.textZh.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = option.textZh,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Explanation, Key Vocab Chips (Offline Lookup), and AI Wrong Analysis
            if (hasAnswered) {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "答案解析",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = question.officialExplanationZh,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (question.keyVocabulary.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        question.keyVocabulary.forEach { word ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onWordClick(word, question.promptEn) }
                                    .testTag("key_vocab_chip_$word")
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // AI Wrong Answer Analysis Card when wrong
                if (!isCorrect) {
                    Spacer(Modifier.height(12.dp))
                    val aiSummary = wrongRecord?.aiAnalysis
                    if (!aiSummary.isNullOrBlank()) {
                        Surface(
                            color = OxfordIndigo.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "AI 错题深度剖析" +
                                            (wrongRecord.errorCategory?.let { " · $it" } ?: ""),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = AmberGold
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = aiSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!wrongRecord.aiKeyTrap.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "干扰陷阱：${wrongRecord.aiKeyTrap}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoralError
                                    )
                                }
                                if (!wrongRecord.aiListeningTip.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "提分技巧：${wrongRecord.aiListeningTip}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = onRequestAiAnalysis,
                            enabled = !isAnalyzing,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OxfordIndigo,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("request_ai_analysis_button")
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("AI 正在深度剖析错因…")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.action_ai_analyze))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Prev / Next Question Navigation inside this Track
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevQuestion,
                    enabled = localIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("prev_question_button")
                ) {
                    Text("上一题")
                }
                Button(
                    onClick = onNextQuestion,
                    enabled = localIndex < totalInTrack - 1 || hasNextTrack,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("next_question_button")
                ) {
                    Text(
                        text = if (localIndex < totalInTrack - 1) "下一题" else "下一段音频"
                    )
                }
            }
        }
    }
}

@Composable
private fun TranscriptLineRow(
    line: TranscriptLine,
    isActive: Boolean,
    isEvidence: Boolean,
    showZh: Boolean,
    canSeek: Boolean,
    onTapLine: () -> Unit,
    onWordClick: (String, String) -> Unit
) {
    val bgColor = when {
        isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        isEvidence -> EmeraldSuccess.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = if (isEvidence) BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (canSeek) Modifier.clickable(onClick = onTapLine) else Modifier)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = line.speaker,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isEvidence) {
                    Text(
                        text = "本题关键句",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldSuccess
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            ClickableWordText(
                text = line.textEn,
                onWordClick = onWordClick,
                style = MaterialTheme.typography.bodyMedium,
                textColor = MaterialTheme.colorScheme.onSurface
            )
            if (showZh && line.textZh.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = line.textZh,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Compact HD Official Audio Player Dock pinned cleanly at the bottom of PracticeScreen,
 * directly below the questions so the user never has to scroll past the player to read options.
 */
@Composable
private fun BottomOfficialAudioConsole(
    track: AudioTrack,
    audioState: AudioPlaybackState,
    onImportAudioClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleLoopLine: () -> Unit
) {
    Surface(
        color = OxfordIndigo,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bottom_official_audio_console")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            if (!audioState.hasAudioSource) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AudioFile,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "请导入「${track.title}」官方音频",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "已移除机器朗读 · 支持本地 MP3/M4A 或直连音频",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFBFDBFE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Button(
                        onClick = onImportAudioClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B),
                            contentColor = OxfordIndigo
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("console_import_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "导入音频",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            } else {
                // Header row: HD badge + filename + change audio button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = if (audioState.isInQuestionsPhase) {
                                Color(0xFFF59E0B).copy(alpha = 0.28f)
                            } else {
                                EmeraldSuccess.copy(alpha = 0.24f)
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = when {
                                    audioState.isInQuestionsPhase -> "播报题目"
                                    audioState.sourceType == AudioSourceType.BUNDLED_ASSET -> "原文播报"
                                    else -> "高清原声"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (audioState.isInQuestionsPhase) Color(0xFFFDE68A) else Color(0xFF6EE7B7),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = audioState.sourceDisplayName.ifBlank { track.title },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    TextButton(
                        onClick = onImportAudioClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("console_change_audio_button")
                    ) {
                        Text(
                            text = "更换音频",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }

                if (!audioState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = audioState.errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFDA4AF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Seek slider row
                val duration = audioState.totalDurationMs.coerceAtLeast(1L)
                val progressFraction = (audioState.currentPositionMs.toFloat() / duration.toFloat())
                    .coerceIn(0f, 1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatDurationMs(audioState.currentPositionMs),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Slider(
                        value = progressFraction,
                        onValueChange = { frac ->
                            onSeekTo((frac * duration.toFloat()).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFBBF24),
                            activeTrackColor = Color(0xFFFBBF24),
                            inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                    )
                    Text(
                        text = formatDurationMs(duration),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                // Controls row: Speed | -5s | Play/Pause | +5s | Loop
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(
                        onClick = onCycleSpeed,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("audio_speed_button")
                    ) {
                        Text(
                            text = "${audioState.playbackSpeed}x",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF93C5FD)
                        )
                    }

                    IconButton(
                        onClick = { onSeekBy(-5_000L) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("audio_rewind_5s_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay5,
                            contentDescription = "后退 5 秒",
                            tint = Color.White
                        )
                    }

                    Surface(
                        color = Color(0xFFF59E0B),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePlayPause)
                            .testTag("audio_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (audioState.isPreparing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = OxfordIndigo,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = OxfordIndigo,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { onSeekBy(5_000L) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("audio_forward_5s_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forward5,
                            contentDescription = "前进 5 秒",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onToggleLoopLine,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("audio_loop_line_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RepeatOne,
                            contentDescription = "单句循环",
                            tint = if (audioState.loopSingleLine) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}
