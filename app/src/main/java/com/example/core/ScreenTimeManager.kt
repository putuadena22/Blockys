package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

const val ACTIVE_LIMIT_SECONDS = 3600 // 1 hour active usage limit
const val REST_DURATION_MS = 2L * 60L * 60L * 1000L // 2 hours lockout

data class ScreenTimeState(
    val activeUsageSeconds: Int = 0,
    val restUntilEpochMs: Long = 0L
)

fun isRestActive(restUntilEpochMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
    return restUntilEpochMs > 0L && nowMs < restUntilEpochMs
}

fun getRemainingRestFormatted(restUntilEpochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val diff = (restUntilEpochMs - nowMs).coerceAtLeast(0L)
    val hours = diff / 3_600_000L
    val minutes = (diff % 3_600_000L) / 60_000L
    val seconds = (diff % 60_000L) / 1000L
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

fun hashGuardianPin(pin: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(pin.trim().toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

private val Context.screenTimeDataStore by preferencesDataStore(name = "blokys_screen_time")

class LocalScreenTimeStore(private val context: Context) {
    private fun activeKey(uid: String) = intPreferencesKey("active_seconds_$uid")
    private fun restKey(uid: String) = longPreferencesKey("rest_until_$uid")

    fun observeState(uid: String): Flow<ScreenTimeState> =
        context.screenTimeDataStore.data.map { prefs ->
            ScreenTimeState(
                activeUsageSeconds = prefs[activeKey(uid)] ?: 0,
                restUntilEpochMs = prefs[restKey(uid)] ?: 0L
            )
        }

    suspend fun saveState(uid: String, activeUsageSeconds: Int, restUntilEpochMs: Long) {
        context.screenTimeDataStore.edit { prefs ->
            prefs[activeKey(uid)] = activeUsageSeconds.coerceAtLeast(0)
            prefs[restKey(uid)] = restUntilEpochMs.coerceAtLeast(0L)
        }
    }

    suspend fun clearState(uid: String) {
        context.screenTimeDataStore.edit { prefs ->
            prefs.remove(activeKey(uid))
            prefs.remove(restKey(uid))
        }
    }
}
