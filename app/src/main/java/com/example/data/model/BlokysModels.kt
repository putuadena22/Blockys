package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EducationLevel(val code: String, val label: String, val labelId: String, val grades: List<String>) {
    TK("TK", "TK (Kindergarten)", "TK (Taman Kanak-kanak)", listOf("TK A", "TK B")),
    SD("SD", "SD (Elementary)", "SD (Sekolah Dasar)", listOf("Grade 1", "Grade 2", "Grade 3", "Grade 4", "Grade 5", "Grade 6")),
    SMP("SMP", "SMP (Middle School)", "SMP (Sekolah Menengah Pertama)", listOf("Grade 7", "Grade 8", "Grade 9")),
    SMA("SMA", "SMA (High School)", "SMA (Sekolah Menengah Atas)", listOf("Grade 10", "Grade 11", "Grade 12"));

    fun localizedLabel(isIndonesian: Boolean): String = if (isIndonesian) labelId else label

    companion object {
        fun fromCode(raw: String?): EducationLevel =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SD
    }
}

val SUBJECT_OPTIONS: List<String> = listOf(
    "Math",
    "English",
    "Science",
    "Biology",
    "Physics",
    "Computing",
    "Bahasa Indonesia",
    "IPS",
    "Pancasila",
    "Geography",
    "History",
    "Coding"
)

val LANGUAGE_PRESETS: List<String> = listOf(
    "English",
    "Bahasa Indonesia"
)

fun normalizeSupportedLanguage(raw: String?): String {
    val clean = raw?.trim()?.lowercase().orEmpty()
    return if ("indonesia" in clean || clean == "id" || clean == "bahasa") {
        "Bahasa Indonesia"
    } else {
        "English"
    }
}

val CURRICULUM_PRESETS: List<String> = listOf(
    "Kurikulum Merdeka",
    "Cambridge",
    "Pearson Edexcel",
    "Kurikulum 2013 (K-13)",
    "IB (PYP / MYP / DP)",
    "General / Standard"
)

enum class CurriculumTrack(val displayName: String, val shortTag: String) {
    KURIKULUM_MERDEKA("Kurikulum Merdeka", "Merdeka"),
    CAMBRIDGE("Cambridge International", "Cambridge"),
    PEARSON_EDEXCEL("Pearson Edexcel", "Edexcel"),
    K13("Kurikulum 2013 (K-13)", "K-13"),
    IB("IB (PYP / MYP / DP)", "IB"),
    GENERAL("General / Standard", "General");

