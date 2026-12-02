package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.audio.OfficialAudioPlayer
import com.example.data.AppPreferences
import com.example.data.CetAiService
import com.example.data.CetDictionary
import com.example.data.CetExamBank
import com.example.data.CetorLocalRepository
import com.example.data.local.CetorDatabase
import com.example.model.AudioTrack
import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.ui.components.WordLookupBottomSheet
import com.example.viewmodel.CetorViewModel
import com.example.viewmodel.UiState

private enum class CetorTab(val labelRes: Int) {
    LIBRARY(R.string.tab_library),
    MISTAKES(R.string.tab_mistakes),
    VOCAB(R.string.tab_vocab)
}

private data class ActiveTrackSession(
    val paper: ExamPaper,
    val track: AudioTrack,
    val initialQuestionId: String? = null,
    val initialAudioMs: Long = 0L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CetorApp() {
    val context = LocalContext.current

    // Synchronously ensure local 4-year exam bank & offline English-Chinese dictionary are loaded
    remember(context) {
        CetExamBank.ensureLoaded(context)
        CetDictionary.ensureLoaded(context)
        true
    }

    val viewModel: CetorViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val prefs = AppPreferences(app)
                val dao = CetorDatabase.getInstance(app).cetorDao()
                CetorViewModel(
                    repository = CetorLocalRepository(dao),
                    aiService = CetAiService(
                        apiKeyProvider = { prefs.getDeepSeekApiKey() },
                        modelProvider = { prefs.getDeepSeekModel() }
                    ),
                    appPreferences = prefs,
                    appContext = app.applicationContext
                )
            }
        }
    )

    val audioPlayer = remember(context) { OfficialAudioPlayer(context.applicationContext) }
    DisposableEffect(audioPlayer) {
        onDispose {
            audioPlayer.release()
        }
    }

    val progressState by viewModel.examProgressState.collectAsStateWithLifecycle()
    val wrongAnswersState by viewModel.wrongAnswersState.collectAsStateWithLifecycle()
    val vocabBookState by viewModel.vocabBookState.collectAsStateWithLifecycle()
    val audioSourcesMap by viewModel.trackAudioSourcesState.collectAsStateWithLifecycle()
    val wordLookupState by viewModel.wordLookupState.collectAsStateWithLifecycle()
    val analyzingRecordIds by viewModel.analyzingRecordIds.collectAsStateWithLifecycle()
    val overallDiagnosisState by viewModel.overallDiagnosisState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val deepSeekApiKey by viewModel.deepSeekApiKeyState.collectAsStateWithLifecycle()
    val deepSeekModel by viewModel.deepSeekModelState.collectAsStateWithLifecycle()
    val isTestingDeepSeek by viewModel.isTestingDeepSeekState.collectAsStateWithLifecycle()
    val autoUpdateEnabled by viewModel.autoUpdateEnabledState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()

    // Automatically check GitHub Releases on launch and download updates in background if enabled
    LaunchedEffect(Unit) {
        viewModel.checkForGitHubUpdates(silent = true)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    var activeTab by remember { mutableStateOf(CetorTab.LIBRARY) }
    var selectedExamLevel by remember { mutableStateOf<ExamLevel?>(null) }
    var selectedPaper by remember { mutableStateOf<ExamPaper?>(null) }
    var activeSession by remember { mutableStateOf<ActiveTrackSession?>(null) }

    val progressMap = (progressState as? UiState.Success)?.data ?: emptyMap()
    val wrongList = (wrongAnswersState as? UiState.Success)?.data ?: emptyList()
    val wrongMap = remember(wrongList) { wrongList.associateBy { it.id } }
    val unmasteredWrongCount = remember(wrongList) { wrongList.count { !it.mastered } }
    val vocabList = (vocabBookState as? UiState.Success)?.data ?: emptyList()
    val savedWordsLower = remember(vocabList) { vocabList.map { it.word.lowercase() }.toSet() }

    Box(modifier = Modifier.fillMaxSize()) {
        val session = activeSession
        val detailPaper = selectedPaper

        when {
            session != null -> {
                PracticeScreen(
                    paper = session.paper,
                    track = session.track,
                    initialQuestionId = session.initialQuestionId,
                    initialAudioPositionMs = session.initialAudioMs,
                    savedProgress = progressMap[session.paper.id],
                    audioSource = audioSourcesMap[session.track.id],
                    wrongRecordsMap = wrongMap,
                    analyzingRecordIds = analyzingRecordIds,
                    audioPlayer = audioPlayer,
                    onWordClick = { word, sentence ->
                        viewModel.lookupWord(word, sentence, session.paper.title)
                    },
                    onSubmitAnswer = { track, question, selectedOption, answersMap, globalQIdx, audioMs ->
                        viewModel.submitAnswer(
                            paper = session.paper,
                            track = track,
                            question = question,
                            selectedOption = selectedOption,
                            updatedAnswersMap = answersMap,
                            globalQuestionIndex = globalQIdx,
                            audioPositionMs = audioMs
                        )
                    },
                    onSaveResumeCursor = { track, answersMap, globalQIdx, audioMs ->
                        viewModel.saveResumeCursor(
                            paper = session.paper,
                            track = track,
                            answersMap = answersMap,
                            globalQuestionIndex = globalQIdx,
                            audioPositionMs = audioMs
                        )
                    },
                    onRequestAiAnalysis = { track, question, selectedOption ->
                        viewModel.analyzeWrongAnswer(
                            paper = session.paper,
                            track = track,
                            question = question,
                            selectedOption = selectedOption
                        )
                    },
                    onBindTrackLocalAudio = { track, uriStr, name ->
                        viewModel.bindTrackAudioLocal(track, uriStr, name)
                    },
                    onBindTrackAudioUrl = { track, url ->
                        viewModel.bindTrackAudioUrl(track, url)
                    },
                    onRemoveTrackAudio = { track ->
                        viewModel.removeTrackAudio(track)
                    },
                    onSwitchTrack = { newTrack ->
                        activeSession = ActiveTrackSession(
                            paper = session.paper,
                            track = newTrack,
                            initialQuestionId = null,
                            initialAudioMs = 0L
                        )
                    },
                    onNavigateBack = {
                        activeSession = null
                    }
                )
            }

            detailPaper != null -> {
                ExamPaperDetailScreen(
                    paper = detailPaper,
                    savedProgress = progressMap[detailPaper.id],
                    audioSourcesMap = audioSourcesMap,
                    onOpenTrack = { track ->
                        activeSession = ActiveTrackSession(
                            paper = detailPaper,
                            track = track,
                            initialQuestionId = null,
                            initialAudioMs = 0L
                        )
                    },
                    onBindTrackLocalAudio = { track, uriStr, name ->
                        viewModel.bindTrackAudioLocal(track, uriStr, name)
                    },
                    onBindTrackAudioUrl = { track, url ->
                        viewModel.bindTrackAudioUrl(track, url)
                    },
                    onBatchBindSectionAudio = { section, pickedFiles ->
                        viewModel.batchBindSectionAudio(detailPaper, section, pickedFiles)
                    },
                    onRemoveTrackAudio = { track ->
                        viewModel.removeTrackAudio(track)
                    },
                    onResetPaper = {
                        viewModel.resetExamProgress(detailPaper.id)
                    },
                    onNavigateBack = {
                        selectedPaper = null
                    }
                )
            }

            else -> {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_cetor_icon_art),
                                        contentDescription = stringResource(R.string.cd_app_logo),
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = activeTab == CetorTab.LIBRARY,
                                onClick = {
                                    if (activeTab == CetorTab.LIBRARY) {
                                        selectedExamLevel = null
                                        selectedPaper = null
                                    } else {
                                        activeTab = CetorTab.LIBRARY
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == CetorTab.LIBRARY) {
                                            Icons.Filled.Headphones
                                        } else {
                                            Icons.Outlined.Headphones
                                        },
                                        contentDescription = stringResource(R.string.tab_library)
                                    )
                                },
                                label = { Text(stringResource(R.string.tab_library)) },
                                modifier = Modifier.testTag("nav_tab_library")
                            )

                            NavigationBarItem(
                                selected = activeTab == CetorTab.MISTAKES,
                                onClick = { activeTab = CetorTab.MISTAKES },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (unmasteredWrongCount > 0) {
                                                Badge { Text("$unmasteredWrongCount") }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (activeTab == CetorTab.MISTAKES) {
                                                Icons.Filled.Psychology
                                            } else {
                                                Icons.Outlined.Psychology
                                            },
                                            contentDescription = stringResource(R.string.tab_mistakes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(R.string.tab_mistakes)) },
                                modifier = Modifier.testTag("nav_tab_mistakes")
                            )

                            NavigationBarItem(
                                selected = activeTab == CetorTab.VOCAB,
                                onClick = { activeTab = CetorTab.VOCAB },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == CetorTab.VOCAB) {
                                            Icons.Filled.Bookmark
                                        } else {
                                            Icons.Outlined.BookmarkBorder
                                        },
                                        contentDescription = stringResource(R.string.tab_vocab)
                                    )
                                },
                                label = { Text(stringResource(R.string.tab_vocab)) },
                                modifier = Modifier.testTag("nav_tab_vocab")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (activeTab) {
                            CetorTab.LIBRARY -> ExamLibraryScreen(
                                selectedLevel = selectedExamLevel,
                                onSelectLevel = { selectedExamLevel = it },
                                progressState = progressState,
                                audioSourcesMap = audioSourcesMap,
                                unmasteredMistakeCount = unmasteredWrongCount,
                                vocabCount = vocabList.size,
                                deepSeekApiKey = deepSeekApiKey,
                                deepSeekModel = deepSeekModel,
                                isTestingDeepSeek = isTestingDeepSeek,
                                onSaveDeepSeekConfig = { key, model ->
                                    viewModel.saveDeepSeekConfig(key, model)
                                },
                                onClearDeepSeekKey = { viewModel.clearDeepSeekApiKey() },
                                onTestDeepSeek = { key, model ->
                                    viewModel.testDeepSeekConnection(key, model)
                                },
                                autoUpdateEnabled = autoUpdateEnabled,
                                updateState = updateState,
                                onToggleAutoUpdate = { viewModel.setAutoUpdateEnabled(it) },
                                onCheckUpdate = { viewModel.checkForGitHubUpdates(silent = false) },
                                onDownloadUpdate = { release ->
                                    viewModel.downloadUpdateInBackground(release, silent = false)
                                },
                                onInstallUpdate = { viewModel.installReadyUpdate(context) },
                                onOpenPaperDetail = { paper ->
                                    selectedPaper = paper
                                },
                                onResumeTrack = { paper, track, questionId, resumeMs ->
                                    selectedPaper = paper
                                    activeSession = ActiveTrackSession(
                                        paper = paper,
                                        track = track,
                                        initialQuestionId = questionId,
                                        initialAudioMs = resumeMs
                                    )
                                }
                            )

                            CetorTab.MISTAKES -> MistakesScreen(
                                wrongAnswersState = wrongAnswersState,
                                analyzingRecordIds = analyzingRecordIds,
                                overallDiagnosisState = overallDiagnosisState,
                                onAnalyzeSingle = { record ->
                                    viewModel.analyzeWrongRecordById(record)
                                },
                                onGenerateOverallDiagnosis = { list ->
                                    viewModel.generateOverallDiagnosis(list)
                                },
                                onToggleMastered = { id, mastered ->
                                    viewModel.toggleWrongAnswerMastered(id, mastered)
                                },
                                onDeleteRecord = { id ->
                                    viewModel.deleteWrongAnswer(id)
                                },
                                onJumpToQuestion = { paper, track, questionId ->
                                    selectedPaper = paper
                                    activeSession = ActiveTrackSession(
                                        paper = paper,
                                        track = track,
                                        initialQuestionId = questionId,
                                        initialAudioMs = 0L
                                    )
                                },
                                onWordClick = { word, sentence ->
                                    viewModel.lookupWord(word, sentence, "错题复盘")
                                }
                            )

                            CetorTab.VOCAB -> VocabScreen(
                                vocabState = vocabBookState,
                                onLookupWord = { word ->
                                    viewModel.lookupWord(word, null, "离线词典查词")
                                },
                                onSaveDefinition = { definition ->
                                    viewModel.saveWordToVocabBook(definition, "离线词典检索")
                                },
                                onToggleMastered = { id, mastered ->
                                    viewModel.toggleVocabMastered(id, mastered)
                                },
                                onDeleteWord = { id ->
                                    viewModel.deleteVocabEntry(id)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Snackbar overlay when inside PracticeScreen or ExamPaperDetailScreen
        if (session != null || detailPaper != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            ) {
                SnackbarHost(hostState = snackbarHostState)
            }
        }

        WordLookupBottomSheet(
            state = wordLookupState,
            savedWordsLower = savedWordsLower,
            onDismiss = { viewModel.dismissWordLookup() },
            onSaveToVocab = { def, source -> viewModel.saveWordToVocabBook(def, source) }
        )
    }
}
