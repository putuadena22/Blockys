package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.ChatContentFilter
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import com.example.data.model.BlokysCurriculum
import com.example.data.model.EducationLevel
import com.example.data.model.FlashcardDeck
import com.example.data.model.GroupMessage
import com.example.data.model.QuizAttempt
import com.example.data.model.StreakOutcome
import com.example.data.model.UserBlock
import com.example.data.model.UserProfile
import com.example.data.model.normalizeSupportedLanguage
import com.google.android.gms.tasks.Task
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BlokysRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val isOnlineProvider: () -> Boolean = { true }
) {
    init {
        configureBlokysFirestore(db)
    }

    constructor(context: Context, isOnlineProvider: () -> Boolean = { true }) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        isOnlineProvider = isOnlineProvider
    )

    private suspend fun <T> Task<T>.awaitOnlineOrEnqueue(op: OperationType, path: String) {
        if (isOnlineProvider()) {
            withTimeoutOrNull(3_500L) { await() }
        } else {
            addOnFailureListener { e -> handleFirestoreError(e, op, path) }
        }
    }

    private suspend fun DocumentReference.getCacheFirst(): DocumentSnapshot? {
        if (isOnlineProvider()) {
            val server = runCatching { withTimeoutOrNull(3_000L) { get().await() } }.getOrNull()
            if (server != null) return server
        }
        return runCatching { get(Source.CACHE).await() }.getOrNull()
    }

    private suspend fun Query.getCacheFirst(): QuerySnapshot? {
        if (isOnlineProvider()) {
            val server = runCatching { withTimeoutOrNull(3_000L) { get().await() } }.getOrNull()
            if (server != null) return server
        }
        return runCatching { get(Source.CACHE).await() }.getOrNull()
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun todayIsoDate(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Calendar.getInstance().time)
    }

    private fun yesterdayIsoDate(todayIso: String): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val parsed = runCatching { fmt.parse(todayIso) }.getOrNull()
        if (parsed != null) cal.time = parsed
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return fmt.format(cal.time)
    }

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String?) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeQuizAttempts(uid: String): Flow<List<QuizAttempt>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/quiz_attempts"
        emitAll(
            db.collection("users").document(uid).collection("quiz_attempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeFlashcardDecks(uid: String): Flow<List<FlashcardDeck>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/flashcard_decks"
        emitAll(
            db.collection("users").document(uid).collection("flashcard_decks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FlashcardDeck::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAiConversations(uid: String): Flow<List<AiConversation>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/ai_conversations"
        emitAll(
            db.collection("users").document(uid).collection("ai_conversations")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AiConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAiMessages(uid: String, conversationId: String): Flow<List<AiMessage>> = flow {
        require(uid.isNotBlank() && conversationId.isNotBlank())
        val path = "users/$uid/ai_conversations/$conversationId/messages"
        emitAll(
            db.collection("users").document(uid)
                .collection("ai_conversations").document(conversationId)
                .collection("messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeGroupMessages(): Flow<List<GroupMessage>> = flow {
        val uid = requireUserId()
        val path = "group_messages"
        emitAll(
            db.collection("group_messages")
                .whereEqualTo("removed", false)
                .snapshots()
                .map { snap ->
                    val msgs = snap.toObjects(GroupMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    // Instantly purge any own message containing bad words from Firestore,
                    // and hide any inappropriate message from the UI stream immediately.
                    msgs.forEach { msg ->
                        if (!msg.removed && msg.userId == uid && msg.id.isNotBlank() &&
                            ChatContentFilter.containsInappropriateLanguage(msg.content)
                        ) {
                            db.collection("group_messages").document(msg.id).delete()
                                .addOnFailureListener { e ->
                                    handleFirestoreError(e, OperationType.DELETE, "$path/${msg.id}")
                                }
                        }
                    }
                    msgs.filter { !it.removed && !ChatContentFilter.containsInappropriateLanguage(it.content) }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeBlockedUsers(uid: String): Flow<List<UserBlock>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/blocked_users"
        emitAll(
            db.collection("users").document(uid).collection("blocked_users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserBlock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createProfile(
        username: String,
        email: String,
        educationLevel: EducationLevel,
        grade: String,
        curriculum: String?,
        preferredSubjects: List<String>,
        preferredLanguage: String,
        companionName: String,
        guardianPinHash: String?
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = username.trim().take(30)
            require(cleanName.length >= 2) { "Nickname must be at least 2 characters" }
            val cleanCompanion = companionName.trim().ifBlank { "Acil" }.take(24)
            val cleanLanguage = normalizeSupportedLanguage(preferredLanguage)

            val profile = UserProfile(
                userId = uid,
                username = cleanName,
                email = email.ifBlank { auth.currentUser?.email ?: "student@blokys.app" }.take(120),
                educationLevel = educationLevel.code,
                grade = grade.take(24),
                curriculum = curriculum?.trim()?.take(60)?.takeIf { it.isNotBlank() },
                preferredSubjects = preferredSubjects.take(15),
                preferredLanguage = cleanLanguage,
                companionName = cleanCompanion,
                xp = 20L,
                coins = 60L,
                dailyPoints = 0L,
                currentStreak = 0L,
                longestStreak = 0L,
                equippedClothes = "shirt_lightbulb",
                equippedAccessories = emptyList(),
                ownedCosmetics = listOf("shirt_lightbulb"),
                activeUsageSeconds = 0L,
                restUntilEpochMs = 0L,
                guardianPinHash = guardianPinHash,
                claimedQuests = emptyList()
            )
            db.collection("users").document(uid).set(profile.toCreateMap())
                .awaitOnlineOrEnqueue(OperationType.CREATE, path)
            seedStarterDecksIfEmpty(uid, educationLevel, preferredSubjects)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterDecksIfEmpty(
        uid: String,
        level: EducationLevel,
        preferredSubjects: List<String>
    ) {
        val existing = db.collection("users").document(uid).collection("flashcard_decks")
            .limit(1).getCacheFirst()
        if (existing != null && !existing.isEmpty) return
        val allStarters = BlokysCurriculum.starterDecksFor(level)
        val matched = allStarters.filter { (subj, _, _) -> subj in preferredSubjects }
        val starters = (matched + allStarters).distinctBy { it.second }.take(4)
        starters.forEach { (subject, title, cards) ->
            val docRef = db.collection("users").document(uid).collection("flashcard_decks").document()
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject.take(40),
                "deckName" to title.take(80),
                "masteredCards" to 0L,
                "totalCards" to cards.size.toLong(),
                "cards" to cards.take(50),
                "lastReviewedAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).awaitOnlineOrEnqueue(OperationType.CREATE, docRef.path)
        }
    }

    suspend fun updateLearningProfile(
        username: String,
        educationLevel: EducationLevel,
        grade: String,
        curriculum: String?,
        preferredSubjects: List<String>,
        preferredLanguage: String,
        companionName: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = username.trim().take(30)
            require(cleanName.length >= 2) { "Nickname must be at least 2 characters" }
            val cleanCompanion = companionName.trim().ifBlank { "Acil" }.take(24)
            val cleanLanguage = normalizeSupportedLanguage(preferredLanguage)

            val updates = mutableMapOf<String, Any>(
                "username" to cleanName,
                "educationLevel" to educationLevel.code,
                "grade" to grade.take(24),
                "preferredSubjects" to preferredSubjects.take(15),
                "preferredLanguage" to cleanLanguage,
                "companionName" to cleanCompanion,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanCurriculum = curriculum?.trim()?.take(60)
            if (!cleanCurriculum.isNullOrBlank()) {
                updates["curriculum"] = cleanCurriculum
            } else {
                updates["curriculum"] = FieldValue.delete()
            }
            db.collection("users").document(uid).update(updates)
                .awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(preferredLanguage: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val clean = normalizeSupportedLanguage(preferredLanguage)
            db.collection("users").document(uid).update(
                mapOf("preferredLanguage" to clean, "updatedAt" to FieldValue.serverTimestamp())
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNickname(newNickname: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val clean = newNickname.trim().take(30)
            require(clean.length >= 2) { "Nickname must be at least 2 characters" }
            db.collection("users").document(uid).update(
                mapOf("username" to clean, "updatedAt" to FieldValue.serverTimestamp())
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setGuardianPinHash(pinHash: String?): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val value: Any = if (!pinHash.isNullOrBlank()) pinHash.take(128) else FieldValue.delete()
            db.collection("users").document(uid).update(
                mapOf("guardianPinHash" to value, "updatedAt" to FieldValue.serverTimestamp())
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordValidLearningActivity(
        activityType: String,
        todayIso: String = todayIsoDate(),
        profileHint: UserProfile? = null
    ): Result<StreakOutcome> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid/daily_activity_logs/$todayIso"
            val logRef = db.collection("users").document(uid)
                .collection("daily_activity_logs").document(todayIso)
            val existingLog = logRef.getCacheFirst()
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.getCacheFirst()
            val currentStreak = userSnap?.getLong("currentStreak") ?: profileHint?.currentStreak ?: 0L
            val lastDate = userSnap?.getString("lastStreakDate") ?: profileHint?.lastStreakDate
            if ((existingLog != null && existingLog.exists()) || lastDate == todayIso) {
                return Result.success(StreakOutcome(streakIncremented = false, newStreak = currentStreak))
            }

            logRef.set(
                mapOf(
                    "userId" to uid,
                    "activityDate" to todayIso,
                    "activityType" to activityType,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.WRITE, path)

            val longestStreak = userSnap?.getLong("longestStreak") ?: profileHint?.longestStreak ?: 0L
            val yesterday = yesterdayIsoDate(todayIso)
            val newStreak = if (lastDate == yesterday) currentStreak + 1L else 1L
            val newLongest = maxOf(longestStreak, newStreak)

            userRef.update(
                mapOf(
                    "currentStreak" to newStreak,
                    "longestStreak" to newLongest,
                    "lastStreakDate" to todayIso,
                    "xp" to FieldValue.increment(15L),
                    "coins" to FieldValue.increment(10L),
                    "dailyPoints" to FieldValue.increment(15L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, "users/$uid")
            Result.success(StreakOutcome(streakIncremented = true, newStreak = newStreak))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuizAttempt(
        subject: String,
        topic: String,
        score: Int,
        totalQuestions: Int,
        incorrectQuestions: List<String>,
        profileHint: UserProfile? = null
    ): Result<StreakOutcome> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid/quiz_attempts"
            val attemptRef = db.collection("users").document(uid).collection("quiz_attempts").document()
            path = attemptRef.path
            attemptRef.set(
                mapOf(
                    "userId" to uid,
                    "subject" to subject.take(40),
                    "topic" to topic.take(80),
                    "score" to score.toLong(),
                    "totalQuestions" to totalQuestions.coerceAtLeast(1).toLong(),
                    "incorrectQuestions" to incorrectQuestions.take(50).map { it.take(300) },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.CREATE, path)

            val earnedXp = (score * 10 + 10).toLong()
            val earnedCoins = (score * 5 + 5).toLong()
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to FieldValue.increment(earnedXp),
                    "coins" to FieldValue.increment(earnedCoins),
                    "dailyPoints" to FieldValue.increment(earnedXp),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, "users/$uid")

            recordValidLearningActivity("quiz", profileHint = profileHint)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFlashcardDeck(
        subject: String,
        deckName: String,
        cardsEncoded: List<String>
    ): Result<String> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanCards = cardsEncoded.filter { it.isNotBlank() }.take(50)
            require(cleanCards.isNotEmpty()) { "Deck must contain at least one card" }
            val docRef = db.collection("users").document(uid).collection("flashcard_decks").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "subject" to subject.take(40).ifBlank { "General" },
                    "deckName" to deckName.take(80).ifBlank { "Study Deck" },
                    "masteredCards" to 0L,
                    "totalCards" to cleanCards.size.toLong(),
                    "cards" to cleanCards,
                    "lastReviewedAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.CREATE, path)
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFlashcardMastery(
        deckId: String,
        masteredCards: Int,
        profileHint: UserProfile? = null
    ): Result<StreakOutcome> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid/flashcard_decks/$deckId"
            val deckRef = db.collection("users").document(uid).collection("flashcard_decks").document(deckId)
            val snap = deckRef.getCacheFirst()
            val total = (snap?.getLong("totalCards") ?: masteredCards.toLong().coerceAtLeast(1L)).toInt()
            val clamped = masteredCards.coerceIn(0, total).toLong()
            deckRef.update(
                mapOf(
                    "masteredCards" to clamped,
                    "lastReviewedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to FieldValue.increment(10L),
                    "coins" to FieldValue.increment(5L),
                    "dailyPoints" to FieldValue.increment(10L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, "users/$uid")
            recordValidLearningActivity("flashcard", profileHint = profileHint)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyOrEquipCosmetic(
        cosmeticId: String,
        priceCoins: Int,
        isClothes: Boolean,
        currentProfile: UserProfile
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val owned = currentProfile.ownedCosmetics.toMutableList()
            var coins = currentProfile.coins
            if (cosmeticId !in owned) {
                require(coins >= priceCoins) { "Not enough coins!" }
                coins -= priceCoins.toLong()
                owned.add(cosmeticId)
            }
            val updates = mutableMapOf<String, Any>(
                "coins" to coins,
                "ownedCosmetics" to owned.take(50),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isClothes) {
                updates["equippedClothes"] = cosmeticId
            } else {
                val acc = currentProfile.equippedAccessories.toMutableList()
                if (cosmeticId in acc) acc.remove(cosmeticId) else acc.add(cosmeticId)
                updates["equippedAccessories"] = acc.take(10)
            }
            db.collection("users").document(uid).update(updates)
                .awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyQuest(
        questId: String,
        rewardCoins: Int,
        rewardXp: Int,
        currentProfile: UserProfile
    ): Result<StreakOutcome> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val key = "${todayIsoDate()}:$questId"
            if (key in currentProfile.claimedQuests) {
                return Result.success(StreakOutcome(false, currentProfile.currentStreak))
            }
            val updatedClaims = (currentProfile.claimedQuests + key).takeLast(100)
            db.collection("users").document(uid).update(
                mapOf(
                    "claimedQuests" to updatedClaims,
                    "coins" to FieldValue.increment(rewardCoins.toLong()),
                    "xp" to FieldValue.increment(rewardXp.toLong()),
                    "dailyPoints" to FieldValue.increment(rewardXp.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            recordValidLearningActivity("quest", profileHint = currentProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncScreenTime(activeSeconds: Int, restUntilEpochMs: Long): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "activeUsageSeconds" to activeSeconds.coerceIn(0, 7200).toLong(),
                    "restUntilEpochMs" to restUntilEpochMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.UPDATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createAiConversation(title: String, subject: String): Result<String> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("ai_conversations").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().ifBlank { "Study with Acil" }.take(100),
                    "subject" to subject.trim().ifBlank { "General" }.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAiMessage(
        conversationId: String,
        role: String,
        content: String,
        suggestedActions: List<String> = emptyList()
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val convRef = db.collection("users").document(uid).collection("ai_conversations").document(conversationId)
            val msgRef = convRef.collection("messages").document()
            path = msgRef.path
            msgRef.set(
                mapOf(
                    "userId" to uid,
                    "conversationId" to conversationId,
                    "role" to role,
                    "content" to content.take(8000),
                    "suggestedActions" to suggestedActions.take(10),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            convRef.update(mapOf("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendGroupMessage(profile: UserProfile, content: String): Result<Unit> {
        var path = "group_messages"
        return try {
            if (!isOnlineProvider()) {
                return Result.failure(IllegalStateException("Connect to the internet to send Chat Group messages."))
            }
            val uid = requireUserId()
            val clean = content.trim().take(500)
            require(clean.isNotEmpty()) { "Message cannot be empty" }
            if (ChatContentFilter.containsInappropriateLanguage(clean)) {
                return Result.failure(
                    IllegalArgumentException("Message instantly deleted: bad words or inappropriate language are not allowed in Chat Group.")
                )
            }
            val ref = db.collection("group_messages").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "senderName" to profile.username.take(30).ifBlank { "Student" },
                    "educationLevel" to profile.educationLevel,
                    "content" to clean,
                    "removed" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.CREATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeOwnGroupMessage(messageId: String): Result<Unit> {
        val path = "group_messages/$messageId"
        return try {
            if (!isOnlineProvider()) {
                return Result.failure(IllegalStateException("Connect to the internet to delete group messages."))
            }
            require(messageId.isNotBlank()) { "Invalid message ID" }
            requireUserId()
            db.collection("group_messages").document(messageId).delete()
                .awaitOnlineOrEnqueue(OperationType.DELETE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun blockUser(blockedUserId: String, blockedName: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(blockedUserId != uid) { "Cannot block yourself" }
            val ref = db.collection("users").document(uid).collection("blocked_users").document(blockedUserId)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "blockedUserId" to blockedUserId,
                    "blockedName" to blockedName.take(40).ifBlank { "Member" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.CREATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(blockedUserId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid/blocked_users/$blockedUserId"
            db.collection("users").document(uid).collection("blocked_users").document(blockedUserId).delete()
                .awaitOnlineOrEnqueue(OperationType.DELETE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reportGroupMessage(messageId: String, reason: String): Result<Unit> {
        var path = "message_reports"
        return try {
            if (!isOnlineProvider()) {
                return Result.failure(IllegalStateException("Connect to the internet to submit a report."))
            }
            val uid = requireUserId()
            val ref = db.collection("message_reports").document()
            path = ref.path
            ref.set(
                mapOf(
                    "messageId" to messageId,
                    "reporterId" to uid,
                    "reason" to reason.trim().ifBlank { "Inappropriate content" }.take(200),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).awaitOnlineOrEnqueue(OperationType.CREATE, path)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        var path = "users"
        return try {
            if (!isOnlineProvider()) {
                return Result.failure(IllegalStateException("Connect to the internet to delete your cloud account."))
            }
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            path = "users/$uid"
            val userDoc = db.collection("users").document(uid)

            // Clean subcollections
            for (sub in listOf("quiz_attempts", "flashcard_decks", "daily_activity_logs", "blocked_users")) {
                val snaps = userDoc.collection(sub).get().await()
                snaps.documents.forEach { it.reference.delete().await() }
            }
            val convs = userDoc.collection("ai_conversations").get().await()
            convs.documents.forEach { conv ->
                val msgs = conv.reference.collection("messages").get().await()
                msgs.documents.forEach { it.reference.delete().await() }
                conv.reference.delete().await()
            }
            userDoc.delete().await()
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
