package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ACTIVE_LIMIT_SECONDS
import com.example.core.ChatContentFilter
import com.example.core.LocalScreenTimeStore
import com.example.core.NetworkStatusObserver
import com.example.core.REST_DURATION_MS
import com.example.core.hashGuardianPin
import com.example.core.isRestActive
import com.example.data.local.OFFLINE_LOCAL_UID
import com.example.data.local.OfflineBlokysStore
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import com.example.data.model.EducationLevel
import com.example.data.model.FlashcardDeck
import com.example.data.model.GroupMessage
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestion
import com.example.data.model.ShopCatalog
import com.example.data.model.UserBlock
import com.example.data.model.UserProfile
import com.example.data.model.normalizeSupportedLanguage
import com.example.data.repository.AcilAiRepository
import com.example.data.repository.BlokysRepository
import com.example.data.repository.syncOfflineBundleToFirestore
import com.example.ui.theme.isIndonesianLanguage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ResourceState<out T> {
    data object Loading : ResourceState<Nothing>
    data class Success<T>(val data: T) : ResourceState<T>
    data class Error(val message: String) : ResourceState<Nothing>
}

data class AiGeneratedQuizSession(
    val subject: String,
    val topic: String,
    val questions: List<QuizQuestion>,
    val curriculumTag: String = "AI Curriculum Quiz"
)

