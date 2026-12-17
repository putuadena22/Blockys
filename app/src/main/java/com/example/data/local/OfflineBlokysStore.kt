package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BlokysCurriculum
import com.example.data.model.DailyActivityLog
import com.example.data.model.EducationLevel
import com.example.data.model.FlashcardDeck
import com.example.data.model.QuizAttempt
import com.example.data.model.StreakOutcome
import com.example.data.model.UserProfile
import com.example.data.model.normalizeSupportedLanguage
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

const val OFFLINE_LOCAL_UID = "offline_local"

private val Context.offlineBlokysDataStore by preferencesDataStore(name = "blokys_offline_study")

data class OfflineStudyBundle(
    val profile: UserProfile,
    val attempts: List<QuizAttempt>,
    val decks: List<FlashcardDeck>,
    val activityLogs: List<DailyActivityLog>
)

/**
 * DataStore-backed local study store enabling complete offline usage of BLOKYS
 * (profile setup, quizzes, flashcards, streaks, daily quests, shop, rewards, and rest timer),
 * plus seamless upload/merge when the learner signs into Google online later.
 */
class OfflineBlokysStore(private val context: Context) {

    private companion object {
        val KEY_OFFLINE_SESSION_ACTIVE = booleanPreferencesKey("offline_session_active")
        val KEY_PENDING_SYNC = booleanPreferencesKey("offline_pending_sync")
        val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")
        val KEY_PROFILE_JSON = stringPreferencesKey("offline_profile_json")
        val KEY_ATTEMPTS_JSON = stringPreferencesKey("offline_attempts_json")
        val KEY_DECKS_JSON = stringPreferencesKey("offline_decks_json")
        val KEY_ACTIVITY_LOGS_JSON = stringPreferencesKey("offline_activity_logs_json")
    }

    fun observeAppLanguage(): Flow<String> =
        context.offlineBlokysDataStore.data.map { normalizeSupportedLanguage(it[KEY_APP_LANGUAGE]) }

