package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.normalizeSupportedLanguage

fun isIndonesianLanguage(preferredLanguage: String?): Boolean {
    return normalizeSupportedLanguage(preferredLanguage) == "Bahasa Indonesia"
}

val LocalAppLanguage = compositionLocalOf { "English" }

@Composable
fun rememberBlokysStrings(): BlokysUiCopy = blokysCopyFor(LocalAppLanguage.current)

/**
 * Complete bilingual copy bundle for the entire BLOKYS app:
 * strictly English and Bahasa Indonesia.
 * Implemented as an interface with singleton objects to avoid JVM 255-parameter constructor limits.
 */
interface BlokysUiCopy {
    val isIndonesian: Boolean
    // Common
    val backContentDesc: String
    val cancel: String
    val close: String
    val save: String
    val open: String
    val start: String
    val replay: String
    val allFilter: String
    val dayUnit: String
    val daysUnit: String
    val coinsUnit: String
    val todayLabel: String
    val loadingBlokys: String
    val connectionError: String
    val returnToWelcome: String
    val signOutRetry: String

    // Online / Offline status bar
    val statusOffline: String
    val statusGuestOnline: String
    val statusOnlineSynced: String

    // Auth / Welcome Screen
    val authLanguagePrompt: String
    val welcomeTitle: String
    val welcomeSubtitle: String
    val authOnlineBadge: String
    val authOfflineBadge: String
    val authOfflineSignInErr: String
    val authCheckingSession: String
    val authSigningIn: String
    val authSignInGoogle: String
    val authGoogleNeedsInternet: String
    val authResumeOffline: String
    val authContinueOffline: String
    val authOfflineHint: String

    // Profile Setup Screen
    val setupHeader: String
    val setupTitle: String
    val setupSubtitle: String
    val setupNicknameLabel: String
    val setupCompanionLabel: String
    val setupEduLevelLabel: String
    val setupGradeLabel: String
    val setupCurriculumLabel: String
    val setupCurriculumInputLabel: String
    val setupLanguageLabel: String
    val setupSubjectsLabel: String
    val setupPinLabel: String
    val setupPinSupport: String
    val setupNicknameError: String
    val setupSaving: String
    val setupStartButton: String

    // Home Screen
    val hiPrefix: String
    val shareQrShort: String
    val healthyTimerLabel: String
    val minUnit: String
    val questsTitle: String
    val questsSubtitle: String
    val quizzTitle: String
    val quizzSubtitle: String
    val flashcardsTitle: String
    val flashcardsSubtitle: String
    val walkthroughTitle: String
    val walkthroughSubtitle: String
    val shopTitle: String
    val shopSubtitlePrefix: String
    val rewardTitle: String
    val rewardSubtitle: String
    val homeBannerOnline: (String) -> String
    val homeBannerOffline: String
    val chatPrefix: String
    val languageLabel: String
    val profileButtonDesc: String
    val settingsDesc: String

    // Quests & Community Group Chat
    val questsHeader: String
    val chatGroupHeader: String
    val tabDailyQuests: String
    val tabChatGroup: String
    val claimedLabel: String
    val claimButton: String
    val inProgressLabel: String
    val blockedUsersBtn: (Int) -> String
    val blockedMembersTitle: String
    val unblockButton: String
    val chatGuestBanner: String
    val chatOfflineBanner: String
    val chatEmptyState: String
    val chatInputPlaceholderOnline: String
    val chatInputPlaceholderOffline: String
    val chatSendDesc: String
    val chatModerationDismiss: String
    val messageOptionsDesc: String
    val deleteMessageMenu: String
    val reportMessageMenu: String
    val blockUserMenu: String
    val reportMessageTitle: String
    val reportMessagePrompt: (String) -> String
    val reportReasons: List<String>
    val submitReportButton: String

    // Quizz & Summary
    val quizzHeader: String
    val quizHeaderSubtitle: (String, String) -> String
    val quizObjectiveAi: (String) -> String
    val quizQuestionsCount: (String, Int, String) -> String
    val recentQuizAttempts: String
    val questionProgress: (String, Int, Int) -> String
    val correctBadge: String
    val correctWhy: String
    val correctAnswerPrefix: (String) -> String
    val nextQuestionButton: String
    val seeScoreExplanationsButton: String
    val quizCompleteTitle: String
    val quizScoredSummary: (Int, Int, String) -> String
    val quizEarnedSummary: (Int, Int) -> String
    val quizUpNextLabel: (String, Int) -> String
    val quizNextButtonPrefix: (String) -> String
    val quizGeneratingAi: String
    val quizAiNextButton: (String) -> String
    val quizAskMistakesButton: (String) -> String
    val quizBackToAllButton: String
    val questionExplanationsHeader: (Int) -> String
    val questionNumberLabel: (Int) -> String
    val needsReviewBadge: String
    val yourAnswerLabel: (String) -> String
    val correctAnswerLabel: (String) -> String
    val explanationPrefix: (String) -> String

    // Flashcards
    val flashcardsHeader: String
    val generatingDeckWith: (String) -> String
    val aiDeckOnlineOnly: String
    val aiGenerateDeckButton: String
    val noDecksYet: (String) -> String
    val masteredProgress: (String, Long, Long) -> String
    val addSubjectDecks: (String) -> String
    val cardAnswerSide: String
    val cardQuestionSide: String
    val tapCardToFlip: String
    val stillLearningButton: String
    val gotItButton: String
    val generateFlashcardsTitle: String
    val subjectFieldLabel: String
    val topicFieldLabel: String
    val generateButton: String

    // Walkthroughs
    val walkthroughHeader: String
    val topicFromCompanion: (String, String) -> String
    val walkthroughSearchHint: String
    val searchEduVideosOnline: String
    val searchEduVideosOffline: String
    val guidedLessonsHeading: (String, String) -> String
    val guidedStepsCount: (String, Int) -> String
    val watchRelatedVideosOnline: String
    val watchRelatedVideosOffline: String
    val previousButton: String
    val finishLessonButton: String
    val nextStepButton: String

    // Shop & Reward
    val shopHeader: String
    val wardrobeTitle: (String) -> String
    val wardrobeSubtitle: (String) -> String
    val ownedLabel: String
    val equippedLabel: String
    val removeLabel: String
    val equipLabel: String
    val buyLabel: String
    val rewardHeader: String
    val currentStreakBest: (Long) -> String
    val todayPointsLabel: (Long) -> String
    val learningBadgesTitle: String
    val badgeFirstSparkTitle: String
    val badgeFirstSparkDesc: String
    val badgeQuizWhizTitle: String
    val badgeQuizWhizDesc: String
    val badgeStreak3Title: String
    val badgeStreak3Desc: String
    val badgeStreak7Title: String
    val badgeStreak7Desc: String
    val badgeDeckBuilderTitle: String
    val badgeDeckBuilderDesc: String
    val badgeXpExplorerTitle: String
    val badgeXpExplorerDesc: String

    // Acil AI Chat
    val newChatDesc: String
    val aiGuestBanner: (String) -> String
    val aiOfflineBanner: (String) -> String
    val tapToDismiss: String
    val aiGreetingTitle: (String, String) -> String
    val aiGreetingSubtitle: (String, String, String) -> String
    val thinkingText: (String) -> String
    val askAnythingPlaceholder: (String) -> String
    val reconnectToChatPlaceholder: (String) -> String
    val youLabel: String
    val chipExplainTopic: String
    val chipGenerateFlashcards: String
    val chipPracticeQuiz: String
    val chipGuidedLessons: String
    val chipReviewMistakes: String

