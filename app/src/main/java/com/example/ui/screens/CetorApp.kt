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
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.audio.ListeningAudioPlayer
import com.example.data.CetAiService
import com.example.data.CetorFirestoreRepository
import com.example.firebase.authStateFlow
import com.example.firebase.signOut
import com.example.model.ExamPaper
import com.example.ui.components.WordLookupBottomSheet
import com.example.viewmodel.CetorViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class CetorTab(val labelRes: Int) {
    LIBRARY(R.string.tab_library),
    MISTAKES(R.string.tab_mistakes),
    VOCAB(R.string.tab_vocab)
}

private data class ActivePracticeSession(
    val paper: ExamPaper,
    val initialQuestionIndex: Int,
    val initialAudioMs: Long
)

@Composable
fun CetorApp() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* authStateFlow updates automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedCetorShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: user.email ?: "CETor 考生"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedCetorShell(
    currentUserId: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CetorViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CetorViewModel(
                    repository = CetorFirestoreRepository(db),
                    aiService = CetAiService(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val audioPlayer = remember(context) { ListeningAudioPlayer(context) }
    DisposableEffect(audioPlayer) {
        onDispose {
            audioPlayer.release()
        }
    }

    val progressState by viewModel.examProgressState.collectAsStateWithLifecycle()
    val wrongAnswersState by viewModel.wrongAnswersState.collectAsStateWithLifecycle()
    val vocabBookState by viewModel.vocabBookState.collectAsStateWithLifecycle()
    val wordLookupState by viewModel.wordLookupState.collectAsStateWithLifecycle()
    val analyzingRecordIds by viewModel.analyzingRecordIds.collectAsStateWithLifecycle()
    val overallDiagnosisState by viewModel.overallDiagnosisState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    var activeTab by remember { mutableStateOf(CetorTab.LIBRARY) }
    var activeSession by remember { mutableStateOf<ActivePracticeSession?>(null) }

    val progressMap = (progressState as? UiState.Success)?.data ?: emptyMap()
    val wrongList = (wrongAnswersState as? UiState.Success)?.data ?: emptyList()
    val wrongMap = remember(wrongList) { wrongList.associateBy { it.id } }
    val unmasteredWrongCount = remember(wrongList) { wrongList.count { !it.mastered } }
    val vocabList = (vocabBookState as? UiState.Success)?.data ?: emptyList()
    val savedWordsLower = remember(vocabList) { vocabList.map { it.word.lowercase() }.toSet() }

    Box(modifier = Modifier.fillMaxSize()) {
        val session = activeSession
        if (session != null) {
            PracticeScreen(
                paper = session.paper,
                initialQuestionIndex = session.initialQuestionIndex,
                initialAudioPositionMs = session.initialAudioMs,
                savedProgress = progressMap[session.paper.id],
                wrongRecordsMap = wrongMap,
                analyzingRecordIds = analyzingRecordIds,
                audioPlayer = audioPlayer,
                onWordClick = { word, sentence ->
                    viewModel.lookupWord(word, sentence, session.paper.title)
                },
                onSubmitAnswer = { section, question, selectedOption, answersMap, qIdx, audioMs ->
                    viewModel.submitAnswer(
                        paper = session.paper,
                        section = section,
                        question = question,
                        selectedOption = selectedOption,
                        updatedAnswersMap = answersMap,
                        questionIndex = qIdx,
                        audioPositionMs = audioMs
                    )
                },
                onSaveResumeCursor = { answersMap, qIdx, sectionTitle, audioMs ->
                    viewModel.saveResumeCursor(
                        paper = session.paper,
                        answersMap = answersMap,
                        questionIndex = qIdx,
                        sectionTitle = sectionTitle,
                        audioPositionMs = audioMs
                    )
                },
                onRequestAiAnalysis = { section, question, selectedOption ->
                    viewModel.analyzeWrongAnswer(
                        paper = session.paper,
                        section = section,
                        question = question,
                        selectedOption = selectedOption
                    )
                },
                onResetPaper = { viewModel.resetExamProgress(session.paper.id) },
                onNavigateBack = { activeSession = null }
            )
        } else {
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
                        actions = {
                            IconButton(
                                onClick = {
                                    audioPlayer.pause()
                                    signOut(credentialManager, scope)
                                },
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "${stringResource(R.string.cd_sign_out)} ($userDisplayName)"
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
                            onClick = { activeTab = CetorTab.LIBRARY },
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
                            progressState = progressState,
                            unmasteredMistakeCount = unmasteredWrongCount,
                            vocabCount = vocabList.size,
                            onOpenPaper = { paper, resumeIdx, resumeMs ->
                                activeSession = ActivePracticeSession(
                                    paper = paper,
                                    initialQuestionIndex = resumeIdx,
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
                            onJumpToQuestion = { paper, qIdx ->
                                activeSession = ActivePracticeSession(
                                    paper = paper,
                                    initialQuestionIndex = qIdx,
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
                                viewModel.lookupWord(word, null, "生词本查词")
                            },
                            onPronounceWord = { word ->
                                audioPlayer.speakWord(word)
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

        // Shared Instant Tap-to-Lookup Dictionary Bottom Sheet (available on every screen)
        WordLookupBottomSheet(
            state = wordLookupState,
            savedWordsLower = savedWordsLower,
            onDismiss = { viewModel.dismissWordLookup() },
            onPronounce = { word -> audioPlayer.speakWord(word) },
            onSaveToVocab = { def, source -> viewModel.saveWordToVocabBook(def, source) },
            onEnhanceWithAi = { viewModel.enhanceCurrentWordWithAi() },
            onRetryLookup = { word, sentence, source ->
                viewModel.lookupWord(word, sentence, source)
            }
        )
    }
}