@OptIn(ExperimentalCoroutinesApi::class)
class BlokysViewModel(
    private val repository: BlokysRepository,
    private val aiRepository: AcilAiRepository,
    private val screenTimeStore: LocalScreenTimeStore,
    private val offlineStore: OfflineBlokysStore,
    private val networkObserver: NetworkStatusObserver,
    currentUserId: String?,
    private val firestoreDb: FirebaseFirestore? = null,
    private val firebaseAuth: FirebaseAuth? = null
) : ViewModel() {

    private companion object {
        const val TAG = "BlokysVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    val isGuestOfflineMode: Boolean = currentUserId.isNullOrBlank()
    private val activeUid: String = currentUserId?.takeIf { it.isNotBlank() } ?: OFFLINE_LOCAL_UID
    val isOnline: StateFlow<Boolean> = networkObserver.isOnline

    private fun <T> Flow<T>.toResourceState(errorLabel: String): StateFlow<ResourceState<T>> =
        map<T, ResourceState<T>> { ResourceState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorLabel, rootError)
                emit(ResourceState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = ResourceState.Loading
            )

    val profileState: StateFlow<ResourceState<UserProfile?>> =
        (if (isGuestOfflineMode) offlineStore.observeProfile() else repository.observeUserProfile(activeUid))
            .toResourceState("Failed to load profile")

    val quizAttemptsState: StateFlow<ResourceState<List<QuizAttempt>>> =
        (if (isGuestOfflineMode) offlineStore.observeQuizAttempts() else repository.observeQuizAttempts(activeUid))
            .toResourceState("Failed to load quiz history")

    val flashcardDecksState: StateFlow<ResourceState<List<FlashcardDeck>>> =
        (if (isGuestOfflineMode) offlineStore.observeFlashcardDecks() else repository.observeFlashcardDecks(activeUid))
            .toResourceState("Failed to load flashcards")

    val conversationsState: StateFlow<ResourceState<List<AiConversation>>> =
        (if (isGuestOfflineMode) flowOf(emptyList()) else repository.observeAiConversations(activeUid))
            .toResourceState("Failed to load AI chats")

    val groupMessagesState: StateFlow<ResourceState<List<GroupMessage>>> =
        (if (isGuestOfflineMode) flowOf(emptyList()) else repository.observeGroupMessages())
            .toResourceState("Failed to load community chat")

    val blockedUsersState: StateFlow<ResourceState<List<UserBlock>>> =
        (if (isGuestOfflineMode) flowOf(emptyList()) else repository.observeBlockedUsers(activeUid))
            .toResourceState("Failed to load blocked users")

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val aiMessagesState: StateFlow<ResourceState<List<AiMessage>>> =
        _activeConversationId.flatMapLatest { convId ->
            if (isGuestOfflineMode || convId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeAiMessages(activeUid, convId)
        }.toResourceState("Failed to load AI messages")

    // Screen time state (merged between local DataStore and Firestore/offline profile)
    private val _activeUsageSeconds = MutableStateFlow(0)
    val activeUsageSeconds: StateFlow<Int> = _activeUsageSeconds.asStateFlow()

    private val _restUntilEpochMs = MutableStateFlow(0L)
    val restUntilEpochMs: StateFlow<Long> = _restUntilEpochMs.asStateFlow()

    private var screenTimeHydrated = false

    // AI streaming & error states
    private val _aiStreamingText = MutableStateFlow<String?>(null)
    val aiStreamingText: StateFlow<String?> = _aiStreamingText.asStateFlow()

    private val _aiIsBusy = MutableStateFlow(false)
    val aiIsBusy: StateFlow<Boolean> = _aiIsBusy.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    // Cross-module contextual navigation triggers from AI Chat
    private val _aiGeneratedQuiz = MutableStateFlow<AiGeneratedQuizSession?>(null)
    val aiGeneratedQuiz: StateFlow<AiGeneratedQuizSession?> = _aiGeneratedQuiz.asStateFlow()

    private val _pendingDeckId = MutableStateFlow<String?>(null)
    val pendingDeckId: StateFlow<String?> = _pendingDeckId.asStateFlow()

    private val _walkthroughFocusTopic = MutableStateFlow<String?>(null)
    val walkthroughFocusTopic: StateFlow<String?> = _walkthroughFocusTopic.asStateFlow()

    // Streak celebration & transient feedback
    private val _celebratedStreak = MutableStateFlow<Long?>(null)
    val celebratedStreak: StateFlow<Long?> = _celebratedStreak.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _groupModerationNotice = MutableStateFlow<String?>(null)
    val groupModerationNotice: StateFlow<String?> = _groupModerationNotice.asStateFlow()

    private val _currentLanguage = MutableStateFlow("English")

    private fun isIndonesian(): Boolean {
        val profileLang = (profileState.value as? ResourceState.Success)?.data?.preferredLanguage
        return isIndonesianLanguage(profileLang ?: _currentLanguage.value)
    }

    init {
        viewModelScope.launch {
            offlineStore.observeAppLanguage().collect { lang ->
                _currentLanguage.value = lang
            }
        }
        viewModelScope.launch {
            screenTimeStore.observeState(activeUid).collect { local ->
                if (!screenTimeHydrated) {
                    _activeUsageSeconds.value = local.activeUsageSeconds
                    _restUntilEpochMs.value = local.restUntilEpochMs
                    screenTimeHydrated = true
                }
            }
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is ResourceState.Success && state.data != null) {
                    val p = state.data
                    val normLang = normalizeSupportedLanguage(p.preferredLanguage)
                    _currentLanguage.value = normLang
                    val mergedUsage = maxOf(_activeUsageSeconds.value, p.activeUsageSeconds.toInt())
                    val mergedRest = maxOf(_restUntilEpochMs.value, p.restUntilEpochMs)
                    if (mergedRest > 0L && !isRestActive(mergedRest)) {
                        // Auto-unlock expired rest period
                        _restUntilEpochMs.value = 0L
                        _activeUsageSeconds.value = 0
                        screenTimeStore.saveState(activeUid, 0, 0L)
                        syncScreenTimeInternal(0, 0L)
                    } else {
                        _activeUsageSeconds.value = mergedUsage
                        _restUntilEpochMs.value = mergedRest
                    }
                }
            }
        }
        // If user signed into Google after studying offline, upload & merge pending offline progress once online
        if (!isGuestOfflineMode && firestoreDb != null && firebaseAuth != null) {
            viewModelScope.launch {
                if (offlineStore.hasPendingSync()) {
                    networkObserver.isOnline.first { it }
                    val bundle = offlineStore.getOfflineBundle()
                    if (bundle != null) {
                        syncOfflineBundleToFirestore(
                            db = firestoreDb,
                            auth = firebaseAuth,
                            bundle = bundle,
                            isOnline = networkObserver.checkOnlineNow()
                        ).onSuccess {
                            offlineStore.clearOfflineDataAfterSync()
                            _bannerMessage.value = if (isIndonesian()) {
                                "Progres offline berhasil disinkronkan ke akun Google!"
                            } else {
                                "Offline progress synced to your Google account!"
                            }
                        }.onFailure { err ->
                            Log.w(TAG, "Offline sync deferred: ${err.message}")
                        }
                    }
                }
            }
        }
    }

    private suspend fun syncScreenTimeInternal(activeSeconds: Int, restUntilEpochMs: Long) {
        if (isGuestOfflineMode) {
            offlineStore.syncScreenTime(activeSeconds, restUntilEpochMs)
        } else {
            repository.syncScreenTime(activeSeconds, restUntilEpochMs)
        }
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }

    fun clearGroupModerationNotice() {
        _groupModerationNotice.value = null
    }

    fun dismissStreakCelebration() {
        _celebratedStreak.value = null
    }

    fun clearAiError() {
        _aiError.value = null
    }

    fun clearPendingDeck() {
        _pendingDeckId.value = null
    }

    fun clearAiGeneratedQuiz() {
        _aiGeneratedQuiz.value = null
    }

    fun clearWalkthroughFocus() {
        _walkthroughFocusTopic.value = null
    }

    fun setWalkthroughFocus(topic: String?) {
        _walkthroughFocusTopic.value = topic
    }

    fun todayIso(): String = repository.todayIsoDate()

    // --- Foreground-Only Screen Time & 3-Hour Rest Lockout ---

    fun tickForegroundSecond(isForeground: Boolean) {
        if (!isForeground) return
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        val now = System.currentTimeMillis()
        val currentRest = _restUntilEpochMs.value

        if (currentRest > 0L) {
            if (!isRestActive(currentRest, now)) {
                // Rest expired! Automatically unlock
                _restUntilEpochMs.value = 0L
                _activeUsageSeconds.value = 0
                viewModelScope.launch {
                    screenTimeStore.saveState(activeUid, 0, 0L)
                    syncScreenTimeInternal(0, 0L)
                }
            }
            return
        }

        val nextSeconds = _activeUsageSeconds.value + 1
        if (nextSeconds >= ACTIVE_LIMIT_SECONDS) {
            val restUntil = now + REST_DURATION_MS
            _activeUsageSeconds.value = 0
            _restUntilEpochMs.value = restUntil
            viewModelScope.launch {
                screenTimeStore.saveState(activeUid, 0, restUntil)
                syncScreenTimeInternal(0, restUntil)
            }
        } else {
            _activeUsageSeconds.value = nextSeconds
            if (nextSeconds % 5 == 0) {
                viewModelScope.launch {
                    screenTimeStore.saveState(activeUid, nextSeconds, 0L)
                    if (nextSeconds % 15 == 0 || profile.activeUsageSeconds.toInt() == 0) {
                        syncScreenTimeInternal(nextSeconds, 0L)
                    }
                }
            }
        }
    }

    fun flushScreenTimeOnBackground() {
        val sec = _activeUsageSeconds.value
        val rest = _restUntilEpochMs.value
        viewModelScope.launch {
            screenTimeStore.saveState(activeUid, sec, rest)
            if ((profileState.value as? ResourceState.Success)?.data != null) {
                syncScreenTimeInternal(sec, rest)
            }
        }
    }

    fun attemptGuardianOverride(enteredPin: String, newPinIfUnset: String? = null): Boolean {
        val verified = verifyGuardianCredentials(enteredPin, newPinIfUnset)
        if (verified) {
            clearRestAfterOverride()
        }
        return verified
    }

    fun verifyGuardianCredentials(enteredPin: String, newPinIfUnset: String? = null): Boolean {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return false
        val storedHash = profile.guardianPinHash
        return if (!storedHash.isNullOrBlank()) {
            hashGuardianPin(enteredPin) == storedHash
        } else {
            val cleanNew = newPinIfUnset?.trim().orEmpty()
            if (cleanNew.length >= 4) {
                viewModelScope.launch {
                    val hashed = hashGuardianPin(cleanNew)
                    if (isGuestOfflineMode) offlineStore.setGuardianPinHash(hashed)
                    else repository.setGuardianPinHash(hashed)
                }
                true
            } else false
        }
    }

    fun completeGuardianUnlockAfterExercise() {
        clearRestAfterOverride()
        recordBodyExerciseCompleted()
    }

    fun recordBodyExerciseCompleted() {
        val currentProfile = (profileState.value as? ResourceState.Success)?.data
        val id = isIndonesian()
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.recordValidLearningActivity("approved_study")
            } else {
                repository.recordValidLearningActivity("approved_study", profileHint = currentProfile)
            }
            result.onSuccess { outcome ->
                _bannerMessage.value = if (id) {
                    "Senam peregangan selesai! Semangat lanjut belajar!"
                } else {
                    "Body stretch complete! Great job staying healthy!"
                }
                if (outcome.streakIncremented) {
                    _celebratedStreak.value = outcome.newStreak
                }
            }
        }
    }

    private fun clearRestAfterOverride() {
        _restUntilEpochMs.value = 0L
        _activeUsageSeconds.value = 0
        viewModelScope.launch {
            screenTimeStore.saveState(activeUid, 0, 0L)
            syncScreenTimeInternal(0, 0L)
        }
    }

    // --- Profile & Account ---

    fun completeProfileSetup(
        username: String,
        email: String,
        educationLevel: EducationLevel,
        grade: String,
        curriculum: String?,
        preferredSubjects: List<String>,
        preferredLanguage: String,
        companionName: String,
        guardianPin: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val cleanLang = normalizeSupportedLanguage(preferredLanguage)
            offlineStore.setAppLanguage(cleanLang)
            _currentLanguage.value = cleanLang
            val pinHash = guardianPin?.trim()?.takeIf { it.length >= 4 }?.let { hashGuardianPin(it) }
            val result = if (isGuestOfflineMode) {
                offlineStore.createProfile(
                    username = username,
                    email = email,
                    educationLevel = educationLevel,
                    grade = grade,
                    curriculum = curriculum,
                    preferredSubjects = preferredSubjects,
                    preferredLanguage = cleanLang,
                    companionName = companionName,
                    guardianPinHash = pinHash
                )
            } else {
                repository.createProfile(
                    username = username,
                    email = email,
                    educationLevel = educationLevel,
                    grade = grade,
                    curriculum = curriculum,
                    preferredSubjects = preferredSubjects,
                    preferredLanguage = cleanLang,
                    companionName = companionName,
                    guardianPinHash = pinHash
                )
            }
            result.onSuccess { onSuccess() }
                .onFailure {
                    onError(
                        it.localizedMessage ?: if (isIndonesian()) "Gagal menyimpan profil." else "Could not save profile."
                    )
                }
        }
    }

    fun updatePreferredLanguage(language: String) {
        val cleanLang = normalizeSupportedLanguage(language)
        _currentLanguage.value = cleanLang
        val id = isIndonesianLanguage(cleanLang)
        viewModelScope.launch {
            offlineStore.setAppLanguage(cleanLang)
            val result = if (isGuestOfflineMode) {
                offlineStore.updatePreferredLanguage(cleanLang)
            } else {
                repository.updatePreferredLanguage(cleanLang)
            }
            result.onSuccess {
                _bannerMessage.value = if (id) {
                    "Bahasa aplikasi diubah ke Bahasa Indonesia!"
                } else {
                    "App language switched to English!"
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal mengubah bahasa." else "Failed to change language."
            }
        }
    }

    fun updateLearningProfile(
        username: String,
        educationLevel: EducationLevel,
        grade: String,
        curriculum: String?,
        preferredSubjects: List<String>,
        preferredLanguage: String,
        companionName: String,
        onDone: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val cleanLang = normalizeSupportedLanguage(preferredLanguage)
            offlineStore.setAppLanguage(cleanLang)
            _currentLanguage.value = cleanLang
            val result = if (isGuestOfflineMode) {
                offlineStore.updateLearningProfile(
                    username = username,
                    educationLevel = educationLevel,
                    grade = grade,
                    curriculum = curriculum,
                    preferredSubjects = preferredSubjects,
                    preferredLanguage = cleanLang,
                    companionName = companionName
                )
            } else {
                repository.updateLearningProfile(
                    username = username,
                    educationLevel = educationLevel,
                    grade = grade,
                    curriculum = curriculum,
                    preferredSubjects = preferredSubjects,
                    preferredLanguage = cleanLang,
                    companionName = companionName
                )
            }
            result.onSuccess {
                val id = isIndonesianLanguage(cleanLang)
                _bannerMessage.value = if (id) "Profil belajar diperbarui!" else "Learning profile updated!"
                onDone(true, null)
            }.onFailure {
                val id = isIndonesian()
                onDone(false, it.localizedMessage ?: if (id) "Gagal memperbarui profil." else "Failed to update profile.")
            }
        }
    }

    fun updateNickname(newNickname: String) {
        viewModelScope.launch {
            val id = isIndonesian()
            val result = if (isGuestOfflineMode) {
                offlineStore.updateNickname(newNickname)
            } else {
                repository.updateNickname(newNickname)
            }
            result.onSuccess {
                _bannerMessage.value = if (id) "Nama panggilan diperbarui!" else "Nickname updated!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal mengubah nama." else "Failed to update nickname."
            }
        }
    }

    fun updateGuardianPin(pin: String) {
        val id = isIndonesian()
        if (pin.trim().length < 4) {
            _bannerMessage.value = if (id) "PIN Orang Tua minimal 4 angka." else "Guardian PIN must be at least 4 digits."
            return
        }
        viewModelScope.launch {
            val hashed = hashGuardianPin(pin)
            val result = if (isGuestOfflineMode) {
                offlineStore.setGuardianPinHash(hashed)
            } else {
                repository.setGuardianPinHash(hashed)
            }
            result.onSuccess {
                _bannerMessage.value = if (id) "PIN Orang Tua disimpan!" else "Guardian PIN saved!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal menyimpan PIN." else "Failed to save Guardian PIN."
            }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit, onError: (String) -> Unit) {
        val id = isIndonesian()
        viewModelScope.launch {
            if (isGuestOfflineMode) {
                offlineStore.clearOfflineDataAfterSync()
                screenTimeStore.clearState(activeUid)
                onDeleted()
            } else {
                repository.deleteAccountData()
                    .onSuccess {
                        screenTimeStore.clearState(activeUid)
                        onDeleted()
                    }
                    .onFailure {
                        onError(
                            it.localizedMessage ?: if (id) "Silakan masuk lagi sebelum menghapus akun." else "Please sign in again before deleting your account."
                        )
                    }
            }
        }
    }

    // --- Quizzes, Flashcards, Walkthrough, Shop, Quests ---

    fun submitQuizAttempt(
        subject: String,
        topic: String,
        score: Int,
        totalQuestions: Int,
        incorrectQuestions: List<String>
    ) {
        val currentProfile = (profileState.value as? ResourceState.Success)?.data
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.saveQuizAttempt(subject, topic, score, totalQuestions, incorrectQuestions)
            } else {
                repository.saveQuizAttempt(subject, topic, score, totalQuestions, incorrectQuestions, currentProfile)
            }
            val id = isIndonesian()
            result.onSuccess { outcome ->
                if (outcome.streakIncremented) {
                    _celebratedStreak.value = outcome.newStreak
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal menyimpan skor kuis." else "Failed to save quiz score."
            }
        }
    }

    fun updateDeckMastery(deckId: String, masteredCards: Int) {
        val currentProfile = (profileState.value as? ResourceState.Success)?.data
        val id = isIndonesian()
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.updateFlashcardMastery(deckId, masteredCards)
            } else {
                repository.updateFlashcardMastery(deckId, masteredCards, currentProfile)
            }
            result.onSuccess { outcome ->
                if (outcome.streakIncremented) {
                    _celebratedStreak.value = outcome.newStreak
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal menyimpan progres flashcard." else "Failed to save flashcard progress."
            }
        }
    }

    fun addStarterFlashcardDeck(subject: String, title: String, cards: List<String>) {
        val id = isIndonesian()
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.saveFlashcardDeck(subject, title, cards)
            } else {
                repository.saveFlashcardDeck(subject, title, cards)
            }
            result.onSuccess { deckId ->
                _pendingDeckId.value = deckId
                _bannerMessage.value = if (id) "Dek $subject ditambahkan: $title!" else "Added $subject deck: $title!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal menambahkan dek." else "Could not add deck."
            }
        }
    }

    fun completeWalkthroughLesson(title: String) {
        val currentProfile = (profileState.value as? ResourceState.Success)?.data
        val id = isIndonesian()
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.recordValidLearningActivity("approved_study")
            } else {
                repository.recordValidLearningActivity("approved_study", profileHint = currentProfile)
            }
            result.onSuccess { outcome ->
                _bannerMessage.value = if (id) "Pelajaran selesai: $title!" else "Completed walkthrough: $title!"
                if (outcome.streakIncremented) {
                    _celebratedStreak.value = outcome.newStreak
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal menyimpan poin pelajaran." else "Could not save walkthrough credit."
            }
        }
    }

    fun buyOrEquipCosmetic(cosmeticId: String) {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        val item = ShopCatalog.findById(cosmeticId) ?: return
        val isClothes = item.slot == com.example.data.model.CosmeticSlot.CLOTHES
        val id = isIndonesian()
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.buyOrEquipCosmetic(cosmeticId, item.priceCoins, isClothes)
            } else {
                repository.buyOrEquipCosmetic(cosmeticId, item.priceCoins, isClothes, profile)
            }
            result.onSuccess {
                val itemName = item.localizedName(id)
                _bannerMessage.value = if (id) "$itemName dipakai oleh ${profile.companionName}!" else "$itemName equipped on ${profile.companionName}!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Tidak bisa memakai item." else "Cannot equip item."
            }
        }
    }

    fun claimQuest(questId: String, rewardCoins: Int, rewardXp: Int) {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        val id = isIndonesian()
        viewModelScope.launch {
            val result = if (isGuestOfflineMode) {
                offlineStore.claimDailyQuest(questId, rewardCoins, rewardXp)
            } else {
                repository.claimDailyQuest(questId, rewardCoins, rewardXp, profile)
            }
            result.onSuccess { outcome ->
                _bannerMessage.value = if (id) {
                    "Hadiah misi diklaim: +$rewardCoins koin, +$rewardXp XP!"
                } else {
                    "Quest reward claimed: +$rewardCoins coins, +$rewardXp XP!"
                }
                if (outcome.streakIncremented) {
                    _celebratedStreak.value = outcome.newStreak
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal mengklaim misi." else "Could not claim quest."
            }
        }
    }

    // --- Private AI Chat (Chat ACIL - Online Only) ---

    fun selectConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
        _aiError.value = null
    }

    fun startNewAiConversation(subject: String = "General") {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        val id = isIndonesian()
        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            _aiError.value = if (id) {
                "Hubungkan internet dan masuk dengan Google untuk mulai chat dengan ${profile.companionName}."
            } else {
                "Connect to the internet and sign in with Google to start a live chat with ${profile.companionName}."
            }
            return
        }
        viewModelScope.launch {
            repository.createAiConversation("Chat ${profile.companionName}", subject)
                .onSuccess { convId ->
                    _activeConversationId.value = convId
                    _aiError.value = null
                }
                .onFailure {
                    _aiError.value = it.localizedMessage ?: if (id) "Gagal memulai sesi obrolan." else "Failed to start chat session."
                }
        }
    }

    fun sendAiMessage(userText: String, subjectHint: String? = null) {
        val cleanText = userText.trim()
        if (cleanText.isEmpty() || _aiIsBusy.value) return
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        val id = isIndonesian()

        if (isGuestOfflineMode) {
            _aiError.value = if (id) {
                "Masuk dengan Google dari Profil atau Pengaturan lalu sambungkan internet untuk chat dengan ${profile.companionName} AI."
            } else {
                "Sign in with Google from Profile or Settings and connect to the internet to chat with ${profile.companionName} AI."
            }
            return
        }
        if (!networkObserver.checkOnlineNow()) {
            _aiError.value = if (id) {
                "Kamu sedang offline. Sambungkan internet untuk mengirim pesan ke ${profile.companionName} AI."
            } else {
                "You're offline. Reconnect to the internet to send new messages to ${profile.companionName} AI."
            }
            return
        }

        viewModelScope.launch {
            _aiIsBusy.value = true
            _aiError.value = null
            _aiStreamingText.value = null

            val convId = _activeConversationId.value ?: run {
                val created = repository.createAiConversation(
                    title = cleanText.take(36),
                    subject = subjectHint ?: profile.preferredSubjects.firstOrNull() ?: "General"
                )
                created.getOrElse { err ->
                    _aiIsBusy.value = false
                    _aiError.value = err.localizedMessage ?: if (id) "Gagal membuat percakapan AI." else "Could not create AI conversation."
                    return@launch
                }
            }
            _activeConversationId.value = convId

            val historySnapshot = (aiMessagesState.value as? ResourceState.Success)?.data.orEmpty()
            val weakTopics = (quizAttemptsState.value as? ResourceState.Success)?.data
                ?.filter { it.incorrectQuestions.isNotEmpty() }
                ?.map { "${it.subject}: ${it.topic}" }
                ?.distinct()
                ?.take(5)
                .orEmpty()

            repository.saveAiMessage(convId, "user", cleanText)
                .onFailure { err ->
                    _aiIsBusy.value = false
                    _aiError.value = err.localizedMessage ?: if (id) "Gagal menyimpan pesan." else "Failed to save message."
                    return@launch
                }

            try {
                var finalReply = ""
                aiRepository.streamChatReply(profile, weakTopics, historySnapshot, cleanText).collect { partial ->
                    finalReply = partial
                    _aiStreamingText.value = partial
                }
                val actions = listOf(
                    "Explain This Topic",
                    "Generate Flashcards",
                    "Practice with Quiz",
                    "Find Learning Videos",
                    "Review My Mistakes"
                )
                repository.saveAiMessage(convId, "assistant", finalReply, actions)
                _aiStreamingText.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _aiStreamingText.value = null
                _aiError.value = if (id) {
                    "Gangguan koneksi Acil AI: ${e.localizedMessage ?: "Periksa internetmu lalu coba lagi."}"
                } else {
                    "Connection error with Acil AI: ${e.localizedMessage ?: "Please check your internet or App Check setup and retry."}"
                }
            } finally {
                _aiIsBusy.value = false
            }
        }
    }

    fun generateFlashcardsFromChat(topic: String, subject: String, onCreated: () -> Unit) {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        if (_aiIsBusy.value) return
        val id = isIndonesian()
        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            val msg = if (id) {
                "Hubungkan internet & Masuk Google untuk membuat dek flashcard AI baru. Dek mata pelajaran tetap tersedia offline!"
            } else {
                "Connect to the internet (and Google Sign-In) to generate new AI flashcard decks. You can still study all subject decks offline!"
            }
            _aiError.value = msg
            _bannerMessage.value = msg
            return
        }
        viewModelScope.launch {
            _aiIsBusy.value = true
            _aiError.value = null
            aiRepository.generateFlashcardDeck(profile, subject, topic)
                .onSuccess { generated ->
                    repository.saveFlashcardDeck(generated.subject, generated.deckName, generated.cards)
                        .onSuccess { deckId ->
                            _pendingDeckId.value = deckId
                            _bannerMessage.value = if (id) "Dek dibuat: ${generated.deckName}" else "Generated deck: ${generated.deckName}"
                            onCreated()
                        }
                        .onFailure {
                            _aiError.value = it.localizedMessage ?: if (id) "Gagal menyimpan dek AI." else "Failed to save generated deck."
                        }
                }
                .onFailure { err ->
                    _aiError.value = if (id) {
                        "Gagal membuat flashcard: ${err.localizedMessage ?: "Coba lagi."}"
                    } else {
                        "Could not generate flashcards: ${err.localizedMessage ?: "Try again."}"
                    }
                }
            _aiIsBusy.value = false
        }
    }

    fun generateQuizFromChat(topic: String, subject: String, onReady: () -> Unit) {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        if (_aiIsBusy.value) return
        val id = isIndonesian()
        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            val msg = if (id) {
                "Hubungkan internet & Masuk Google untuk membuat kuis AI. Semua kuis kurikulum bekerja offline!"
            } else {
                "Connect to the internet (and Google Sign-In) to generate custom AI quizzes. All curriculum quizzes work offline!"
            }
            _aiError.value = msg
            _bannerMessage.value = msg
            return
        }
        viewModelScope.launch {
            _aiIsBusy.value = true
            _aiError.value = null
            val tag = profile.curriculum?.takeIf { it.isNotBlank() } ?: "AI Curriculum (${profile.grade})"
            aiRepository.generateTopicQuiz(profile, subject, topic)
                .onSuccess { questions ->
                    _aiGeneratedQuiz.value = AiGeneratedQuizSession(subject, topic, questions, tag)
                    onReady()
                }
                .onFailure { err ->
                    _aiError.value = if (id) {
                        "Gagal membuat kuis: ${err.localizedMessage ?: "Coba lagi."}"
                    } else {
                        "Could not generate quiz: ${err.localizedMessage ?: "Try again."}"
                    }
                }
            _aiIsBusy.value = false
        }
    }

    fun generateNextCurriculumQuiz(previousTopic: String, preferredSubject: String) {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        if (_aiIsBusy.value) return
        val id = isIndonesian()
        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            _bannerMessage.value = if (id) {
                "Gunakan Kuis Berikutnya secara offline atau sambungkan internet untuk kuis AI baru."
            } else {
                "Use Next Quiz offline or connect online for custom AI quizzes."
            }
            return
        }
        val pool = profile.preferredSubjects.ifEmpty { listOf("Math", "Science", "English") }
        val prevIdx = pool.indexOfFirst { it.equals(preferredSubject, ignoreCase = true) }
        val nextSubject = if (prevIdx >= 0) pool[(prevIdx + 1) % pool.size] else pool.first()
        val curriculumLabel = profile.curriculum?.takeIf { it.isNotBlank() } ?: profile.grade
        val nextTopic = if (id) {
            "Tantangan $nextSubject berikutnya ($curriculumLabel, setelah '$previousTopic')"
        } else {
            "Next $nextSubject challenge ($curriculumLabel, after '$previousTopic')"
        }

        viewModelScope.launch {
            _aiIsBusy.value = true
            _aiError.value = null
            aiRepository.generateTopicQuiz(profile, nextSubject, nextTopic)
                .onSuccess { questions ->
                    _aiGeneratedQuiz.value = AiGeneratedQuizSession(
                        subject = nextSubject,
                        topic = if (id) "Kuis Lanjutan $nextSubject" else "$nextSubject Follow-Up Quiz",
                        questions = questions,
                        curriculumTag = curriculumLabel
                    )
                }
                .onFailure { err ->
                    _bannerMessage.value = if (id) {
                        "Gagal membuat kuis AI lanjutan: ${err.localizedMessage ?: "Coba lagi."}"
                    } else {
                        "Could not generate AI follow-up quiz: ${err.localizedMessage ?: "Try again."}"
                    }
                }
            _aiIsBusy.value = false
        }
    }

    fun reviewMistakesWithAi() {
        val id = isIndonesian()
        val attempts = (quizAttemptsState.value as? ResourceState.Success)?.data.orEmpty()
        val recentMistakes = attempts.flatMap { attempt ->
            attempt.incorrectQuestions.map { "[${attempt.subject} - ${attempt.topic}] $it" }
        }.take(5)

        if (recentMistakes.isEmpty()) {
            val warmUp = if (id) {
                "Aku belum punya catatan kesalahan kuis! Boleh beri aku latihan singkat sesuai kelasku?"
            } else {
                "I don't have any recorded quiz mistakes yet! Can you give me a quick warm-up challenge for my grade?"
            }
            sendAiMessage(warmUp)
        } else {
            val prompt = if (id) {
                "Tolong ulas kesalahan kuisku baru-baru ini langkah demi langkah dan jelaskan cara mengerjakannya dengan jelas:\n" +
                    recentMistakes.joinToString("\n")
            } else {
                "Please review my recent quiz mistakes step-by-step and explain how to solve each one clearly:\n" +
                    recentMistakes.joinToString("\n")
            }
            sendAiMessage(prompt)
        }
    }

    // --- Community Group Chat (Online Only) ---

    fun notifyBadWordRemoved() {
        _groupModerationNotice.value = if (isIndonesian()) {
            "Kata kasar atau bahasa tidak pantas (Indonesia, Inggris, maupun bahasa lainnya) dihapus otomatis."
        } else {
            "Harsh words or inappropriate language (Indonesian, English, or any other language) deleted automatically."
        }
    }

    fun sendGroupMessage(content: String) {
        val profile = (profileState.value as? ResourceState.Success)?.data ?: return
        val clean = content.trim()
        if (clean.isEmpty()) return
        val id = isIndonesian()

        if (ChatContentFilter.containsInappropriateLanguage(clean)) {
            val warning = if (id) {
                "Pesan dihapus otomatis: kata kasar dalam bahasa Indonesia, Inggris, atau bahasa apa pun dilarang di Grup Chat."
            } else {
                "Message deleted automatically: harsh words in Indonesian, English, or any other language are not allowed in Chat Group."
            }
            _groupModerationNotice.value = warning
            _bannerMessage.value = warning
            return
        }

        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            _bannerMessage.value = if (id) {
                "Hubungkan internet & Masuk Google untuk mengirim pesan di Grup Chat."
            } else {
                "Connect to the internet (and Google Sign-In) to post in Chat Group."
            }
            return
        }
        _groupModerationNotice.value = null
        viewModelScope.launch {
            repository.sendGroupMessage(profile, clean)
                .onFailure { err ->
                    val msg = err.localizedMessage ?: if (id) "Gagal mengirim pesan." else "Could not send message."
                    if ("inappropriate" in msg.lowercase() || "bad words" in msg.lowercase() || "kata kasar" in msg.lowercase()) {
                        _groupModerationNotice.value = msg
                    }
                    _bannerMessage.value = msg
                }
        }
    }

    fun removeOwnGroupMessage(messageId: String) {
        val id = isIndonesian()
        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            _bannerMessage.value = if (id) "Hubungkan internet untuk menghapus pesan grup." else "Connect to the internet to delete group messages."
            return
        }
        viewModelScope.launch {
            repository.removeOwnGroupMessage(messageId)
                .onSuccess { _bannerMessage.value = if (id) "Pesan dihapus." else "Message deleted." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal menghapus pesan." else "Could not delete message." }
        }
    }

    fun blockCommunityUser(blockedUserId: String, blockedName: String) {
        if (isGuestOfflineMode) return
        val id = isIndonesian()
        viewModelScope.launch {
            repository.blockUser(blockedUserId, blockedName)
                .onSuccess { _bannerMessage.value = if (id) "$blockedName diblokir." else "Blocked $blockedName." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal memblokir pengguna." else "Failed to block user." }
        }
    }

    fun unblockCommunityUser(blockedUserId: String) {
        if (isGuestOfflineMode) return
        val id = isIndonesian()
        viewModelScope.launch {
            repository.unblockUser(blockedUserId)
                .onSuccess { _bannerMessage.value = if (id) "Blokir pengguna dibuka." else "User unblocked." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal membuka blokir." else "Failed to unblock user." }
        }
    }

    fun reportCommunityMessage(messageId: String, reason: String) {
        val id = isIndonesian()
        if (isGuestOfflineMode || !networkObserver.checkOnlineNow()) {
            _bannerMessage.value = if (id) "Hubungkan internet untuk melaporkan pesan." else "Connect to the internet to report messages."
            return
        }
        viewModelScope.launch {
            repository.reportGroupMessage(messageId, reason)
                .onSuccess {
                    _bannerMessage.value = if (id) {
                        "Laporan terkirim. Terima kasih telah menjaga keamanan BLOKYS!"
                    } else {
                        "Report submitted. Thank you for keeping BLOKYS safe!"
                    }
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: if (id) "Gagal mengirim laporan." else "Failed to submit report." }
        }
    }
}