    // Profile & Settings
    val profileHeader: String
    val editNicknameDesc: String
    val dayStreakBadge: (Long) -> String
    val levelOfSchoolLabel: String
    val emailLabel: String
    val signInSyncProgress: String
    val connectGoogleNeedsInternet: String
    val editProfileSettingsBtn: String
    val appLinkQrBtn: String
    val editNicknameTitle: String
    val nicknameLabel: String
    val settingsHeader: String
    val editLearningProfileTitle: String
    val companionNameLabel: String
    val educationLevelLabel: String
    val schoolCurriculumLabel: String
    val curriculumInputHint: String
    val subjectsLabel: String
    val saveLearningProfileBtn: String
    val guardianPinTitle: String
    val guardianPinNotSet: String
    val guardianPinActive: String
    val setUpdatePinLabel: String
    val saveGuardianPinBtn: String
    val accountControlsTitle: String
    val signInGoogleSyncShort: String
    val syncGoogleNeedsNetShort: String
    val exitOfflineModeBtn: String
    val logOutBtn: String
    val eraseOfflineProfileBtn: String
    val deleteAccountBtn: String
    val deleteAccountTitle: String
    val deleteAccountMessage: String
    val typeDeleteLabel: String
    val deleteForeverBtn: String

    // Auto-update & Share QR Dialog
    val appUpdatesTitle: String
    val appUpdatesDescription: (String) -> String
    val updateIdle: String
    val updateChecking: String
    val updateUpToDate: String
    val updateDownloading: (Int) -> String
    val updateReady: String
    val restartFinishUpdate: String
    val checkForUpdateNow: String
    val checkingLabel: String
    val qrDialogTitle: String
    val qrAppLinkLabel: String
    val qrAppLinkDesc: String
    val qrDownloadLabel: String
    val qrDownloadDesc: String
    val qrOpenAppLabel: String
    val qrOpenAppDesc: String
    val copiedLabel: String
    val copyLinkLabel: String
    val shareLinkToFriends: String

    // Rest Lockout & Streak Celebration
    val restTimeHeading: String
    val restMessage: String
    val guardianOverrideBtn: String
    val guardianOverridePrompt: String
    val guardianPinFieldLabel: String
    val guardianCreateCheckPrompt: String
    val createPinFieldLabel: String
    val unlockBtn: String
    val incorrectPinErr: String
    val incorrectMathErr: String
    val pinLengthErr: String
    val streakModalTitle: (Long) -> String
    val streakModalBody: (String) -> String
    val keepLearningBtn: String

    // Break Time & Post-Quiz Camera Body Exercise
    val restBodyExerciseBtn: String
    val restOverrideExerciseHint: String
    val exerciseHeader: String
    val exerciseSubtitle: String
    val exerciseStepLabel: (Int, Int) -> String
    val exerciseHandsUpTitle: String
    val exerciseHandsUpDesc: String
    val exerciseTPoseTitle: String
    val exerciseTPoseDesc: String
    val exerciseFlexTitle: String
    val exerciseFlexDesc: String
    val exerciseTargetPoseLabel: String
    val exerciseYourBodyLabel: String
    val exerciseMatchLabel: (Int) -> String
    val exerciseHoldProgressLabel: String
    val exerciseTargetAngleLabel: (Int) -> String
    val exerciseLiveAngleLabel: (Int?, Int?) -> String
    val exerciseFeedbackNoBody: String
    val exerciseFeedbackRaiseHands: String
    val exerciseFeedbackExtendUp: String
    val exerciseFeedbackStretchWide: String
    val exerciseFeedbackLevelArms: String
    val exerciseFeedbackBendHero: String
    val exerciseFeedbackGood: String
    val exerciseCameraPermissionTitle: String
    val exerciseCameraPermissionBody: String
    val exerciseGrantCameraBtn: String
    val exerciseCameraUnavailableTitle: String
    val exerciseCameraUnavailableBody: String
    val exerciseContinueFallbackBtn: String
    val exerciseCompleteTitle: String
    val exerciseCompleteBody: String
    val exerciseContinuePlayBtn: String
    val exerciseFlipCameraDesc: String
    val quizBreakStretchTitle: String
    val quizBreakStretchPending: String
    val quizBreakStretchDone: String
    val quizBreakStretchStartBtn: String
}

fun blokysCopyFor(preferredLanguage: String?): BlokysUiCopy {
    return if (isIndonesianLanguage(preferredLanguage)) IndonesianStrings else EnglishStrings
}

private object EnglishStrings : BlokysUiCopy {
    override val isIndonesian = false
    override val backContentDesc = "Back"
    override val cancel = "Cancel"
    override val close = "Close"
    override val save = "Save"
    override val open = "Open"
    override val start = "Start"
    override val replay = "Replay"
    override val allFilter = "All"
    override val dayUnit = "Day"
    override val daysUnit = "Days"
    override val coinsUnit = "Coins"
    override val todayLabel = "Today"
    override val loadingBlokys = "Loading BLOKYS..."
    override val connectionError = "Connection Error"
    override val returnToWelcome = "Return to Welcome"
    override val signOutRetry = "Sign Out & Retry"

    override val statusOffline = "Offline Mode • Quizzes, Flashcards & Lessons ready"
    override val statusGuestOnline = "Local Study Mode • Tap to Sync with Google"
    override val statusOnlineSynced = "Online • Cloud Sync Active"

    override val authLanguagePrompt = "App Language"
    override val welcomeTitle = "Welcome to BLOKYS!"
    override val welcomeSubtitle = "Meet Acil, your friendly pixel-art study buddy! Explore level-matched quizzes, smart flashcards, daily quests, and healthy learning breaks."
    override val authOnlineBadge = "Online • Google Cloud Sync Available"
    override val authOfflineBadge = "Offline • Local Study Mode Ready"
    override val authOfflineSignInErr = "No internet connection detected. Tap 'Continue Offline' below or reconnect to sign in with Google."
    override val authCheckingSession = "Checking session..."
    override val authSigningIn = "Signing in..."
    override val authSignInGoogle = "Sign in with Google"
    override val authGoogleNeedsInternet = "Google Sign-In (Needs Internet)"
    override val authResumeOffline = "Resume Offline Study"
    override val authContinueOffline = "Continue Offline (No Account)"
    override val authOfflineHint = "Quizzes, flashcards & walkthroughs work offline anytime!"

    override val setupHeader = "SETUP PROFILE"
    override val setupTitle = "Let's Personalize Your Learning!"
    override val setupSubtitle = "Acil adapts quizzes, flashcards, and explanations to your exact school level."
    override val setupNicknameLabel = "Student Nickname *"
    override val setupCompanionLabel = "Elephant Companion Name"
    override val setupEduLevelLabel = "Education Level *"
    override val setupGradeLabel = "Grade"
    override val setupCurriculumLabel = "School Curriculum *"
    override val setupCurriculumInputLabel = "Or Type Custom Curriculum (e.g. Pearson Edexcel, Kurikulum Merdeka)"
    override val setupLanguageLabel = "App & Learning Language *"
    override val setupSubjectsLabel = "Favorite Subjects"
    override val setupPinLabel = "Guardian Override PIN (Optional, 4+ digits)"
    override val setupPinSupport = "Used by parents to unlock after the 1-hour healthy break limit."
    override val setupNicknameError = "Please enter a nickname with at least 2 characters."
    override val setupSaving = "Saving Profile..."
    override val setupStartButton = "Start Learning with Acil!"