    suspend fun setAppLanguage(language: String) {
        val norm = normalizeSupportedLanguage(language)
        context.offlineBlokysDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = norm
        }
    }

    fun observeOfflineSessionActive(): Flow<Boolean> =
        context.offlineBlokysDataStore.data.map { it[KEY_OFFLINE_SESSION_ACTIVE] ?: false }

    fun observeHasOfflineProfile(): Flow<Boolean> =
        context.offlineBlokysDataStore.data.map { !it[KEY_PROFILE_JSON].isNullOrBlank() }

    suspend fun hasPendingSync(): Boolean {
        val prefs = context.offlineBlokysDataStore.data.first()
        return (prefs[KEY_PENDING_SYNC] == true) && !prefs[KEY_PROFILE_JSON].isNullOrBlank()
    }

    suspend fun enterOfflineMode() {
        context.offlineBlokysDataStore.edit { prefs ->
            prefs[KEY_OFFLINE_SESSION_ACTIVE] = true
        }
    }

    suspend fun exitOfflineMode() {
        context.offlineBlokysDataStore.edit { prefs ->
            prefs[KEY_OFFLINE_SESSION_ACTIVE] = false
        }
    }

    fun observeProfile(): Flow<UserProfile?> =
        context.offlineBlokysDataStore.data.map { prefs ->
            prefs[KEY_PROFILE_JSON]?.takeIf { it.isNotBlank() }?.let(::decodeProfile)
        }

    fun observeQuizAttempts(): Flow<List<QuizAttempt>> =
        context.offlineBlokysDataStore.data.map { prefs ->
            decodeAttempts(prefs[KEY_ATTEMPTS_JSON])
        }

    fun observeFlashcardDecks(): Flow<List<FlashcardDeck>> =
        context.offlineBlokysDataStore.data.map { prefs ->
            decodeDecks(prefs[KEY_DECKS_JSON])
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
    ): Result<Unit> = runCatching {
        val cleanName = username.trim().take(30)
        require(cleanName.length >= 2) { "Nickname must be at least 2 characters" }
        val cleanCompanion = companionName.trim().ifBlank { "Acil" }.take(24)
        val cleanLanguage = normalizeSupportedLanguage(preferredLanguage)

        val profile = UserProfile(
            id = OFFLINE_LOCAL_UID,
            userId = OFFLINE_LOCAL_UID,
            username = cleanName,
            email = email.ifBlank { "offline@blokys.local" }.take(120),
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

        context.offlineBlokysDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = cleanLanguage
            prefs[KEY_PROFILE_JSON] = encodeProfile(profile)
            prefs[KEY_PENDING_SYNC] = true
            val existingDecks = decodeDecks(prefs[KEY_DECKS_JSON])
            if (existingDecks.isEmpty()) {
                val allStarters = BlokysCurriculum.starterDecksFor(educationLevel)
                val matched = allStarters.filter { (subj, _, _) -> subj in preferredSubjects }
                val starters = (matched + allStarters).distinctBy { it.second }.take(4)
                val now = Timestamp(Date())
                val seeded = starters.map { (subject, title, cards) ->
                    FlashcardDeck(
                        id = UUID.randomUUID().toString(),
                        userId = OFFLINE_LOCAL_UID,
                        subject = subject.take(40),
                        deckName = title.take(80),
                        masteredCards = 0L,
                        totalCards = cards.size.toLong(),
                        cards = cards.take(50),
                        lastReviewedAt = now,
                        createdAt = now,
                        updatedAt = now
                    )
                }
                prefs[KEY_DECKS_JSON] = encodeDecks(seeded)
            }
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
    ): Result<Unit> = runCatching {
        val cleanName = username.trim().take(30)
        require(cleanName.length >= 2) { "Nickname must be at least 2 characters" }
        val cleanCompanion = companionName.trim().ifBlank { "Acil" }.take(24)
        val cleanLanguage = normalizeSupportedLanguage(preferredLanguage)

        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            val updated = current.copy(
                username = cleanName,
                educationLevel = educationLevel.code,
                grade = grade.take(24),
                curriculum = curriculum?.trim()?.take(60)?.takeIf { it.isNotBlank() },
                preferredSubjects = preferredSubjects.take(15),
                preferredLanguage = cleanLanguage,
                companionName = cleanCompanion
            )
            prefs[KEY_APP_LANGUAGE] = cleanLanguage
            prefs[KEY_PROFILE_JSON] = encodeProfile(updated)
            prefs[KEY_PENDING_SYNC] = true
        }
    }

    suspend fun updatePreferredLanguage(preferredLanguage: String): Result<Unit> = runCatching {
        val cleanLanguage = normalizeSupportedLanguage(preferredLanguage)
        context.offlineBlokysDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = cleanLanguage
            val current = decodeProfile(prefs[KEY_PROFILE_JSON])
            if (current != null) {
                prefs[KEY_PROFILE_JSON] = encodeProfile(current.copy(preferredLanguage = cleanLanguage))
                prefs[KEY_PENDING_SYNC] = true
            }
        }
    }

    suspend fun updateNickname(newNickname: String): Result<Unit> = runCatching {
        val clean = newNickname.trim().take(30)
        require(clean.length >= 2) { "Nickname must be at least 2 characters" }
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            prefs[KEY_PROFILE_JSON] = encodeProfile(current.copy(username = clean))
            prefs[KEY_PENDING_SYNC] = true
        }
    }

    suspend fun setGuardianPinHash(pinHash: String?): Result<Unit> = runCatching {
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            prefs[KEY_PROFILE_JSON] = encodeProfile(
                current.copy(guardianPinHash = pinHash?.takeIf { it.isNotBlank() }?.take(128))
            )
            prefs[KEY_PENDING_SYNC] = true
        }
    }

    suspend fun syncScreenTime(activeSeconds: Int, restUntilEpochMs: Long) {
        context.offlineBlokysDataStore.edit { prefs ->
            val current = prefs[KEY_PROFILE_JSON]?.let(::decodeProfile) ?: return@edit
            val updated = current.copy(
                activeUsageSeconds = activeSeconds.coerceIn(0, 7200).toLong(),
                restUntilEpochMs = restUntilEpochMs.coerceAtLeast(0L)
            )
            prefs[KEY_PROFILE_JSON] = encodeProfile(updated)
        }
    }

    suspend fun recordValidLearningActivity(
        activityType: String,
        todayIso: String = todayIsoDate()
    ): Result<StreakOutcome> = runCatching {
        var outcome = StreakOutcome(false, 0L)
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            val logs = decodeActivityLogs(prefs[KEY_ACTIVITY_LOGS_JSON]).toMutableList()
            if (logs.any { it.activityDate == todayIso }) {
                outcome = StreakOutcome(false, current.currentStreak)
                return@edit
            }
            logs.add(
                DailyActivityLog(
                    id = todayIso,
                    userId = OFFLINE_LOCAL_UID,
                    activityDate = todayIso,
                    activityType = activityType,
                    createdAt = Timestamp(Date())
                )
            )
            val yesterday = yesterdayIsoDate(todayIso)
            val newStreak = if (current.lastStreakDate == yesterday) current.currentStreak + 1L else 1L
            val newLongest = maxOf(current.longestStreak, newStreak)
            val updated = current.copy(
                currentStreak = newStreak,
                longestStreak = newLongest,
                lastStreakDate = todayIso,
                xp = current.xp + 15L,
                coins = current.coins + 10L,
                dailyPoints = current.dailyPoints + 15L
            )
            prefs[KEY_ACTIVITY_LOGS_JSON] = encodeActivityLogs(logs)
            prefs[KEY_PROFILE_JSON] = encodeProfile(updated)
            prefs[KEY_PENDING_SYNC] = true
            outcome = StreakOutcome(true, newStreak)
        }
        outcome
    }

    suspend fun saveQuizAttempt(
        subject: String,
        topic: String,
        score: Int,
        totalQuestions: Int,
        incorrectQuestions: List<String>
    ): Result<StreakOutcome> = runCatching {
        val earnedXp = (score * 10 + 10).toLong()
        val earnedCoins = (score * 5 + 5).toLong()
        val now = Timestamp(Date())
        val attempt = QuizAttempt(
            id = UUID.randomUUID().toString(),
            userId = OFFLINE_LOCAL_UID,
            subject = subject.take(40),
            topic = topic.take(80),
            score = score.toLong(),
            totalQuestions = totalQuestions.coerceAtLeast(1).toLong(),
            incorrectQuestions = incorrectQuestions.take(50).map { it.take(300) },
            createdAt = now
        )
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            val attempts = decodeAttempts(prefs[KEY_ATTEMPTS_JSON]).toMutableList()
            attempts.add(0, attempt)
            prefs[KEY_ATTEMPTS_JSON] = encodeAttempts(attempts.take(100))
            prefs[KEY_PROFILE_JSON] = encodeProfile(
                current.copy(
                    xp = current.xp + earnedXp,
                    coins = current.coins + earnedCoins,
                    dailyPoints = current.dailyPoints + earnedXp
                )
            )
            prefs[KEY_PENDING_SYNC] = true
        }
        recordValidLearningActivity("quiz").getOrThrow()
    }

    suspend fun saveFlashcardDeck(
        subject: String,
        deckName: String,
        cardsEncoded: List<String>
    ): Result<String> = runCatching {
        val cleanCards = cardsEncoded.filter { it.isNotBlank() }.take(50)
        require(cleanCards.isNotEmpty()) { "Deck must contain at least one card" }
        val now = Timestamp(Date())
        val deckId = UUID.randomUUID().toString()
        val deck = FlashcardDeck(
            id = deckId,
            userId = OFFLINE_LOCAL_UID,
            subject = subject.take(40).ifBlank { "General" },
            deckName = deckName.take(80).ifBlank { "Study Deck" },
            masteredCards = 0L,
            totalCards = cleanCards.size.toLong(),
            cards = cleanCards,
            lastReviewedAt = now,
            createdAt = now,
            updatedAt = now
        )
        context.offlineBlokysDataStore.edit { prefs ->
            val decks = decodeDecks(prefs[KEY_DECKS_JSON]).toMutableList()
            decks.add(0, deck)
            prefs[KEY_DECKS_JSON] = encodeDecks(decks.take(60))
            prefs[KEY_PENDING_SYNC] = true
        }
        deckId
    }

    suspend fun updateFlashcardMastery(deckId: String, masteredCards: Int): Result<StreakOutcome> = runCatching {
        val now = Timestamp(Date())
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            val decks = decodeDecks(prefs[KEY_DECKS_JSON]).map { deck ->
                if (deck.id == deckId) {
                    val clamped = masteredCards.coerceIn(0, deck.totalCards.toInt().coerceAtLeast(1)).toLong()
                    deck.copy(masteredCards = clamped, lastReviewedAt = now, updatedAt = now)
                } else deck
            }
            prefs[KEY_DECKS_JSON] = encodeDecks(decks)
            prefs[KEY_PROFILE_JSON] = encodeProfile(
                current.copy(
                    xp = current.xp + 10L,
                    coins = current.coins + 5L,
                    dailyPoints = current.dailyPoints + 10L
                )
            )
            prefs[KEY_PENDING_SYNC] = true
        }
        recordValidLearningActivity("flashcard").getOrThrow()
    }

    suspend fun buyOrEquipCosmetic(
        cosmeticId: String,
        priceCoins: Int,
        isClothes: Boolean
    ): Result<Unit> = runCatching {
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            val owned = current.ownedCosmetics.toMutableList()
            var coins = current.coins
            if (cosmeticId !in owned) {
                require(coins >= priceCoins) { "Not enough coins!" }
                coins -= priceCoins.toLong()
                owned.add(cosmeticId)
            }
            val updated = if (isClothes) {
                current.copy(
                    coins = coins,
                    ownedCosmetics = owned.take(50),
                    equippedClothes = cosmeticId
                )
            } else {
                val acc = current.equippedAccessories.toMutableList()
                if (cosmeticId in acc) acc.remove(cosmeticId) else acc.add(cosmeticId)
                current.copy(
                    coins = coins,
                    ownedCosmetics = owned.take(50),
                    equippedAccessories = acc.take(10)
                )
            }
            prefs[KEY_PROFILE_JSON] = encodeProfile(updated)
            prefs[KEY_PENDING_SYNC] = true
        }
    }

    suspend fun claimDailyQuest(
        questId: String,
        rewardCoins: Int,
        rewardXp: Int
    ): Result<StreakOutcome> = runCatching {
        val key = "${todayIsoDate()}:$questId"
        var alreadyClaimedStreak: Long? = null
        context.offlineBlokysDataStore.edit { prefs ->
            val current = decodeProfile(prefs[KEY_PROFILE_JSON]) ?: error("Offline profile missing")
            if (key in current.claimedQuests) {
                alreadyClaimedStreak = current.currentStreak
                return@edit
            }
            val updated = current.copy(
                claimedQuests = (current.claimedQuests + key).takeLast(100),
                coins = current.coins + rewardCoins.toLong(),
                xp = current.xp + rewardXp.toLong(),
                dailyPoints = current.dailyPoints + rewardXp.toLong()
            )
            prefs[KEY_PROFILE_JSON] = encodeProfile(updated)
            prefs[KEY_PENDING_SYNC] = true
        }
        val skip = alreadyClaimedStreak
        if (skip != null) StreakOutcome(false, skip)
        else recordValidLearningActivity("quest").getOrThrow()
    }

    suspend fun getOfflineBundle(): OfflineStudyBundle? {
        val prefs = context.offlineBlokysDataStore.data.first()
        val profile = prefs[KEY_PROFILE_JSON]?.takeIf { it.isNotBlank() }?.let(::decodeProfile) ?: return null
        return OfflineStudyBundle(
            profile = profile,
            attempts = decodeAttempts(prefs[KEY_ATTEMPTS_JSON]),
            decks = decodeDecks(prefs[KEY_DECKS_JSON]),
            activityLogs = decodeActivityLogs(prefs[KEY_ACTIVITY_LOGS_JSON])
        )
    }

    suspend fun clearOfflineDataAfterSync() {
        context.offlineBlokysDataStore.edit { prefs ->
            prefs[KEY_OFFLINE_SESSION_ACTIVE] = false
            prefs[KEY_PENDING_SYNC] = false
            prefs.remove(KEY_PROFILE_JSON)
            prefs.remove(KEY_ATTEMPTS_JSON)
            prefs.remove(KEY_DECKS_JSON)
            prefs.remove(KEY_ACTIVITY_LOGS_JSON)
        }
    }

    private fun encodeProfile(p: UserProfile): String = JSONObject().apply {
        put("username", p.username)
        put("email", p.email)
        put("educationLevel", p.educationLevel)
        put("grade", p.grade)
        put("curriculum", p.curriculum ?: "")
        put("preferredSubjects", JSONArray(p.preferredSubjects))
        put("preferredLanguage", p.preferredLanguage)
        put("companionName", p.companionName)
        put("xp", p.xp)
        put("coins", p.coins)
        put("dailyPoints", p.dailyPoints)
        put("currentStreak", p.currentStreak)
        put("longestStreak", p.longestStreak)
        put("lastStreakDate", p.lastStreakDate ?: "")
        put("equippedClothes", p.equippedClothes ?: "")
        put("equippedAccessories", JSONArray(p.equippedAccessories))
        put("ownedCosmetics", JSONArray(p.ownedCosmetics))
        put("activeUsageSeconds", p.activeUsageSeconds)
        put("restUntilEpochMs", p.restUntilEpochMs)
        put("guardianPinHash", p.guardianPinHash ?: "")
        put("claimedQuests", JSONArray(p.claimedQuests))
    }.toString()

    private fun decodeProfile(raw: String?): UserProfile? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            UserProfile(
                id = OFFLINE_LOCAL_UID,
                userId = OFFLINE_LOCAL_UID,
                username = o.optString("username"),
                email = o.optString("email"),
                educationLevel = o.optString("educationLevel", EducationLevel.SD.code),
                grade = o.optString("grade", "Grade 1"),
                curriculum = o.optString("curriculum").takeIf { it.isNotBlank() },
                preferredSubjects = o.optJSONArray("preferredSubjects").toStringList(),
                preferredLanguage = o.optString("preferredLanguage", "English"),
                companionName = o.optString("companionName", "Acil"),
                xp = o.optLong("xp", 0L),
                coins = o.optLong("coins", 0L),
                dailyPoints = o.optLong("dailyPoints", 0L),
                currentStreak = o.optLong("currentStreak", 0L),
                longestStreak = o.optLong("longestStreak", 0L),
                lastStreakDate = o.optString("lastStreakDate").takeIf { it.isNotBlank() },
                equippedClothes = o.optString("equippedClothes").takeIf { it.isNotBlank() },
                equippedAccessories = o.optJSONArray("equippedAccessories").toStringList(),
                ownedCosmetics = o.optJSONArray("ownedCosmetics").toStringList(),
                activeUsageSeconds = o.optLong("activeUsageSeconds", 0L),
                restUntilEpochMs = o.optLong("restUntilEpochMs", 0L),
                guardianPinHash = o.optString("guardianPinHash").takeIf { it.isNotBlank() },
                claimedQuests = o.optJSONArray("claimedQuests").toStringList()
            )
        }.getOrNull()
    }

    private fun encodeAttempts(list: List<QuizAttempt>): String {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("subject", a.subject)
                put("topic", a.topic)
                put("score", a.score)
                put("totalQuestions", a.totalQuestions)
                put("incorrectQuestions", JSONArray(a.incorrectQuestions))
                put("createdAtMs", (a.createdAt?.toDate()?.time ?: System.currentTimeMillis()))
            })
        }
        return arr.toString()
    }

    private fun decodeAttempts(raw: String?): List<QuizAttempt> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                val ts = Timestamp(Date(o.optLong("createdAtMs", System.currentTimeMillis())))
                QuizAttempt(
                    id = o.optString("id"),
                    userId = OFFLINE_LOCAL_UID,
                    subject = o.optString("subject"),
                    topic = o.optString("topic"),
                    score = o.optLong("score", 0L),
                    totalQuestions = o.optLong("totalQuestions", 1L),
                    incorrectQuestions = o.optJSONArray("incorrectQuestions").toStringList(),
                    createdAt = ts
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeDecks(list: List<FlashcardDeck>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("subject", d.subject)
                put("deckName", d.deckName)
                put("masteredCards", d.masteredCards)
                put("totalCards", d.totalCards)
                put("cards", JSONArray(d.cards))
                put("updatedAtMs", (d.updatedAt?.toDate()?.time ?: System.currentTimeMillis()))
            })
        }
        return arr.toString()
    }

    private fun decodeDecks(raw: String?): List<FlashcardDeck> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                val ts = Timestamp(Date(o.optLong("updatedAtMs", System.currentTimeMillis())))
                FlashcardDeck(
                    id = o.optString("id"),
                    userId = OFFLINE_LOCAL_UID,
                    subject = o.optString("subject"),
                    deckName = o.optString("deckName"),
                    masteredCards = o.optLong("masteredCards", 0L),
                    totalCards = o.optLong("totalCards", 1L),
                    cards = o.optJSONArray("cards").toStringList(),
                    lastReviewedAt = ts,
                    createdAt = ts,
                    updatedAt = ts
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeActivityLogs(list: List<DailyActivityLog>): String {
        val arr = JSONArray()
        list.forEach { log ->
            arr.put(JSONObject().apply {
                put("activityDate", log.activityDate)
                put("activityType", log.activityType)
            })
        }
        return arr.toString()
    }

    private fun decodeActivityLogs(raw: String?): List<DailyActivityLog> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                val date = o.optString("activityDate")
                DailyActivityLog(
                    id = date,
                    userId = OFFLINE_LOCAL_UID,
                    activityDate = date,
                    activityType = o.optString("activityType", "quiz")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { i -> optString(i).takeIf { it.isNotBlank() } }
    }
}
