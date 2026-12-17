package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.AppUpdateStatus
import com.example.core.BlokysAutoUpdateManager
import com.example.core.LocalScreenTimeStore
import com.example.core.NetworkStatusObserver
import com.example.core.configureAppCheck
import com.example.core.isRestActive
import com.example.data.local.OFFLINE_LOCAL_UID
import com.example.data.local.OfflineBlokysStore
import com.example.data.model.normalizeSupportedLanguage
import com.example.data.repository.AcilAiRepository
import com.example.data.repository.BlokysRepository
import com.example.data.repository.configureBlokysFirestore
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.ProfileSetupScreen
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutWithCredentialManager
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.SkyGradientBackground
import com.example.ui.components.StreakCelebrationDialog
import com.example.ui.screens.AccountSettingsScreen
import com.example.ui.screens.AcilChatScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsAndGroupChatScreen
import com.example.ui.screens.QuizzScreen
import com.example.ui.screens.RestLockoutOverlay
import com.example.ui.screens.RewardScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WalkthroughScreen
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysTheme
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.rememberBlokysStrings
import com.example.ui.viewmodel.BlokysViewModel
import com.example.ui.viewmodel.ResourceState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object BlokysRoutes {
    const val HOME = "home"
    const val QUESTS = "quests"
    const val QUIZZ = "quizz"
    const val FLASHCARDS = "flashcards"
    const val WALKTHROUGH = "walkthrough"
    const val SHOP = "shop"
    const val REWARD = "reward"
    const val ACIL_CHAT = "acil_chat"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    private var autoUpdateManager: BlokysAutoUpdateManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Initialize automatic Play Core in-app updater and check immediately on launch
        val updater = BlokysAutoUpdateManager(this).also {
            autoUpdateManager = it
            it.checkAndApplyAutoUpdates(userInitiated = false)
        }

        enableEdgeToEdge()
        setContent {
            BlokysTheme {
                val updateStatus by updater.status.collectAsStateWithLifecycle()
                BlokysRootApp(
                    autoUpdateStatus = updateStatus,
                    onCheckForUpdateNow = { updater.checkAndApplyAutoUpdates(userInitiated = true) },
                    onInstallReadyUpdate = { updater.completeAndInstallUpdate() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        autoUpdateManager?.onHostResume()
    }

    override fun onDestroy() {
        autoUpdateManager?.release()
        super.onDestroy()
    }
}

@Composable
fun BlokysRootApp(
    autoUpdateStatus: AppUpdateStatus = AppUpdateStatus.Idle,
    onCheckForUpdateNow: () -> Unit = {},
    onInstallReadyUpdate: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val offlineStore = remember(context) { OfflineBlokysStore(context.applicationContext) }
    val networkObserver = remember(context) { NetworkStatusObserver(context.applicationContext) }

    DisposableEffect(networkObserver) {
        networkObserver.start()
        onDispose { networkObserver.stop() }
    }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val isOnline by networkObserver.isOnline.collectAsStateWithLifecycle()
    val offlineSessionActive by offlineStore.observeOfflineSessionActive()
        .collectAsStateWithLifecycle(initialValue = false)
    val hasSavedOfflineProfile by offlineStore.observeHasOfflineProfile()
        .collectAsStateWithLifecycle(initialValue = false)
    val appLanguage by offlineStore.observeAppLanguage()
        .collectAsStateWithLifecycle(initialValue = "English")

    val user = currentUser
    CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
        when {
            user != null -> {
                key(user.uid) {
                    AuthenticatedBlokysApp(
                        currentUser = user,
                        offlineStore = offlineStore,
                        networkObserver = networkObserver,
                        fallbackAppLanguage = appLanguage,
                        autoUpdateStatus = autoUpdateStatus,
                        onCheckForUpdateNow = onCheckForUpdateNow,
                        onInstallReadyUpdate = onInstallReadyUpdate,
                        onSignedOut = { currentUser = null },
                        onGoogleConnected = { currentUser = Firebase.auth.currentUser }
                    )
                }
            }
            offlineSessionActive -> {
                key(OFFLINE_LOCAL_UID) {
                    AuthenticatedBlokysApp(
                        currentUser = null,
                        offlineStore = offlineStore,
                        networkObserver = networkObserver,
                        fallbackAppLanguage = appLanguage,
                        autoUpdateStatus = autoUpdateStatus,
                        onCheckForUpdateNow = onCheckForUpdateNow,
                        onInstallReadyUpdate = onInstallReadyUpdate,
                        onSignedOut = { scope.launch { offlineStore.exitOfflineMode() } },
                        onGoogleConnected = { currentUser = Firebase.auth.currentUser }
                    )
                }
            }
            else -> {
                AuthScreen(
                    isOnline = isOnline,
                    hasSavedOfflineProfile = hasSavedOfflineProfile,
                    selectedLanguage = appLanguage,
                    onLanguageSelected = { lang -> scope.launch { offlineStore.setAppLanguage(lang) } },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onContinueOffline = { scope.launch { offlineStore.enterOfflineMode() } }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedBlokysApp(
    currentUser: FirebaseUser?,
    offlineStore: OfflineBlokysStore,
    networkObserver: NetworkStatusObserver,
    fallbackAppLanguage: String,
    autoUpdateStatus: AppUpdateStatus,
    onCheckForUpdateNow: () -> Unit,
    onInstallReadyUpdate: () -> Unit,
    onSignedOut: () -> Unit,
    onGoogleConnected: () -> Unit
) {
    val uid = currentUser?.uid
    val sessionKey = uid ?: OFFLINE_LOCAL_UID
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: BlokysViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId).also { configureBlokysFirestore(it) }
                BlokysViewModel(
                    repository = BlokysRepository(
                        db = db,
                        auth = Firebase.auth,
                        isOnlineProvider = { networkObserver.checkOnlineNow() }
                    ),
                    aiRepository = AcilAiRepository(),
                    screenTimeStore = LocalScreenTimeStore(app),
                    offlineStore = offlineStore,
                    networkObserver = networkObserver,
                    currentUserId = uid,
                    firestoreDb = db,
                    firebaseAuth = Firebase.auth
                )
            }
        }
    )

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isGuestOfflineMode = viewModel.isGuestOfflineMode

    // Foreground-only screen-time tracking (pauses when app is backgrounded/minimized)
    val lifecycleOwner = LocalLifecycleOwner.current
    var isForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isForeground = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isForeground = false
                    viewModel.flushScreenTimeOnBackground()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isForeground, sessionKey) {
        while (isForeground) {
            delay(1000L)
            viewModel.tickForegroundSecond(isForeground)
        }
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val quizAttemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val decksState by viewModel.flashcardDecksState.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val aiMessagesState by viewModel.aiMessagesState.collectAsStateWithLifecycle()
    val groupMessagesState by viewModel.groupMessagesState.collectAsStateWithLifecycle()
    val blockedUsersState by viewModel.blockedUsersState.collectAsStateWithLifecycle()

    val activeUsageSeconds by viewModel.activeUsageSeconds.collectAsStateWithLifecycle()
    val restUntilEpochMs by viewModel.restUntilEpochMs.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.aiStreamingText.collectAsStateWithLifecycle()
    val aiIsBusy by viewModel.aiIsBusy.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val aiGeneratedQuiz by viewModel.aiGeneratedQuiz.collectAsStateWithLifecycle()
    val pendingDeckId by viewModel.pendingDeckId.collectAsStateWithLifecycle()
    val walkthroughFocus by viewModel.walkthroughFocusTopic.collectAsStateWithLifecycle()
    val celebratedStreak by viewModel.celebratedStreak.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val groupModerationNotice by viewModel.groupModerationNotice.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val loadedProfile = (profileState as? ResourceState.Success)?.data
    val effectiveLanguage = loadedProfile?.preferredLanguage
        ?.let(::normalizeSupportedLanguage)
        ?: fallbackAppLanguage

    LaunchedEffect(loadedProfile?.preferredLanguage) {
        val profileLang = loadedProfile?.preferredLanguage
        if (!profileLang.isNullOrBlank()) {
            offlineStore.setAppLanguage(profileLang)
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides effectiveLanguage) {
        val strings = rememberBlokysStrings()
        val connectGoogleAccountAction: (() -> Unit)? = if (isGuestOfflineMode) {
            {
                if (!isOnline) {
                    scope.launch {
                        val msg = if (strings.isIndonesian) {
                            "Hubungkan internet untuk menautkan akun Google."
                        } else {
                            "Connect to the internet to link your Google account."
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                } else {
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = onGoogleConnected,
                        onAuthError = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        scope = scope
                    )
                }
            }
        } else null

        when (val state = profileState) {
            ResourceState.Loading -> {
                SkyGradientBackground {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = CloudWhite,
                            border = BorderStroke(3.dp, BlokysDeepBlue)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = BlokysDeepBlue)
                                Spacer(Modifier.height(12.dp))
                                Text(strings.loadingBlokys, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }

            is ResourceState.Error -> {
                SkyGradientBackground {
                    Box(
                        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelCard(containerColor = CloudWhite, borderColor = ErrorRed) {
                            Text(strings.connectionError, style = MaterialTheme.typography.headlineMedium, color = ErrorRed)
                            Spacer(Modifier.height(8.dp))
                            Text(state.message, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(14.dp))
                            ChunkyPixelButton(
                                text = if (isGuestOfflineMode) strings.returnToWelcome else strings.signOutRetry,
                                onClick = {
                                    if (isGuestOfflineMode) onSignedOut()
                                    else signOutWithCredentialManager(credentialManager, scope, onSignedOut)
                                }
                            )
                        }
                    }
                }
            }

            is ResourceState.Success -> {
                val profile = state.data
                if (profile == null) {
                    ProfileSetupScreen(
                        defaultEmail = currentUser?.email.orEmpty(),
                        defaultDisplayName = currentUser?.displayName.orEmpty(),
                        initialLanguage = effectiveLanguage,
                        onLanguageSelected = { lang -> scope.launch { offlineStore.setAppLanguage(lang) } },
                        onSubmitProfile = { username, email, level, grade, curriculum, subjects, lang, companion, pin, onDone ->
                            viewModel.completeProfileSetup(
                                username = username,
                                email = email,
                                educationLevel = level,
                                grade = grade,
                                curriculum = curriculum,
                                preferredSubjects = subjects,
                                preferredLanguage = lang,
                                companionName = companion,
                                guardianPin = pin,
                                onSuccess = {},
                                onError = onDone
                            )
                        }
                    )
                } else if (isRestActive(restUntilEpochMs)) {
                    RestLockoutOverlay(
                        restUntilEpochMs = restUntilEpochMs,
                        hasGuardianPin = !profile.guardianPinHash.isNullOrBlank(),
                        onVerifyOverride = { entered, newPin ->
                            viewModel.attemptGuardianOverride(entered, newPin)
                        },
                        onVerifyCredentialsOnly = { entered, newPin ->
                            viewModel.verifyGuardianCredentials(entered, newPin)
                        },
                        onUnlockAfterExercise = {
                            viewModel.completeGuardianUnlockAfterExercise()
                        }
                    )
                } else {
                val navController = rememberNavController()
                Scaffold(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { _ ->
                    NavHost(
                        navController = navController,
                        startDestination = BlokysRoutes.HOME
                    ) {
                        composable(BlokysRoutes.HOME) {
                            HomeScreen(
                                profile = profile,
                                activeUsageSeconds = activeUsageSeconds,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                onConnectGoogleAccount = connectGoogleAccountAction,
                                onOpenQuests = { navController.navigate(BlokysRoutes.QUESTS) },
                                onOpenQuizz = { navController.navigate(BlokysRoutes.QUIZZ) },
                                onOpenFlashcards = { navController.navigate(BlokysRoutes.FLASHCARDS) },
                                onOpenWalkthrough = { navController.navigate(BlokysRoutes.WALKTHROUGH) },
                                onOpenShop = { navController.navigate(BlokysRoutes.SHOP) },
                                onOpenReward = { navController.navigate(BlokysRoutes.REWARD) },
                                onOpenAcilChat = { navController.navigate(BlokysRoutes.ACIL_CHAT) },
                                onOpenProfile = { navController.navigate(BlokysRoutes.PROFILE) },
                                onOpenSettings = { navController.navigate(BlokysRoutes.SETTINGS) }
                            )
                        }

                        composable(BlokysRoutes.QUESTS) {
                            val attempts = (quizAttemptsState as? ResourceState.Success)?.data.orEmpty()
                            val decks = (decksState as? ResourceState.Success)?.data.orEmpty()
                            val convs = (conversationsState as? ResourceState.Success)?.data.orEmpty()
                            QuestsAndGroupChatScreen(
                                profile = profile,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                todayIso = viewModel.todayIso(),
                                groupMessagesState = groupMessagesState,
                                blockedUsersState = blockedUsersState,
                                groupModerationNotice = groupModerationNotice,
                                hasQuizActivity = attempts.isNotEmpty(),
                                hasFlashcardActivity = decks.any { it.masteredCards > 0 },
                                hasAiChatActivity = convs.isNotEmpty(),
                                onBack = { navController.popBackStack() },
                                onClaimQuest = { id, coins, xp -> viewModel.claimQuest(id, coins, xp) },
                                onSendGroupMessage = { viewModel.sendGroupMessage(it) },
                                onBadWordRemoved = { viewModel.notifyBadWordRemoved() },
                                onDismissModerationNotice = { viewModel.clearGroupModerationNotice() },
                                onRemoveOwnMessage = { viewModel.removeOwnGroupMessage(it) },
                                onReportMessage = { msgId, reason -> viewModel.reportCommunityMessage(msgId, reason) },
                                onBlockUser = { blockedId, name -> viewModel.blockCommunityUser(blockedId, name) },
                                onUnblockUser = { blockedId -> viewModel.unblockCommunityUser(blockedId) }
                            )
                        }

                        composable(BlokysRoutes.QUIZZ) {
                            QuizzScreen(
                                profile = profile,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                aiQuizSession = aiGeneratedQuiz,
                                isGeneratingAiQuiz = aiIsBusy,
                                attemptsState = quizAttemptsState,
                                onBack = { navController.popBackStack() },
                                onClearAiQuiz = { viewModel.clearAiGeneratedQuiz() },
                                onGenerateNextAiQuiz = { prevTopic, subj ->
                                    viewModel.generateNextCurriculumQuiz(prevTopic, subj)
                                },
                                onSubmitQuiz = { subj, topic, score, total, mistakes ->
                                    viewModel.submitQuizAttempt(subj, topic, score, total, mistakes)
                                },
                                onBodyExerciseCompleted = {
                                    viewModel.recordBodyExerciseCompleted()
                                },
                                onReviewMistakesInChat = {
                                    navController.navigate(BlokysRoutes.ACIL_CHAT)
                                    viewModel.reviewMistakesWithAi()
                                }
                            )
                        }

                        composable(BlokysRoutes.FLASHCARDS) {
                            FlashcardsScreen(
                                profile = profile,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                decksState = decksState,
                                pendingDeckId = pendingDeckId,
                                isGeneratingDeck = aiIsBusy,
                                onBack = { navController.popBackStack() },
                                onClearPendingDeck = { viewModel.clearPendingDeck() },
                                onUpdateMastery = { deckId, count -> viewModel.updateDeckMastery(deckId, count) },
                                onGenerateDeckWithAi = { topic, subj ->
                                    viewModel.generateFlashcardsFromChat(topic, subj) {}
                                },
                                onAddStarterDeck = { subj, title, cards ->
                                    viewModel.addStarterFlashcardDeck(subj, title, cards)
                                }
                            )
                        }

                        composable(BlokysRoutes.WALKTHROUGH) {
                            WalkthroughScreen(
                                profile = profile,
                                isOnline = isOnline,
                                focusTopic = walkthroughFocus,
                                onBack = { navController.popBackStack() },
                                onClearFocus = { viewModel.clearWalkthroughFocus() },
                                onCompleteLesson = { title -> viewModel.completeWalkthroughLesson(title) }
                            )
                        }

                        composable(BlokysRoutes.SHOP) {
                            ShopScreen(
                                profile = profile,
                                onBack = { navController.popBackStack() },
                                onBuyOrEquip = { viewModel.buyOrEquipCosmetic(it) }
                            )
                        }

                        composable(BlokysRoutes.REWARD) {
                            val attempts = (quizAttemptsState as? ResourceState.Success)?.data.orEmpty()
                            val decks = (decksState as? ResourceState.Success)?.data.orEmpty()
                            RewardScreen(
                                profile = profile,
                                quizCount = attempts.size,
                                deckCount = decks.size,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(BlokysRoutes.ACIL_CHAT) {
                            AcilChatScreen(
                                profile = profile,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                conversationsState = conversationsState,
                                activeConversationId = activeConversationId,
                                messagesState = aiMessagesState,
                                streamingText = aiStreamingText,
                                isBusy = aiIsBusy,
                                aiError = aiError,
                                onBack = { navController.popBackStack() },
                                onSelectConversation = { viewModel.selectConversation(it) },
                                onNewConversation = { viewModel.startNewAiConversation() },
                                onSendMessage = { text, subj -> viewModel.sendAiMessage(text, subj) },
                                onActionGenerateFlashcards = { topic, subj ->
                                    viewModel.generateFlashcardsFromChat(topic, subj) {
                                        navController.navigate(BlokysRoutes.FLASHCARDS)
                                    }
                                },
                                onActionPracticeQuiz = { topic, subj ->
                                    viewModel.generateQuizFromChat(topic, subj) {
                                        navController.navigate(BlokysRoutes.QUIZZ)
                                    }
                                },
                                onActionFindVideos = { topic ->
                                    viewModel.setWalkthroughFocus(topic)
                                    navController.navigate(BlokysRoutes.WALKTHROUGH)
                                },
                                onActionReviewMistakes = { viewModel.reviewMistakesWithAi() },
                                onDismissError = { viewModel.clearAiError() }
                            )
                        }

                        composable(BlokysRoutes.PROFILE) {
                            ProfileScreen(
                                profile = profile,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                onConnectGoogleAccount = connectGoogleAccountAction,
                                onLanguageChanged = { viewModel.updatePreferredLanguage(it) },
                                onBack = { navController.popBackStack() },
                                onOpenAccountSettings = { navController.navigate(BlokysRoutes.SETTINGS) },
                                onUpdateNickname = { viewModel.updateNickname(it) }
                            )
                        }

                        composable(BlokysRoutes.SETTINGS) {
                            AccountSettingsScreen(
                                profile = profile,
                                isOnline = isOnline,
                                isGuestOfflineMode = isGuestOfflineMode,
                                autoUpdateStatus = autoUpdateStatus,
                                onCheckForUpdateNow = onCheckForUpdateNow,
                                onInstallReadyUpdate = onInstallReadyUpdate,
                                onConnectGoogleAccount = connectGoogleAccountAction,
                                onLanguageChanged = { viewModel.updatePreferredLanguage(it) },
                                onBack = { navController.popBackStack() },
                                onSaveLearningProfile = { name, level, grade, curr, subjs, lang, comp, onDone ->
                                    viewModel.updateLearningProfile(name, level, grade, curr, subjs, lang, comp, onDone)
                                },
                                onUpdateGuardianPin = { viewModel.updateGuardianPin(it) },
                                onLogOut = {
                                    viewModel.flushScreenTimeOnBackground()
                                    if (isGuestOfflineMode) onSignedOut()
                                    else signOutWithCredentialManager(credentialManager, scope, onSignedOut)
                                },
                                onDeleteAccount = { onErr ->
                                    viewModel.deleteAccount(
                                        onDeleted = {
                                            if (isGuestOfflineMode) onSignedOut()
                                            else signOutWithCredentialManager(credentialManager, scope, onSignedOut)
                                        },
                                        onError = onErr
                                    )
                                }
                            )
                        }
                    }
                }

                val streakToCelebrate = celebratedStreak
                if (streakToCelebrate != null) {
                    StreakCelebrationDialog(
                        streakDays = streakToCelebrate,
                        companionName = profile.companionName,
                        onDismiss = { viewModel.dismissStreakCelebration() }
                    )
                }
            }
        }
    }
    }
}