    override val hiPrefix = "Hi"
    override val shareQrShort = "Share QR"
    override val healthyTimerLabel = "Healthy Study Timer"
    override val minUnit = "min"
    override val questsTitle = "QUESTS"
    override val questsSubtitle = "Daily & Group Chat"
    override val quizzTitle = "QUIZZ"
    override val quizzSubtitle = "Test Your Skills"
    override val flashcardsTitle = "FLASHCARDS"
    override val flashcardsSubtitle = "Flip & Master"
    override val walkthroughTitle = "WALKTHROUGH"
    override val walkthroughSubtitle = "Guided Lessons"
    override val shopTitle = "SHOP"
    override val shopSubtitlePrefix = "Dress"
    override val rewardTitle = "REWARD"
    override val rewardSubtitle = "Streaks & Badges"
    override val homeBannerOnline: (String) -> String = { name -> "Tap Chat ${name.uppercase()} below for instant AI help!" }
    override val homeBannerOffline = "Quizzes, Flashcards & Walkthroughs are ready offline!"
    override val chatPrefix = "Chat"
    override val languageLabel = "App & Learning Language"
    override val profileButtonDesc = "Profile"
    override val settingsDesc = "Account Settings"

    override val questsHeader = "QUESTS"
    override val chatGroupHeader = "CHAT GROUP"
    override val tabDailyQuests = "Daily Quests"
    override val tabChatGroup = "Chat Group"
    override val claimedLabel = "Done"
    override val claimButton = "Claim"
    override val inProgressLabel = "In Progress"
    override val blockedUsersBtn: (Int) -> String = { count -> "Blocked users ($count)" }
    override val blockedMembersTitle = "Blocked Members"
    override val unblockButton = "Unblock"
    override val chatGuestBanner = "Sign in with Google from Profile or Settings while online to join the BLOKYS Community Chat!"
    override val chatOfflineBanner = "You're offline. Cached messages are shown below — reconnect to send or load new community messages."
    override val chatEmptyState = "Your learning community is waiting! Start a conversation and learn together."
    override val chatInputPlaceholderOnline = "Kind study chat only..."
    override val chatInputPlaceholderOffline = "Reconnect online to post..."
    override val chatSendDesc = "Send group message"
    override val chatModerationDismiss = "Dismiss"
    override val messageOptionsDesc = "Message options"
    override val deleteMessageMenu = "Delete Message"
    override val reportMessageMenu = "Report Message"
    override val blockUserMenu = "Block User"
    override val reportMessageTitle = "Report Message"
    override val reportMessagePrompt: (String) -> String = { sender -> "Why are you reporting $sender's message?" }
    override val reportReasons = listOf("Inappropriate language", "Spam or off-topic", "Unkind or bullying", "Personal info shared")
    override val submitReportButton = "Submit Report"

    override val quizzHeader = "QUIZZ"
    override val quizHeaderSubtitle: (String, String) -> String = { lvl, grade -> "$lvl • $grade • Quizzes include explanations & follow-up rounds" }
    override val quizObjectiveAi: (String) -> String = { curr -> "Custom AI quiz aligned to $curr" }
    override val quizQuestionsCount: (String, Int, String) -> String = { subj, count, tag -> "$subj • $count questions • $tag" }
    override val recentQuizAttempts = "Recent Quiz Attempts"
    override val questionProgress: (String, Int, Int) -> String = { subj, num, total -> "$subj • Question $num of $total" }
    override val correctBadge = "Correct"
    override val correctWhy = "Correct! Here's why:"
    override val correctAnswerPrefix: (String) -> String = { ans -> "Correct Answer: $ans" }
    override val nextQuestionButton = "Next Question"
    override val seeScoreExplanationsButton = "See Score & Explanations"
    override val quizCompleteTitle = "Quiz Complete! 🎉"
    override val quizScoredSummary: (Int, Int, String) -> String = { s, t, topic -> "You scored $s out of $t on $topic!" }
    override val quizEarnedSummary: (Int, Int) -> String = { xp, coins -> "Earned +$xp XP and +$coins Coins!" }
    override val quizUpNextLabel: (String, Int) -> String = { subj, count -> "Up Next • $subj ($count questions)" }
    override val quizNextButtonPrefix: (String) -> String = { title -> "Next Quiz: $title ➡️" }
    override val quizGeneratingAi = "Generating New AI Quiz..."
    override val quizAiNextButton: (String) -> String = { curr -> "✨ AI Next Quiz ($curr)" }
    override val quizAskMistakesButton: (String) -> String = { comp -> "Ask $comp About My Mistakes" }
    override val quizBackToAllButton = "Back to All Quizzes"
    override val questionExplanationsHeader: (Int) -> String = { count -> "Question Explanations ($count)" }
    override val questionNumberLabel: (Int) -> String = { num -> "Question $num" }
    override val needsReviewBadge = "Needs Review"
    override val yourAnswerLabel: (String) -> String = { ans -> "Your answer: $ans" }
    override val correctAnswerLabel: (String) -> String = { ans -> "Correct answer: $ans" }
    override val explanationPrefix: (String) -> String = { exp -> "Explanation: $exp" }

    override val flashcardsHeader = "FLASHCARDS"
    override val generatingDeckWith: (String) -> String = { comp -> "Generating Deck with $comp..." }
    override val aiDeckOnlineOnly = "✨ AI Deck Generator (Online + Google Only)"
    override val aiGenerateDeckButton = "✨ AI Generate Flashcard Deck"
    override val noDecksYet: (String) -> String = { comp -> "No flashcard decks yet! Generate a custom deck with $comp above." }
    override val masteredProgress: (String, Long, Long) -> String = { subj, mastered, total -> "$subj • $mastered/$total mastered" }
    override val addSubjectDecks: (String) -> String = { lvl -> "Add Subject Decks ($lvl)" }
    override val cardAnswerSide = "ANSWER"
    override val cardQuestionSide = "QUESTION / TERM"
    override val tapCardToFlip = "Tap card to flip"
    override val stillLearningButton = "Still Learning"
    override val gotItButton = "Got It!"
    override val generateFlashcardsTitle = "Generate Flashcards"
    override val subjectFieldLabel = "Subject"
    override val topicFieldLabel = "Topic (e.g. Photosynthesis, Pancasila, Binary)"
    override val generateButton = "Generate"

    override val walkthroughHeader = "WALKTHROUGH"
    override val topicFromCompanion: (String, String) -> String = { comp, topic -> "Topic from $comp: $topic" }
    override val walkthroughSearchHint = "Search curated educational videos safely or follow a guided walkthrough below."
    override val searchEduVideosOnline = "Search Educational Videos"
    override val searchEduVideosOffline = "Search Educational Videos (Needs Internet)"
    override val guidedLessonsHeading: (String, String) -> String = { lvl, grade -> "$lvl • $grade Guided Lessons" }
    override val guidedStepsCount: (String, Int) -> String = { subj, count -> "$subj • $count guided steps" }
    override val watchRelatedVideosOnline = "Watch Related Study Videos"
    override val watchRelatedVideosOffline = "Study Videos Available Online"
    override val previousButton = "Previous"
    override val finishLessonButton = "Finish Lesson"
    override val nextStepButton = "Next Step"