    companion object {
        fun fromRaw(raw: String?): CurriculumTrack {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return when {
                clean.isBlank() -> GENERAL
                "merdeka" in clean || "kurmer" in clean || "km" == clean -> KURIKULUM_MERDEKA
                "pearson" in clean || "edexcel" in clean || "iprimary" in clean || "ilowersecondary" in clean -> PEARSON_EDEXCEL
                "cambridge" in clean || "cie" in clean -> CAMBRIDGE
                "2013" in clean || "k13" in clean || "k-13" in clean || "ktsp" in clean -> K13
                clean == "ib" || "baccalaureate" in clean || "pyp" in clean || "myp" in clean -> IB
                else -> GENERAL
            }
        }

        fun faseLabel(level: EducationLevel, grade: String?): String = when (level) {
            EducationLevel.TK -> "Fase Fondasi"
            EducationLevel.SD -> when {
                grade?.contains("1") == true || grade?.contains("2") == true -> "Fase A"
                grade?.contains("3") == true || grade?.contains("4") == true -> "Fase B"
                else -> "Fase C"
            }
            EducationLevel.SMP -> "Fase D"
            EducationLevel.SMA -> if (grade?.contains("10") == true) "Fase E" else "Fase F"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val educationLevel: String = EducationLevel.SD.code,
    val grade: String = "Grade 1",
    val curriculum: String? = null,
    val preferredSubjects: List<String> = emptyList(),
    val preferredLanguage: String = "English",
    val companionName: String = "Acil",
    val xp: Long = 0L,
    val coins: Long = 0L,
    val dailyPoints: Long = 0L,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val lastStreakDate: String? = null,
    val equippedClothes: String? = null,
    val equippedAccessories: List<String> = emptyList(),
    val ownedCosmetics: List<String> = emptyList(),
    val activeUsageSeconds: Long = 0L,
    val restUntilEpochMs: Long = 0L,
    val guardianPinHash: String? = null,
    val claimedQuests: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun levelEnum(): EducationLevel = EducationLevel.fromCode(educationLevel)

    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "username" to username,
            "email" to email,
            "educationLevel" to educationLevel,
            "grade" to grade,
            "curriculum" to curriculum?.takeIf { it.isNotBlank() },
            "preferredSubjects" to preferredSubjects.take(15),
            "preferredLanguage" to preferredLanguage.trim().ifBlank { "English" }.take(40),
            "companionName" to companionName,
            "xp" to xp,
            "coins" to coins,
            "dailyPoints" to dailyPoints,
            "currentStreak" to currentStreak,
            "longestStreak" to longestStreak,
            "lastStreakDate" to lastStreakDate?.takeIf { it.isNotBlank() },
            "equippedClothes" to equippedClothes?.takeIf { it.isNotBlank() },
            "equippedAccessories" to equippedAccessories.take(10),
            "ownedCosmetics" to ownedCosmetics.take(50),
            "activeUsageSeconds" to activeUsageSeconds,
            "restUntilEpochMs" to restUntilEpochMs,
            "guardianPinHash" to guardianPinHash?.takeIf { it.isNotBlank() },
            "claimedQuests" to claimedQuests.take(100),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val topic: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val incorrectQuestions: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class FlashcardItem(
    val front: String,
    val back: String
)

@Keep
@IgnoreExtraProperties
data class FlashcardDeck(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val deckName: String = "",
    val masteredCards: Long = 0L,
    val totalCards: Long = 1L,
    val cards: List<String> = emptyList(),
    @ServerTimestamp val lastReviewedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCards(): List<FlashcardItem> = cards.mapNotNull { encoded ->
        val parts = encoded.split("||", limit = 2)
        if (parts.size == 2) FlashcardItem(parts[0].trim(), parts[1].trim())
        else if (encoded.isNotBlank()) FlashcardItem(encoded, "Tap to review")
        else null
    }
}

@Keep
@IgnoreExtraProperties
data class DailyActivityLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activityDate: String = "",
    val activityType: String = "quiz",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiConversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "General",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val conversationId: String = "",
    val role: String = "user",
    val content: String = "",
    val suggestedActions: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val educationLevel: String = "SD",
    val content: String = "",
    val removed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserBlock(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blockedUserId: String = "",
    val blockedName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MessageReport(
    @DocumentId val id: String = "",
    val messageId: String = "",
    val reporterId: String = "",
    val reason: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class CosmeticSlot { CLOTHES, ACCESSORY }

data class CosmeticItem(
    val id: String,
    val name: String,
    val description: String,
    val slot: CosmeticSlot,
    val priceCoins: Int,
    val badgeEmoji: String,
    val nameId: String = name,
    val descriptionId: String = description
) {
    fun localizedName(isIndonesian: Boolean): String = if (isIndonesian) nameId else name
    fun localizedDescription(isIndonesian: Boolean): String = if (isIndonesian) descriptionId else description
}

object ShopCatalog {
    val items: List<CosmeticItem> = listOf(
        CosmeticItem("shirt_lightbulb", "Lightbulb Tee", "Acil's classic bright idea shirt", CosmeticSlot.CLOTHES, 0, "💡", "Kaos Bohlam", "Kaos ide cemerlang klasik milik Acil"),
        CosmeticItem("shirt_space", "Astro Suit", "Pixel space explorer jacket", CosmeticSlot.CLOTHES, 60, "🚀", "Baju Astronot", "Jaket penjelajah luar angkasa piksel"),
        CosmeticItem("shirt_wizard", "Star Cloak", "Shimmering math-wizard robe", CosmeticSlot.CLOTHES, 90, "✨", "Jubah Bintang", "Jubah penyihir matematika berkilau"),
        CosmeticItem("shirt_scientist", "Lab Coat", "Crisp white science lab coat", CosmeticSlot.CLOTHES, 80, "🧪", "Jas Lab Sains", "Jas laboratorium putih bersih"),
        CosmeticItem("acc_pixel_glasses", "Pixel Shades", "Cool 8-bit study sunglasses", CosmeticSlot.ACCESSORY, 45, "🕶️", "Kacamata Piksel", "Kacamata belajar 8-bit yang keren"),
        CosmeticItem("acc_grad_cap", "Scholar Cap", "Academic achievement mortarboard", CosmeticSlot.ACCESSORY, 75, "🎓", "Topi Wisuda", "Topi prestasi akademik pintar"),
        CosmeticItem("acc_gold_crown", "Streak Crown", "Golden crown for study champs", CosmeticSlot.ACCESSORY, 120, "👑", "Mahkota Streak", "Mahkota emas untuk juara belajar"),
        CosmeticItem("acc_cloud_wings", "Cloud Wings", "Fluffy sky-blue pixel wings", CosmeticSlot.ACCESSORY, 100, "☁️", "Sayap Awan", "Sayap piksel biru langit yang lembut")
    )

    fun findById(id: String?): CosmeticItem? = items.firstOrNull { it.id == id }
}

data class DailyQuest(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val iconEmoji: String,
    val titleId: String = title,
    val descriptionId: String = description
) {
    fun localizedTitle(isIndonesian: Boolean): String = if (isIndonesian) titleId else title
    fun localizedDescription(isIndonesian: Boolean): String = if (isIndonesian) descriptionId else description
}

object QuestCatalog {
    val dailyQuests: List<DailyQuest> = listOf(
        DailyQuest("daily_quiz", "Quiz Explorer", "Finish at least 1 quiz today", 1, 30, 50, "📝", "Penjelajah Kuis", "Selesaikan minimal 1 kuis hari ini"),
        DailyQuest("daily_flashcard", "Memory Booster", "Review a flashcard deck today", 1, 25, 40, "🃏", "Penguat Ingatan", "Ulas 1 dek flashcard hari ini"),
        DailyQuest("daily_acil", "Ask Acil", "Chat with your AI tutor Acil", 1, 20, 35, "🐘", "Tanya Acil", "Ngobrol dengan tutor AI Acil"),
        DailyQuest("daily_walkthrough", "Step-by-Step Scholar", "Complete a guided walkthrough", 1, 30, 50, "🧭", "Pelajar Langkah Demi Langkah", "Selesaikan 1 pelajaran terpandu")
    )
}

data class StreakOutcome(
    val streakIncremented: Boolean,
    val newStreak: Long
)
