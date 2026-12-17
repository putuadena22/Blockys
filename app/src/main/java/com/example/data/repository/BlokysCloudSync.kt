package com.example.data.repository

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.local.OfflineStudyBundle
import com.example.data.model.EducationLevel
import com.example.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

fun configureBlokysFirestore(db: FirebaseFirestore) {
    try {
        db.firestoreSettings = firestoreSettings {
            setLocalCacheSettings(persistentCacheSettings { })
        }
    } catch (_: IllegalStateException) {
        // Firestore settings already applied on this instance.
    }
}

/**
 * Merges and uploads local offline study progress ([OfflineStudyBundle]) into the user's
 * signed-in Firestore collections without overwriting existing cloud progress.
 */
suspend fun syncOfflineBundleToFirestore(
    db: FirebaseFirestore,
    auth: FirebaseAuth,
    bundle: OfflineStudyBundle,
    isOnline: Boolean
): Result<Unit> {
    if (!isOnline) {
        return Result.failure(IllegalStateException("Connect to the internet to sync offline progress."))
    }
    val user = auth.currentUser
        ?: return Result.failure(IllegalStateException("Sign in with Google first to sync progress."))
    val uid = user.uid
    var currentPath = "users/$uid"

    return try {
        val userRef = db.collection("users").document(uid)
        val existingSnap = withTimeoutOrNull(5_000L) { userRef.get(Source.DEFAULT).await() }
            ?: userRef.get().await()

        val offlineProfile = bundle.profile
        if (!existingSnap.exists()) {
            val newProfile = offlineProfile.copy(
                id = uid,
                userId = uid,
                email = user.email?.takeIf { it.isNotBlank() } ?: offlineProfile.email
            )
            userRef.set(newProfile.toCreateMap()).await()
        } else {
            val cloud = existingSnap.toObject(UserProfile::class.java)
            if (cloud != null) {
                val mergedOwned = (cloud.ownedCosmetics + offlineProfile.ownedCosmetics).distinct().take(50)
                val mergedClaims = (cloud.claimedQuests + offlineProfile.claimedQuests).distinct().takeLast(100)
                val mergedStreak = maxOf(cloud.currentStreak, offlineProfile.currentStreak)
                val mergedLongest = maxOf(cloud.longestStreak, offlineProfile.longestStreak, mergedStreak)
                val latestDate = listOfNotNull(cloud.lastStreakDate, offlineProfile.lastStreakDate).maxOrNull()

                val updates = mutableMapOf<String, Any>(
                    "xp" to (cloud.xp + offlineProfile.xp),
                    "coins" to (cloud.coins + offlineProfile.coins),
                    "dailyPoints" to (cloud.dailyPoints + offlineProfile.dailyPoints),
                    "currentStreak" to mergedStreak,
                    "longestStreak" to mergedLongest,
                    "ownedCosmetics" to mergedOwned,
                    "claimedQuests" to mergedClaims,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (latestDate != null) {
                    updates["lastStreakDate"] = latestDate
                }
                if (cloud.guardianPinHash.isNullOrBlank() && !offlineProfile.guardianPinHash.isNullOrBlank()) {
                    updates["guardianPinHash"] = offlineProfile.guardianPinHash
                }
                userRef.update(updates).await()
            }
        }

        // Upload offline quiz attempts
        currentPath = "users/$uid/quiz_attempts"
        bundle.attempts.forEach { attempt ->
            userRef.collection("quiz_attempts").document().set(
                mapOf(
                    "userId" to uid,
                    "subject" to attempt.subject.take(40).ifBlank { "General" },
                    "topic" to attempt.topic.take(80).ifBlank { "Quiz" },
                    "score" to attempt.score,
                    "totalQuestions" to attempt.totalQuestions.coerceAtLeast(1L),
                    "incorrectQuestions" to attempt.incorrectQuestions.take(50).map { it.take(300) },
                    "createdAt" to (attempt.createdAt ?: FieldValue.serverTimestamp())
                )
            ).await()
        }

        // Upload offline flashcard decks (avoid duplicates by deckName)
        currentPath = "users/$uid/flashcard_decks"
        val existingDecksSnap = userRef.collection("flashcard_decks").get().await()
        val existingNames = existingDecksSnap.documents
            .mapNotNull { it.getString("deckName")?.lowercase() }
            .toMutableSet()

        bundle.decks.forEach { deck ->
            if (deck.deckName.lowercase() !in existingNames && deck.cards.isNotEmpty()) {
                existingNames.add(deck.deckName.lowercase())
                userRef.collection("flashcard_decks").document().set(
                    mapOf(
                        "userId" to uid,
                        "subject" to deck.subject.take(40).ifBlank { "General" },
                        "deckName" to deck.deckName.take(80),
                        "masteredCards" to deck.masteredCards,
                        "totalCards" to deck.totalCards.coerceAtLeast(1L),
                        "cards" to deck.cards.take(50),
                        "lastReviewedAt" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

        // Upload daily activity logs
        bundle.activityLogs.forEach { log ->
            if (log.activityDate.isNotBlank()) {
                currentPath = "users/$uid/daily_activity_logs/${log.activityDate}"
                val logRef = userRef.collection("daily_activity_logs").document(log.activityDate)
                val logSnap = logRef.get().await()
                if (!logSnap.exists()) {
                    logRef.set(
                        mapOf(
                            "userId" to uid,
                            "activityDate" to log.activityDate,
                            "activityType" to log.activityType.ifBlank { "quiz" },
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }

        // Ensure level fallback is valid
        EducationLevel.fromCode(offlineProfile.educationLevel)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, currentPath)
        Result.failure(e)
    }
}