    override val shopHeader = "SHOP"
    override val wardrobeTitle: (String) -> String = { comp -> "$comp's Wardrobe" }
    override val wardrobeSubtitle: (String) -> String = { comp -> "Earn coins from quizzes, flashcards, and quests to dress $comp!" }
    override val ownedLabel = "Owned"
    override val equippedLabel = "Equipped"
    override val removeLabel = "Remove"
    override val equipLabel = "Equip"
    override val buyLabel = "Buy"
    override val rewardHeader = "REWARD"
    override val currentStreakBest: (Long) -> String = { best -> "Current Streak (Best: $best)" }
    override val todayPointsLabel: (Long) -> String = { pts -> "Today: $pts pts" }
    override val learningBadgesTitle = "Learning Badges"
    override val badgeFirstSparkTitle = "First Spark"
    override val badgeFirstSparkDesc = "Complete your first quiz"
    override val badgeQuizWhizTitle = "Quiz Whiz"
    override val badgeQuizWhizDesc = "Finish 5 quizzes"
    override val badgeStreak3Title = "3-Day Streak"
    override val badgeStreak3Desc = "Reach a 3-day study streak"
    override val badgeStreak7Title = "7-Day Legend"
    override val badgeStreak7Desc = "Reach a 7-day study streak"
    override val badgeDeckBuilderTitle = "Deck Builder"
    override val badgeDeckBuilderDesc = "Have 3+ flashcard decks"
    override val badgeXpExplorerTitle = "XP Explorer"
    override val badgeXpExplorerDesc = "Earn 200+ total XP"

    override val newChatDesc = "New chat"
    override val aiGuestBanner: (String) -> String = { comp -> "Live AI tutoring with $comp requires Google Sign-In + Internet. Past offline study is saved — sign in from Profile when ready!" }
    override val aiOfflineBanner: (String) -> String = { comp -> "You're offline. Past AI chats saved on this device are shown below. Reconnect to ask $comp new questions." }
    override val tapToDismiss = "(Tap to dismiss)"
    override val aiGreetingTitle: (String, String) -> String = { user, comp -> "Hi $user! I'm $comp 🐘" }
    override val aiGreetingSubtitle: (String, String, String) -> String = { lvl, grade, lang -> "Tuned for $lvl ($grade) • Language: $lang. Ask me any school question!" }
    override val thinkingText: (String) -> String = { comp -> "$comp is thinking..." }
    override val askAnythingPlaceholder: (String) -> String = { comp -> "Ask $comp anything..." }
    override val reconnectToChatPlaceholder: (String) -> String = { comp -> "Reconnect online to chat with $comp..." }
    override val youLabel = "You"
    override val chipExplainTopic = "Explain This Topic"
    override val chipGenerateFlashcards = "Generate Flashcards"
    override val chipPracticeQuiz = "Practice with Quiz"
    override val chipGuidedLessons = "Guided Lessons"
    override val chipReviewMistakes = "Review My Mistakes"

    override val profileHeader = "PROFILE"
    override val editNicknameDesc = "Edit nickname"
    override val dayStreakBadge: (Long) -> String = { days -> "$days Day Streak" }
    override val levelOfSchoolLabel = "Level of School"
    override val emailLabel = "E-mail"
    override val signInSyncProgress = "Sign in with Google & Sync Progress"
    override val connectGoogleNeedsInternet = "Connect Google Account (Needs Internet)"
    override val editProfileSettingsBtn = "Edit Profile & Settings"
    override val appLinkQrBtn = "App Link & QR Barcode"
    override val editNicknameTitle = "Edit Nickname"
    override val nicknameLabel = "Nickname"
    override val settingsHeader = "SETTINGS"
    override val editLearningProfileTitle = "Edit Learning Profile"
    override val companionNameLabel = "Companion Name"
    override val educationLevelLabel = "Education Level"
    override val schoolCurriculumLabel = "School Curriculum"
    override val curriculumInputHint = "Curriculum (e.g. Kurikulum Merdeka, Cambridge, Pearson Edexcel)"
    override val subjectsLabel = "Subjects"
    override val saveLearningProfileBtn = "Save Learning Profile"
    override val guardianPinTitle = "Guardian Override PIN"
    override val guardianPinNotSet = "No Guardian PIN set yet."
    override val guardianPinActive = "Guardian PIN is active."
    override val setUpdatePinLabel = "Set / Update PIN (4+ digits)"
    override val saveGuardianPinBtn = "Save Guardian PIN"
    override val accountControlsTitle = "Account Controls"
    override val signInGoogleSyncShort = "Sign in with Google & Sync"
    override val syncGoogleNeedsNetShort = "Sync with Google (Needs Internet)"
    override val exitOfflineModeBtn = "Exit Offline Study Mode"
    override val logOutBtn = "Log Out (Keep Progress Safe)"
    override val eraseOfflineProfileBtn = "Erase Offline Profile"
    override val deleteAccountBtn = "Delete Account"
    override val deleteAccountTitle = "Delete Account Permanently?"
    override val deleteAccountMessage = "This will permanently erase your BLOKYS profile, quizzes, flashcards, coins, and AI chat history. Type DELETE to confirm."
    override val typeDeleteLabel = "Type DELETE"
    override val deleteForeverBtn = "Delete Forever"

    override val appUpdatesTitle = "App Updates (Auto)"
    override val appUpdatesDescription: (String) -> String = { ver -> "Current version: v$ver • BLOKYS checks Google Play automatically when opened or resumed and installs updates on its own." }
    override val updateIdle = "Automatic background updates are active."
    override val updateChecking = "Checking Google Play for updates..."
    override val updateUpToDate = "You're already on the latest version!"
    override val updateDownloading: (Int) -> String = { pct -> "Downloading update automatically ($pct%)..." }
    override val updateReady = "Update downloaded and installing now..."
    override val restartFinishUpdate = "Restart & Finish Update"
    override val checkForUpdateNow = "Check for Update Now"
    override val checkingLabel = "Checking..."
    override val qrDialogTitle = "Open & Download BLOKYS"
    override val qrAppLinkLabel = "App Link"
    override val qrAppLinkDesc = "Scan or open to launch / access BLOKYS"
    override val qrDownloadLabel = "Download"
    override val qrDownloadDesc = "Google Play download link for Android"
    override val qrOpenAppLabel = "Open App"
    override val qrOpenAppDesc = "Direct deep link for devices with BLOKYS installed"
    override val copiedLabel = "Copied!"
    override val copyLinkLabel = "Copy Link"
    override val shareLinkToFriends = "Share Link to Friends"

