package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.ListeningAudioPlayer
import com.example.model.ExamPaper
import com.example.model.ExamProgress
import com.example.model.ListeningQuestion
import com.example.model.ListeningSection
import com.example.model.WrongAnswerRecord
import com.example.ui.components.ClickableWordText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OxfordIndigo
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    paper: ExamPaper,
    initialQuestionIndex: Int,
    initialAudioPositionMs: Long,
    savedProgress: ExamProgress?,
    wrongRecordsMap: Map<String, WrongAnswerRecord>,
    analyzingRecordIds: Set<String>,
    audioPlayer: ListeningAudioPlayer,
    onWordClick: (word: String, contextSentence: String) -> Unit,
    onSubmitAnswer: (
        section: ListeningSection,
        question: ListeningQuestion,
        selectedOption: String,
        answersMap: Map<String, String>,
        questionIndex: Int,
        audioPositionMs: Long
    ) -> Unit,
    onSaveResumeCursor: (
        answersMap: Map<String, String>,
        questionIndex: Int,
        sectionTitle: String,
        audioPositionMs: Long
    ) -> Unit,
    onRequestAiAnalysis: (ListeningSection, ListeningQuestion, String) -> Unit,
    onResetPaper: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val allQuestions = remember(paper) { paper.allQuestions }
    var currentQuestionIndex by remember(paper.id) {
        mutableIntStateOf(initialQuestionIndex.coerceIn(0, (allQuestions.size - 1).coerceAtLeast(0)))
    }

    val localAnswers = remember(paper.id) {
        mutableStateMapOf<String, String>().apply {
            savedProgress?.answersMap?.let { putAll(it) }
        }
    }

    // Keep local map hydrated when Firestore progress arrives or resets
    LaunchedEffect(savedProgress?.answersMap) {
        val remote = savedProgress?.answersMap
        if (remote != null) {
            remote.forEach { (k, v) -> localAnswers[k] = v }
        }
    }

    var showTranscript by remember { mutableStateOf(true) }
    var showChineseTranslation by remember { mutableStateOf(false) }
    var optionWordLookupMode by remember { mutableStateOf(false) }

    val currentQuestion = allQuestions.getOrElse(currentQuestionIndex) { allQuestions.first() }
    val currentSection = remember(paper, currentQuestion.sectionId) {
        paper.sections.firstOrNull { it.id == currentQuestion.sectionId } ?: paper.sections.first()
    }

    val audioState by audioPlayer.state.collectAsStateWithLifecycle()

    // Load section transcript into audio player whenever section changes
    var loadedSectionId by remember(paper.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(currentSection.id) {
        val isInitialLoad = loadedSectionId == null
        loadedSectionId = currentSection.id
        val resumeMs = if (isInitialLoad) initialAudioPositionMs else 0L
        audioPlayer.loadTranscript(currentSection.transcript, resumePositionMs = resumeMs)
    }

    // Pause audio on exit
    DisposableEffect(Unit) {
        onDispose {
            audioPlayer.pause()
        }
    }

    fun exitAndSaveCursor() {
        audioPlayer.pause()
        onSaveResumeCursor(
            localAnswers.toMap(),
            currentQuestionIndex,
            currentSection.title,
            audioState.currentPositionMs
        )
        onNavigateBack()
    }

    BackHandler {
        exitAndSaveCursor()
    }

    val selectedOption = localAnswers[currentQuestion.id]
    val isAnswered = selectedOption != null
    val isCorrect = selectedOption == currentQuestion.correctOption
    val wrongRecordId = "${paper.id}_${currentQuestion.id}".lowercase()
    val wrongRecord = wrongRecordsMap[wrongRecordId]
    val isAnalyzingAi = analyzingRecordIds.contains(wrongRecordId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = paper.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${paper.level.badgeText} · 已完成 ${localAnswers.size}/${allQuestions.size} 题",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { exitAndSaveCursor() },
                        modifier = Modifier.testTag("practice_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            localAnswers.clear()
                            currentQuestionIndex = 0
                            audioPlayer.loadTranscript(paper.sections.first().transcript, 0L)
                            onResetPaper()
                        },
                        modifier = Modifier.testTag("reset_paper_button")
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
        },
        bottomBar = {
            PracticeBottomNavigator(
                allQuestions = allQuestions,
                currentIndex = currentQuestionIndex,
                answersMap = localAnswers,
                onSelectQuestion = { nextIdx ->
                    val nextQ = allQuestions[nextIdx]
                    val nextSec = paper.sections.firstOrNull { it.id == nextQ.sectionId } ?: currentSection
                    currentQuestionIndex = nextIdx
                    onSaveResumeCursor(
                        localAnswers.toMap(),
                        nextIdx,
                        nextSec.title,
                        audioState.currentPositionMs
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Section Switcher Pills
            item(key = "section_switcher") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(paper.sections) { _, section ->
                        val isCurrentSec = section.id == currentSection.id
                        FilterChip(
                            selected = isCurrentSec,
                            onClick = {
                                val firstIdx = allQuestions.indexOfFirst { it.sectionId == section.id }
                                if (firstIdx >= 0) {
                                    currentQuestionIndex = firstIdx
                                    onSaveResumeCursor(
                                        localAnswers.toMap(),
                                        firstIdx,
                                        section.title,
                                        0L
                                    )
                                }
                            },
                            label = { Text(section.title) },
                            modifier = Modifier.testTag("section_chip_${section.id}")
                        )
                    }
                }
            }

            // 2. Studio Audio Console
            item(key = "audio_console") {
                StudioAudioConsole(
                    section = currentSection,
                    audioState = audioState,
                    onTogglePlayPause = { audioPlayer.togglePlayPause() },
                    onSkipPrev = { audioPlayer.skipLine(-1) },
                    onSkipNext = { audioPlayer.skipLine(1) },
                    onSeekFraction = { audioPlayer.seekToFraction(it) },
                    onSpeedChange = { audioPlayer.setPlaybackSpeed(it) },
                    onToggleLoop = { audioPlayer.toggleLoopSingleLine() }
                )
            }

            // 3. Question Card with Tappable Words & Options
            item(key = "question_card") {
                QuestionPracticeCard(
                    question = currentQuestion,
                    selectedOption = selectedOption,
                    showChineseTranslation = showChineseTranslation,
                    optionWordLookupMode = optionWordLookupMode,
                    onToggleOptionLookupMode = { optionWordLookupMode = !optionWordLookupMode },
                    onWordClick = onWordClick,
                    onSelectOption = { letter ->
                        localAnswers[currentQuestion.id] = letter
                        onSubmitAnswer(
                            currentSection,
                            currentQuestion,
                            letter,
                            localAnswers.toMap(),
                            currentQuestionIndex,
                            audioState.currentPositionMs
                        )
                    }
                )
            }

            // 4. Instant Feedback & AI Wrong-Answer Analysis Card
            if (isAnswered) {
                item(key = "feedback_card") {
                    AnswerFeedbackAndAiCard(
                        question = currentQuestion,
                        selectedOption = selectedOption!!,
                        isCorrect = isCorrect,
                        wrongRecord = wrongRecord,
                        isAnalyzingAi = isAnalyzingAi,
                        onRequestAiAnalysis = {
                            onRequestAiAnalysis(currentSection, currentQuestion, selectedOption)
                        },
                        onWordClick = onWordClick
                    )
                }
            }

            // 5. Interactive Bilingual Transcript (Tap any word to look up!)
            item(key = "transcript_panel") {
                TranscriptPanelCard(
                    section = currentSection,
                    currentLineIndex = audioState.currentLineIndex,
                    isPlaying = audioState.isPlaying,
                    showTranscript = showTranscript,
                    showChineseTranslation = showChineseTranslation,
                    evidenceLineId = if (isAnswered) currentQuestion.evidenceLineId else null,
                    highlightWords = currentQuestion.keyVocabulary.map { it.lowercase() }.toSet(),
                    onToggleTranscript = { showTranscript = !showTranscript },
                    onToggleTranslation = { showChineseTranslation = !showChineseTranslation },
                    onPlayLine = { lineIdx -> audioPlayer.playFromLine(lineIdx) },
                    onWordClick = onWordClick
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StudioAudioConsole(
    section: ListeningSection,
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleLoop: () -> Unit
) {
    val speeds = remember { listOf(0.75f, 1.0f, 1.2f, 1.5f) }
    val progressFraction = if (audioState.totalDurationMs > 0L) {
        (audioState.currentPositionMs.toFloat() / audioState.totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = OxfordIndigo),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(OxfordIndigo, Color(0xFF1E3460))
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = section.subtitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        val speakerBadge = audioState.currentSpeaker.ifBlank { section.kind.labelZh }
                        Text(
                            text = if (audioState.isFallbackTimerMode) {
                                "$speakerBadge · 同步字幕精听模式"
                            } else {
                                "$speakerBadge · 第 ${audioState.currentLineIndex + 1}/${section.transcript.size} 句"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF93C5FD)
                        )
                    }

                    AudioWaveformBars(
                        isPlaying = audioState.isPlaying,
                        modifier = Modifier
                            .width(44.dp)
                            .height(22.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Slider(
                    value = progressFraction,
                    onValueChange = onSeekFraction,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFBBF24),
                        activeTrackColor = Color(0xFFFBBF24),
                        inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDurationMs(audioState.currentPositionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = formatDurationMs(audioState.totalDurationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Loop single sentence toggle
                    IconButton(
                        onClick = onToggleLoop,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("loop_sentence_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RepeatOne,
                            contentDescription = "单句循环精听",
                            tint = if (audioState.loopSingleLine) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.65f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = onSkipPrev,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("prev_sentence_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = stringResource(R.string.cd_prev_sentence),
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Surface(
                            color = Color(0xFFF59E0B),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("play_pause_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = OxfordIndigo,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onSkipNext,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("next_sentence_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = stringResource(R.string.cd_next_sentence),
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Speed cycle chip
                    val nextSpeed = speeds[(speeds.indexOfFirst { it == audioState.playbackSpeed } + 1) % speeds.size]
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSpeedChange(nextSpeed) }
                            .testTag("playback_speed_button")
                    ) {
                        Text(
                            text = "${audioState.playbackSpeed}x",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioWaveformBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    Canvas(modifier = modifier) {
        val barCount = 5
        val spacing = size.width / (barCount * 2f)
        val barWidth = spacing
        for (i in 0 until barCount) {
            val amplitude = if (isPlaying) {
                0.35f + 0.65f * ((sin(phase + i * 1.15f) + 1f) / 2f)
            } else {
                0.28f + (i % 2) * 0.14f
            }
            val barHeight = size.height * amplitude
            val left = i * (barWidth + spacing) + spacing * 0.5f
            val top = (size.height - barHeight) / 2f
            drawRoundRect(
                color = if (isPlaying) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.45f),
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

@Composable
private fun QuestionPracticeCard(
    question: ListeningQuestion,
    selectedOption: String?,
    showChineseTranslation: Boolean,
    optionWordLookupMode: Boolean,
    onToggleOptionLookupMode: () -> Unit,
    onWordClick: (String, String) -> Unit,
    onSelectOption: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Question ${question.number}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFamily
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                FilterChip(
                    selected = optionWordLookupMode,
                    onClick = onToggleOptionLookupMode,
                    label = { Text(if (optionWordLookupMode) "选项点词查义：开" else "选项点词查义") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("toggle_option_lookup_mode")
                )
            }

            Spacer(Modifier.height(12.dp))

            ClickableWordText(
                text = question.promptEn,
                onWordClick = onWordClick,
                style = MaterialTheme.typography.titleMedium,
                textColor = MaterialTheme.colorScheme.onSurface,
                highlightKeyWords = question.keyVocabulary.map { it.lowercase() }.toSet()
            )

            AnimatedVisibility(visible = showChineseTranslation || selectedOption != null) {
                Text(
                    text = question.promptZh,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEach { option ->
                    val isSelected = selectedOption == option.letter
                    val isRightOption = option.letter == question.correctOption
                    val showEval = selectedOption != null

                    val containerColor = when {
                        showEval && isRightOption -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                        showEval && isSelected && !isRightOption -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }

                    val borderColor = when {
                        showEval && isRightOption -> EmeraldSuccess
                        showEval && isSelected && !isRightOption -> CoralError
                        isSelected -> CobaltAccent
                        else -> Color.Transparent
                    }

                    Surface(
                        color = containerColor,
                        shape = RoundedCornerShape(16.dp),
                        border = if (borderColor != Color.Transparent) BorderStroke(1.5.dp, borderColor) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !optionWordLookupMode) {
                                onSelectOption(option.letter)
                            }
                            .testTag("option_${question.id}_${option.letter}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            showEval && isRightOption -> EmeraldSuccess
                                            showEval && isSelected && !isRightOption -> CoralError
                                            isSelected -> CobaltAccent
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.letter,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = if (isSelected || (showEval && isRightOption)) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                if (optionWordLookupMode) {
                                    ClickableWordText(
                                        text = option.textEn,
                                        onWordClick = onWordClick,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textColor = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Text(
                                        text = option.textEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (showChineseTranslation || showEval) {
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
        }
    }
}

@Composable
private fun AnswerFeedbackAndAiCard(
    question: ListeningQuestion,
    selectedOption: String,
    isCorrect: Boolean,
    wrongRecord: WrongAnswerRecord?,
    isAnalyzingAi: Boolean,
    onRequestAiAnalysis: () -> Unit,
    onWordClick: (String, String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = if (isCorrect) EmeraldSuccess else CoralError,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isCorrect) {
                        "回答正确！正确答案：${question.correctOption}"
                    } else {
                        "误选 $selectedOption · 正确答案：${question.correctOption}（已记入错题本）"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCorrect) EmeraldSuccess else CoralError
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "考点解析：${question.officialExplanationZh}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (question.keyVocabulary.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "核心词(点查):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    question.keyVocabulary.forEach { word ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onWordClick(word, question.promptEn) }
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // AI Intelligent Wrong-Answer Analysis section
            if (!isCorrect) {
                Spacer(Modifier.height(14.dp))
                val hasAiAnalysis = !wrongRecord?.aiAnalysis.isNullOrBlank()
                if (hasAiAnalysis && wrongRecord != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "AI 智能错题剖析",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (!wrongRecord.errorCategory.isNullOrBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = wrongRecord.errorCategory,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = wrongRecord.aiAnalysis.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!wrongRecord.aiKeyTrap.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "干扰项陷阱：${wrongRecord.aiKeyTrap}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralError
                                )
                            }
                            if (!wrongRecord.aiListeningTip.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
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
                        enabled = !isAnalyzingAi,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OxfordIndigo,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("practice_ai_analyze_button")
                    ) {
                        if (isAnalyzingAi) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("AI 正在比对原文与干扰项…")
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_ai_analyze))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TranscriptPanelCard(
    section: ListeningSection,
    currentLineIndex: Int,
    isPlaying: Boolean,
    showTranscript: Boolean,
    showChineseTranslation: Boolean,
    evidenceLineId: String?,
    highlightWords: Set<String>,
    onToggleTranscript: () -> Unit,
    onToggleTranslation: () -> Unit,
    onPlayLine: (Int) -> Unit,
    onWordClick: (String, String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "听力原文精听",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onToggleTranslation,
                        modifier = Modifier.testTag("toggle_bilingual_button")
                    ) {
                        Text(if (showChineseTranslation) "隐藏译文" else "双语译文")
                    }
                    TextButton(
                        onClick = onToggleTranscript,
                        modifier = Modifier.testTag("toggle_transcript_button")
                    ) {
                        Icon(
                            imageVector = if (showTranscript) Icons.Default.VisibilityOff else Icons.Default.Subtitles,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (showTranscript) "盲听" else "显示原文")
                    }
                }
            }

            if (showTranscript) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "点按下方任意英文单词即可快速查释义，点左侧播放键单句精听",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    section.transcript.forEachIndexed { idx, line ->
                        val isActiveLine = idx == currentLineIndex
                        val isEvidence = evidenceLineId != null && line.id == evidenceLineId

                        val bgColor = when {
                            isEvidence -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            isActiveLine -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }

                        Surface(
                            color = bgColor,
                            shape = RoundedCornerShape(14.dp),
                            border = if (isActiveLine && isPlaying) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                IconButton(
                                    onClick = { onPlayLine(idx) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isActiveLine) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .testTag("play_line_${line.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "播放本句",
                                        tint = if (isActiveLine) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = line.speaker,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = formatDurationMs(line.startMs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isEvidence) {
                                            Surface(
                                                color = EmeraldSuccess,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "答案依据句",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))

                                    ClickableWordText(
                                        text = line.textEn,
                                        onWordClick = onWordClick,
                                        style = MaterialTheme.typography.bodyLarge,
                                        textColor = MaterialTheme.colorScheme.onSurface,
                                        highlightKeyWords = highlightWords
                                    )

                                    if (showChineseTranslation) {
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
                    }
                }
            } else {
                Text(
                    text = "当前处于盲听训练模式，先专注听录音作答，完成后点击“显示原文”核对细节。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun PracticeBottomNavigator(
    allQuestions: List<ListeningQuestion>,
    currentIndex: Int,
    answersMap: Map<String, String>,
    onSelectQuestion: (Int) -> Unit
) {
    Surface(
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { if (currentIndex > 0) onSelectQuestion(currentIndex - 1) },
                enabled = currentIndex > 0,
                modifier = Modifier.testTag("prev_question_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "上一题")
            }

            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                itemsIndexed(allQuestions) { idx, q ->
                    val ans = answersMap[q.id]
                    val isCurrent = idx == currentIndex
                    val bg = when {
                        isCurrent -> CobaltAccent
                        ans == null -> MaterialTheme.colorScheme.surfaceVariant
                        ans == q.correctOption -> EmeraldSuccess
                        else -> CoralError
                    }
                    val fg = if (isCurrent || ans != null) Color.White else MaterialTheme.colorScheme.onSurface

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { onSelectQuestion(idx) }
                            .testTag("question_dot_${q.number}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${q.number}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = fg
                        )
                    }
                }
            }

            IconButton(
                onClick = { if (currentIndex < allQuestions.lastIndex) onSelectQuestion(currentIndex + 1) },
                enabled = currentIndex < allQuestions.lastIndex,
                modifier = Modifier.testTag("next_question_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "下一题")
            }
        }
    }
}