    override val restTimeHeading = "REST TIME"
    override val restMessage = "You've been using BLOKYS for 1 hour! Great job learning today. Now it's time to rest your eyes and take a break. Come back in 2 hours!"
    override val guardianOverrideBtn = "Guardian Override"
    override val guardianOverridePrompt = "Enter your Guardian PIN to unlock BLOKYS early."
    override val guardianPinFieldLabel = "Guardian PIN"
    override val guardianCreateCheckPrompt = "No Guardian PIN is set yet. Answer the parent check (14 × 7 = ?) and set a 4-digit Guardian PIN:"
    override val createPinFieldLabel = "Create Guardian PIN (4+ digits)"
    override val unlockBtn = "Unlock"
    override val incorrectPinErr = "Incorrect Guardian PIN."
    override val incorrectMathErr = "Incorrect parent check answer."
    override val pinLengthErr = "Please create a PIN with at least 4 digits."
    override val streakModalTitle: (Long) -> String = { d -> "🔥 $d DAY STREAK! 🔥" }
    override val streakModalBody: (String) -> String = { comp -> "$comp is cheering for you! You earned +15 XP and +10 Coins for learning today!" }
    override val keepLearningBtn = "Keep Learning!"

    override val restBodyExerciseBtn = "🤸 Break Body Stretch (Camera)"
    override val restOverrideExerciseHint = "After answering, you'll complete a quick camera body-bone stretch before unlocking."
    override val exerciseHeader = "BODY BREAK EXERCISE"
    override val exerciseSubtitle = "Copy the target pose! Camera detects your body bones to compare your posture."
    override val exerciseStepLabel: (Int, Int) -> String = { cur, total -> "Exercise $cur of $total" }
    override val exerciseHandsUpTitle = "Sky Reach (Hands Up)"
    override val exerciseHandsUpDesc = "Raise both hands straight above your shoulders!"
    override val exerciseTPoseTitle = "Airplane Wings (T-Pose)"
    override val exerciseTPoseDesc = "Stretch both arms wide out at shoulder height!"
    override val exerciseFlexTitle = "Hero Flex (90° Elbows)"
    override val exerciseFlexDesc = "Lift elbows to shoulder height and bend 90° upward!"
    override val exerciseTargetPoseLabel = "Target Pose"
    override val exerciseYourBodyLabel = "Your Body Bones"
    override val exerciseMatchLabel: (Int) -> String = { pct -> "Match: $pct%" }
    override val exerciseHoldProgressLabel = "Hold steady!"
    override val exerciseTargetAngleLabel: (Int) -> String = { deg -> "Goal Elbow: ~$deg°" }
    override val exerciseLiveAngleLabel: (Int?, Int?) -> String = { l, r -> "Your Elbows: ${l ?: "--"}° / ${r ?: "--"}°" }
    override val exerciseFeedbackNoBody = "Step back slightly so your shoulders and arms are clearly visible."
    override val exerciseFeedbackRaiseHands = "Raise both hands higher above your shoulders!"
    override val exerciseFeedbackExtendUp = "Stretch both arms straighter upward!"
    override val exerciseFeedbackStretchWide = "Stretch both arms wider out to the sides!"
    override val exerciseFeedbackLevelArms = "Keep both arms level at shoulder height!"
    override val exerciseFeedbackBendHero = "Bend both elbows ~90° with hands pointing up!"
    override val exerciseFeedbackGood = "Great posture! Hold steady..."
    override val exerciseCameraPermissionTitle = "Camera Needed for Body Exercise"
    override val exerciseCameraPermissionBody = "Allow camera access so BLOKYS can detect your body skeleton on-device and compare your stretch exercise."
    override val exerciseGrantCameraBtn = "Allow Camera & Start"
    override val exerciseCameraUnavailableTitle = "Camera Hardware Unavailable"
    override val exerciseCameraUnavailableBody = "We couldn't access a camera on this device. Do a quick real stretch now, then tap below to continue."
    override val exerciseContinueFallbackBtn = "I Stretched! Continue"
    override val exerciseCompleteTitle = "Awesome Stretch! 🎉"
    override val exerciseCompleteBody = "All body poses matched! Your body and eyes are refreshed."
    override val exerciseContinuePlayBtn = "Continue Playing & Learning!"
    override val exerciseFlipCameraDesc = "Switch Camera"
    override val quizBreakStretchTitle = "🤸 Short Break Body Exercise"
    override val quizBreakStretchPending = "After answering the quiz, do a quick camera body-bone stretch before continuing to play the next round!"
    override val quizBreakStretchDone = "Body stretch completed! Ready to continue to the next round."
    override val quizBreakStretchStartBtn = "Start Body Exercise (Camera)"
}

private object IndonesianStrings : BlokysUiCopy {
    override val isIndonesian = true
    override val backContentDesc = "Kembali"
    override val cancel = "Batal"
    override val close = "Tutup"
    override val save = "Simpan"
    override val open = "Buka"
    override val start = "Mulai"
    override val replay = "Ulangi"
    override val allFilter = "Semua"
    override val dayUnit = "Hari"
    override val daysUnit = "Hari"
    override val coinsUnit = "Koin"
    override val todayLabel = "Hari Ini"
    override val loadingBlokys = "Memuat BLOKYS..."
    override val connectionError = "Gangguan Koneksi"
    override val returnToWelcome = "Kembali ke Beranda Awal"
    override val signOutRetry = "Keluar & Coba Lagi"

    override val statusOffline = "Mode Offline • Kuis, Flashcard & Pelajaran siap digunakan"
    override val statusGuestOnline = "Mode Belajar Lokal • Ketuk untuk Sinkronisasi Google"
    override val statusOnlineSynced = "Online • Sinkronisasi Cloud Aktif"

    override val authLanguagePrompt = "Bahasa Aplikasi"
    override val welcomeTitle = "Selamat Datang di BLOKYS!"
    override val welcomeSubtitle = "Kenalan dengan Acil, teman belajar pikselmu! Nikmati kuis sesuai jenjang, flashcard pintar, misi harian, dan pengingat istirahat sehat."
    override val authOnlineBadge = "Online • Sinkronisasi Cloud Google Tersedia"
    override val authOfflineBadge = "Offline • Mode Belajar Lokal Siap"
    override val authOfflineSignInErr = "Tidak ada koneksi internet. Ketuk 'Lanjut Offline' di bawah atau hubungkan internet untuk masuk dengan Google."
    override val authCheckingSession = "Memeriksa sesi..."
    override val authSigningIn = "Sedang masuk..."
    override val authSignInGoogle = "Masuk dengan Google"
    override val authGoogleNeedsInternet = "Masuk Google (Butuh Internet)"
    override val authResumeOffline = "Lanjutkan Belajar Offline"
    override val authContinueOffline = "Lanjut Offline (Tanpa Akun)"
    override val authOfflineHint = "Kuis, flashcard & pelajaran terpandu bisa dipakai offline kapan saja!"

    override val setupHeader = "ATUR PROFIL"
    override val setupTitle = "Yuk Personalisasi Belajarmu!"
    override val setupSubtitle = "Acil menyesuaikan kuis, flashcard, dan penjelasan dengan jenjang sekolahmu."
    override val setupNicknameLabel = "Nama Panggilan Siswa *"
    override val setupCompanionLabel = "Nama Sahabat Gajah"
    override val setupEduLevelLabel = "Jenjang Pendidikan *"
    override val setupGradeLabel = "Kelas"
    override val setupCurriculumLabel = "Kurikulum Sekolah *"
    override val setupCurriculumInputLabel = "Atau Ketik Kurikulum Lain (mis. Kurikulum Merdeka, Pearson Edexcel)"
    override val setupLanguageLabel = "Bahasa Aplikasi & Belajar *"
    override val setupSubjectsLabel = "Mata Pelajaran Favorit"
    override val setupPinLabel = "PIN Orang Tua / Wali (Opsional, 4+ angka)"
    override val setupPinSupport = "Dipakai orang tua untuk membuka aplikasi setelah batas belajar 1 jam."
    override val setupNicknameError = "Masukkan nama panggilan minimal 2 huruf."
    override val setupSaving = "Menyimpan Profil..."
    override val setupStartButton = "Mulai Belajar dengan Acil!"

    override val hiPrefix = "Hai"
    override val shareQrShort = "Bagikan QR"
    override val healthyTimerLabel = "Pengatur Waktu Belajar Sehat"
    override val minUnit = "mnt"
    override val questsTitle = "MISI"
    override val questsSubtitle = "Misi Harian & Grup"
    override val quizzTitle = "KUIS"
    override val quizzSubtitle = "Uji Kemampuanmu"
    override val flashcardsTitle = "FLASHCARD"
    override val flashcardsSubtitle = "Balik & Kuasai"
    override val walkthroughTitle = "PANDUAN"
    override val walkthroughSubtitle = "Pelajaran Terpandu"
    override val shopTitle = "TOKO"
    override val shopSubtitlePrefix = "Dandani"
    override val rewardTitle = "HADIAH"
    override val rewardSubtitle = "Streak & Lencana"
    override val homeBannerOnline: (String) -> String = { name -> "Ketuk Chat ${name.uppercase()} di bawah untuk bantuan AI cepat!" }
    override val homeBannerOffline = "Kuis, Flashcard & Pelajaran siap digunakan secara offline!"
    override val chatPrefix = "Chat"
    override val languageLabel = "Bahasa Aplikasi & Belajar"
    override val profileButtonDesc = "Profil"
    override val settingsDesc = "Pengaturan Akun"

    override val questsHeader = "MISI"
    override val chatGroupHeader = "GRUP CHAT"
    override val tabDailyQuests = "Misi Harian"
    override val tabChatGroup = "Grup Chat"
    override val claimedLabel = "Selesai"
    override val claimButton = "Klaim"
    override val inProgressLabel = "Berjalan"
    override val blockedUsersBtn: (Int) -> String = { count -> "Pengguna diblokir ($count)" }
    override val blockedMembersTitle = "Anggota Diblokir"
    override val unblockButton = "Buka Blokir"
    override val chatGuestBanner = "Masuk dengan Google lewat Profil atau Pengaturan saat online untuk ikut Grup Chat BLOKYS!"
    override val chatOfflineBanner = "Kamu sedang offline. Pesan tersimpan ditampilkan di bawah — sambungkan internet untuk mengirim pesan baru."
    override val chatEmptyState = "Komunitas belajarmu sudah menunggu! Mulai obrolan positif dan belajar bersama."
    override val chatInputPlaceholderOnline = "Tulis pesan belajar yang sopan..."
    override val chatInputPlaceholderOffline = "Sambungkan internet untuk mengirim..."
    override val chatSendDesc = "Kirim pesan grup"
    override val chatModerationDismiss = "Tutup"
    override val messageOptionsDesc = "Opsi pesan"
    override val deleteMessageMenu = "Hapus Pesan"
    override val reportMessageMenu = "Laporkan Pesan"
    override val blockUserMenu = "Blokir Pengguna"
    override val reportMessageTitle = "Laporkan Pesan"
    override val reportMessagePrompt: (String) -> String = { sender -> "Mengapa kamu melaporkan pesan dari $sender?" }
    override val reportReasons = listOf("Kata kasar / tidak pantas", "Spam atau di luar topik", "Perundungan / tidak ramah", "Membagikan info pribadi")
    override val submitReportButton = "Kirim Laporan"

    override val quizzHeader = "KUIS"
    override val quizHeaderSubtitle: (String, String) -> String = { lvl, grade -> "$lvl • $grade • Kuis dilengkapi pembahasan & ronde lanjutan" }
    override val quizObjectiveAi: (String) -> String = { curr -> "Kuis AI khusus sesuai kurikulum $curr" }
    override val quizQuestionsCount: (String, Int, String) -> String = { subj, count, tag -> "$subj • $count soal • $tag" }
    override val recentQuizAttempts = "Riwayat Kuis Terbaru"
    override val questionProgress: (String, Int, Int) -> String = { subj, num, total -> "$subj • Soal $num dari $total" }
    override val correctBadge = "Benar"
    override val correctWhy = "Benar! Ini penjelasannya:"
    override val correctAnswerPrefix: (String) -> String = { ans -> "Jawaban Benar: $ans" }
    override val nextQuestionButton = "Soal Berikutnya"
    override val seeScoreExplanationsButton = "Lihat Skor & Pembahasan"
    override val quizCompleteTitle = "Kuis Selesai! 🎉"
    override val quizScoredSummary: (Int, Int, String) -> String = { s, t, topic -> "Skormu $s dari $t untuk topik $topic!" }
    override val quizEarnedSummary: (Int, Int) -> String = { xp, coins -> "Dapat +$xp XP dan +$coins Koin!" }
    override val quizUpNextLabel: (String, Int) -> String = { subj, count -> "Berikutnya • $subj ($count soal)" }
    override val quizNextButtonPrefix: (String) -> String = { title -> "Kuis Berikutnya: $title ➡️" }
    override val quizGeneratingAi = "Membuat Kuis AI Baru..."
    override val quizAiNextButton: (String) -> String = { curr -> "✨ Kuis AI Berikutnya ($curr)" }
    override val quizAskMistakesButton: (String) -> String = { comp -> "Tanya $comp Soal Kesalahanku" }
    override val quizBackToAllButton = "Kembali ke Daftar Kuis"
    override val questionExplanationsHeader: (Int) -> String = { count -> "Pembahasan Soal ($count)" }
    override val questionNumberLabel: (Int) -> String = { num -> "Soal $num" }
    override val needsReviewBadge = "Perlu Diulas"
    override val yourAnswerLabel: (String) -> String = { ans -> "Jawabanmu: $ans" }
    override val correctAnswerLabel: (String) -> String = { ans -> "Jawaban benar: $ans" }
    override val explanationPrefix: (String) -> String = { exp -> "Pembahasan: $exp" }

    override val flashcardsHeader = "FLASHCARD"
    override val generatingDeckWith: (String) -> String = { comp -> "Membuat Dek dengan $comp..." }
    override val aiDeckOnlineOnly = "✨ Pembuat Dek AI (Khusus Online + Google)"
    override val aiGenerateDeckButton = "✨ Buat Dek Flashcard AI"
    override val noDecksYet: (String) -> String = { comp -> "Belum ada dek flashcard! Buat dek baru dengan $comp di atas." }
    override val masteredProgress: (String, Long, Long) -> String = { subj, mastered, total -> "$subj • $mastered/$total dikuasai" }
    override val addSubjectDecks: (String) -> String = { lvl -> "Tambah Dek Pelajaran ($lvl)" }
    override val cardAnswerSide = "JAWABAN"
    override val cardQuestionSide = "PERTANYAAN / ISTILAH"
    override val tapCardToFlip = "Ketuk kartu untuk membalik"
    override val stillLearningButton = "Masih Belajar"
    override val gotItButton = "Sudah Paham!"
    override val generateFlashcardsTitle = "Buat Flashcard AI"
    override val subjectFieldLabel = "Mata Pelajaran"
    override val topicFieldLabel = "Topik (mis. Fotosintesis, Pancasila, Biner)"
    override val generateButton = "Buat Sekarang"

    override val walkthroughHeader = "PANDUAN"
    override val topicFromCompanion: (String, String) -> String = { comp, topic -> "Topik dari $comp: $topic" }
    override val walkthroughSearchHint = "Cari video edukasi dengan aman atau ikuti panduan belajar langkah demi langkah di bawah."
    override val searchEduVideosOnline = "Cari Video Edukasi"
    override val searchEduVideosOffline = "Cari Video Edukasi (Butuh Internet)"
    override val guidedLessonsHeading: (String, String) -> String = { lvl, grade -> "$lvl • $grade Pelajaran Terpandu" }
    override val guidedStepsCount: (String, Int) -> String = { subj, count -> "$subj • $count langkah panduan" }
    override val watchRelatedVideosOnline = "Tonton Video Belajar Terkait"
    override val watchRelatedVideosOffline = "Video Belajar Tersedia Saat Online"
    override val previousButton = "Sebelumnya"
    override val finishLessonButton = "Selesaikan Pelajaran"
    override val nextStepButton = "Langkah Berikutnya"

    override val shopHeader = "TOKO"
    override val wardrobeTitle: (String) -> String = { comp -> "Lemari Pakaian $comp" }
    override val wardrobeSubtitle: (String) -> String = { comp -> "Kumpulkan koin dari kuis, flashcard, dan misi untuk mendandani $comp!" }
    override val ownedLabel = "Dimiliki"
    override val equippedLabel = "Dipakai"
    override val removeLabel = "Lepas"
    override val equipLabel = "Pakai"
    override val buyLabel = "Beli"
    override val rewardHeader = "HADIAH"
    override val currentStreakBest: (Long) -> String = { best -> "Streak Saat Ini (Terbaik: $best)" }
    override val todayPointsLabel: (Long) -> String = { pts -> "Hari Ini: $pts poin" }
    override val learningBadgesTitle = "Lencana Belajar"
    override val badgeFirstSparkTitle = "Percikan Pertama"
    override val badgeFirstSparkDesc = "Selesaikan kuis pertamamu"
    override val badgeQuizWhizTitle = "Jagoan Kuis"
    override val badgeQuizWhizDesc = "Selesaikan 5 kuis"
    override val badgeStreak3Title = "Streak 3 Hari"
    override val badgeStreak3Desc = "Capai streak belajar 3 hari"
    override val badgeStreak7Title = "Legenda 7 Hari"
    override val badgeStreak7Desc = "Capai streak belajar 7 hari"
    override val badgeDeckBuilderTitle = "Kolektor Kartu"
    override val badgeDeckBuilderDesc = "Miliki minimal 3 dek flashcard"
    override val badgeXpExplorerTitle = "Penjelajah XP"
    override val badgeXpExplorerDesc = "Kumpulkan total 200+ XP"

    override val newChatDesc = "Obrolan baru"
    override val aiGuestBanner: (String) -> String = { comp -> "Tutor AI langsung bersama $comp memerlukan Masuk Google + Internet. Progres offline tetap aman — masuk lewat Profil kapan saja!" }
    override val aiOfflineBanner: (String) -> String = { comp -> "Kamu sedang offline. Riwayat obrolan AI di perangkat ditampilkan di bawah. Sambungkan internet untuk bertanya lagi ke $comp." }
    override val tapToDismiss = "(Ketuk untuk menutup)"
    override val aiGreetingTitle: (String, String) -> String = { user, comp -> "Hai $user! Aku $comp 🐘" }
    override val aiGreetingSubtitle: (String, String, String) -> String = { lvl, grade, lang -> "Disesuaikan untuk $lvl ($grade) • Bahasa: $lang. Tanya materi sekolah apa saja!" }
    override val thinkingText: (String) -> String = { comp -> "$comp sedang berpikir..." }
    override val askAnythingPlaceholder: (String) -> String = { comp -> "Tanya $comp apa saja..." }
    override val reconnectToChatPlaceholder: (String) -> String = { comp -> "Sambungkan internet untuk chat dengan $comp..." }
    override val youLabel = "Kamu"
    override val chipExplainTopic = "Jelaskan Topik Ini"
    override val chipGenerateFlashcards = "Buat Flashcard"
    override val chipPracticeQuiz = "Latihan Kuis"
    override val chipGuidedLessons = "Pelajaran Terpandu"
    override val chipReviewMistakes = "Ulas Kesalahanku"

    override val profileHeader = "PROFIL"
    override val editNicknameDesc = "Ubah panggilan"
    override val dayStreakBadge: (Long) -> String = { days -> "Streak $days Hari" }
    override val levelOfSchoolLabel = "Jenjang Sekolah"
    override val emailLabel = "E-mail"
    override val signInSyncProgress = "Masuk dengan Google & Sinkronkan Progres"
    override val connectGoogleNeedsInternet = "Hubungkan Akun Google (Butuh Internet)"
    override val editProfileSettingsBtn = "Ubah Profil & Pengaturan"
    override val appLinkQrBtn = "Tautan Aplikasi & Kode QR"
    override val editNicknameTitle = "Ubah Nama Panggilan"
    override val nicknameLabel = "Nama Panggilan"
    override val settingsHeader = "PENGATURAN"
    override val editLearningProfileTitle = "Ubah Profil Belajar"
    override val companionNameLabel = "Nama Sahabat Gajah"
    override val educationLevelLabel = "Jenjang Pendidikan"
    override val schoolCurriculumLabel = "Kurikulum Sekolah"
    override val curriculumInputHint = "Kurikulum (mis. Kurikulum Merdeka, Cambridge, Pearson Edexcel)"
    override val subjectsLabel = "Mata Pelajaran"
    override val saveLearningProfileBtn = "Simpan Profil Belajar"
    override val guardianPinTitle = "PIN Orang Tua / Wali"
    override val guardianPinNotSet = "Belum ada PIN Orang Tua yang diatur."
    override val guardianPinActive = "PIN Orang Tua aktif."
    override val setUpdatePinLabel = "Atur / Perbarui PIN (4+ angka)"
    override val saveGuardianPinBtn = "Simpan PIN Orang Tua"
    override val accountControlsTitle = "Kontrol Akun"
    override val signInGoogleSyncShort = "Masuk dengan Google & Sinkron"
    override val syncGoogleNeedsNetShort = "Sinkron Google (Butuh Internet)"
    override val exitOfflineModeBtn = "Keluar dari Mode Belajar Offline"
    override val logOutBtn = "Keluar (Progres Tetap Aman)"
    override val eraseOfflineProfileBtn = "Hapus Profil Offline"
    override val deleteAccountBtn = "Hapus Akun"
    override val deleteAccountTitle = "Hapus Akun Permanen?"
    override val deleteAccountMessage = "Ini akan menghapus permanen profil BLOKYS, kuis, flashcard, koin, dan riwayat AI milikmu. Ketik DELETE untuk konfirmasi."
    override val typeDeleteLabel = "Ketik DELETE"
    override val deleteForeverBtn = "Hapus Selamanya"

    override val appUpdatesTitle = "Pembaruan Aplikasi (Otomatis)"
    override val appUpdatesDescription: (String) -> String = { ver -> "Versi saat ini: v$ver • BLOKYS memeriksa Google Play secara otomatis saat dibuka dan memasang pembaruan sendiri." }
    override val updateIdle = "Pembaruan otomatis di latar belakang aktif."
    override val updateChecking = "Memeriksa pembaruan di Google Play..."
    override val updateUpToDate = "Kamu sudah memakai versi terbaru!"
    override val updateDownloading: (Int) -> String = { pct -> "Mengunduh pembaruan otomatis ($pct%)..." }
    override val updateReady = "Pembaruan selesai diunduh dan sedang dipasang..."
    override val restartFinishUpdate = "Muat Ulang & Selesaikan Pembaruan"
    override val checkForUpdateNow = "Periksa Pembaruan Sekarang"
    override val checkingLabel = "Memeriksa..."
    override val qrDialogTitle = "Buka & Unduh BLOKYS"
    override val qrAppLinkLabel = "Tautan Aplikasi"
    override val qrAppLinkDesc = "Pindai atau buka untuk mengakses BLOKYS"
    override val qrDownloadLabel = "Unduh"
    override val qrDownloadDesc = "Tautan unduhan Google Play untuk Android"
    override val qrOpenAppLabel = "Buka Aplikasi"
    override val qrOpenAppDesc = "Tautan langsung untuk perangkat yang sudah terpasang BLOKYS"
    override val copiedLabel = "Tersalin!"
    override val copyLinkLabel = "Salin Tautan"
    override val shareLinkToFriends = "Bagikan Tautan ke Teman"

    override val restTimeHeading = "WAKTU ISTIRAHAT"
    override val restMessage = "Kamu sudah memakai BLOKYS selama 1 jam! Hebat belajar hari ini. Sekarang waktunya istirahatkan matamu. Kembali lagi dalam 2 jam ya!"
    override val guardianOverrideBtn = "Buka Kunci Orang Tua"
    override val guardianOverridePrompt = "Masukkan PIN Orang Tua untuk membuka BLOKYS lebih awal."
    override val guardianPinFieldLabel = "PIN Orang Tua"
    override val guardianCreateCheckPrompt = "Belum ada PIN Orang Tua. Jawab pertanyaan orang tua (14 × 7 = ?) dan buat PIN 4 angka:"
    override val createPinFieldLabel = "Buat PIN Orang Tua (4+ angka)"
    override val unlockBtn = "Buka Kunci"
    override val incorrectPinErr = "PIN Orang Tua salah."
    override val incorrectMathErr = "Jawaban pertanyaan orang tua salah."
    override val pinLengthErr = "Buat PIN minimal 4 angka."
    override val streakModalTitle: (Long) -> String = { d -> "🔥 STREAK $d HARI! 🔥" }
    override val streakModalBody: (String) -> String = { comp -> "$comp ikut bersorak untukmu! Kamu mendapat +15 XP dan +10 Koin karena belajar hari ini!" }
    override val keepLearningBtn = "Lanjut Belajar!"

    override val restBodyExerciseBtn = "🤸 Senam Peregangan (Kamera)"
    override val restOverrideExerciseHint = "Setelah menjawab, kamu akan menyelesaikan senam deteksi tulang kamera sebelum membuka kunci."
    override val exerciseHeader = "SENAM ISTIRAHAT"
    override val exerciseSubtitle = "Ikuti pose target! Kamera mendeteksi tulang tubuhmu dan membandingkan gerakanmu."
    override val exerciseStepLabel: (Int, Int) -> String = { cur, total -> "Gerakan $cur dari $total" }
    override val exerciseHandsUpTitle = "Gapai Langit (Angkat Tangan)"
    override val exerciseHandsUpDesc = "Angkat kedua tanganmu lurus di atas bahu!"
    override val exerciseTPoseTitle = "Sayap Pesawat (T-Pose)"
    override val exerciseTPoseDesc = "Rentangkan kedua lengan lebar sejajar bahu!"
    override val exerciseFlexTitle = "Pose Otot Kuat (Siku 90°)"
    override val exerciseFlexDesc = "Angkat siku sejajar bahu dan tekuk 90° ke atas!"
    override val exerciseTargetPoseLabel = "Pose Target"
    override val exerciseYourBodyLabel = "Tulang Tubuhmu"
    override val exerciseMatchLabel: (Int) -> String = { pct -> "Kecocokan: $pct%" }
    override val exerciseHoldProgressLabel = "Tahan sebentar!"
    override val exerciseTargetAngleLabel: (Int) -> String = { deg -> "Target Siku: ~$deg°" }
    override val exerciseLiveAngleLabel: (Int?, Int?) -> String = { l, r -> "Sikumu: ${l ?: "--"}° / ${r ?: "--"}°" }
    override val exerciseFeedbackNoBody = "Mundur sedikit agar bahu dan kedua tanganmu terlihat kamera."
    override val exerciseFeedbackRaiseHands = "Angkat kedua tangan lebih tinggi di atas bahu!"
    override val exerciseFeedbackExtendUp = "Luruskan kedua lengan lebih tinggi ke atas!"
    override val exerciseFeedbackStretchWide = "Rentangkan kedua lengan lebih lebar ke samping!"
    override val exerciseFeedbackLevelArms = "Sejajarkan kedua lengan dengan tinggi bahu!"
    override val exerciseFeedbackBendHero = "Tekuk kedua siku sekitar 90° dengan tangan ke atas!"
    override val exerciseFeedbackGood = "Gerakan mantap! Tahan sebentar..."
    override val exerciseCameraPermissionTitle = "Kamera Diperlukan untuk Gerak Badan"
    override val exerciseCameraPermissionBody = "Izinkan akses kamera agar BLOKYS dapat mendeteksi kerangka tubuhmu di perangkat dan membandingkan gerakanmu."
    override val exerciseGrantCameraBtn = "Izinkan Kamera & Mulai"
    override val exerciseCameraUnavailableTitle = "Perangkat Kamera Tidak Tersedia"
    override val exerciseCameraUnavailableBody = "Kamera tidak dapat dijalankan di perangkat ini. Lakukan peregangan ringan sekarang, lalu ketuk lanjutkan."
    override val exerciseContinueFallbackBtn = "Sudah Peregangan! Lanjutkan"
    override val exerciseCompleteTitle = "Gerakan Hebat! 🎉"
    override val exerciseCompleteBody = "Semua pose cocok! Tubuh dan matamu kembali segar."
    override val exerciseContinuePlayBtn = "Lanjut Bermain & Belajar!"
    override val exerciseFlipCameraDesc = "Ganti Kamera"
    override val quizBreakStretchTitle = "🤸 Senam Singkat Sebelum Lanjut"
    override val quizBreakStretchPending = "Setelah menjawab kuis, lakukan peregangan singkat dengan deteksi tulang kamera sebelum lanjut bermain ronde berikutnya!"
    override val quizBreakStretchDone = "Peregangan selesai! Siap lanjut ke ronde berikutnya."
    override val quizBreakStretchStartBtn = "Mulai Senam Badan (Kamera)"
}
