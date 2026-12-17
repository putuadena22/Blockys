package com.example.core

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.BuildConfig
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data object UpToDate : AppUpdateStatus
    data class Downloading(val progressPercent: Int) : AppUpdateStatus
    data object ReadyToRestart : AppUpdateStatus
    data class InfoNote(val message: String) : AppUpdateStatus
}

/**
 * Play-policy-compliant automatic in-app updater powered by Google Play Core AppUpdateManager.
 * Automatically checks on startup/resume, initiates downloads when Play reports an update,
 * and invokes completeUpdate() as soon as a flexible download finishes.
 */
class BlokysAutoUpdateManager(
    activity: ComponentActivity
) {
    private companion object {
        const val TAG = "BlokysAutoUpdate"
    }

    private val appUpdateManager: AppUpdateManager =
        AppUpdateManagerFactory.create(activity.applicationContext)

    private val _status = MutableStateFlow<AppUpdateStatus>(AppUpdateStatus.Idle)
    val status: StateFlow<AppUpdateStatus> = _status.asStateFlow()

    private var hasPromptedThisSession = false
    private var listenerRegistered = false

    private val updateResultLauncher: ActivityResultLauncher<IntentSenderRequest> =
        activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) {
                Log.d(TAG, "In-app update flow ended with resultCode=${result.resultCode}")
                if (_status.value is AppUpdateStatus.Checking) {
                    _status.value = AppUpdateStatus.Idle
                }
            }
        }

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val total = state.totalBytesToDownload()
                val pct = if (total > 0L) {
                    ((state.bytesDownloaded() * 100L) / total).toInt().coerceIn(0, 100)
                } else {
                    0
                }
                _status.value = AppUpdateStatus.Downloading(pct)
            }
            InstallStatus.DOWNLOADED -> {
                _status.value = AppUpdateStatus.ReadyToRestart
                completeAndInstallUpdate()
            }
            InstallStatus.INSTALLED,
            InstallStatus.CANCELED,
            InstallStatus.FAILED -> {
                unregisterListener()
                _status.value = AppUpdateStatus.Idle
            }
            else -> Unit
        }
    }

    fun checkAndApplyAutoUpdates(userInitiated: Boolean = false) {
        if (userInitiated) {
            _status.value = AppUpdateStatus.Checking
        }

        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                handleUpdateInfo(info, userInitiated)
            }
            .addOnFailureListener { err ->
                Log.d(TAG, "Auto-update check unavailable: ${err.message}")
                _status.value = if (userInitiated) {
                    AppUpdateStatus.InfoNote(
                        "Running v${BuildConfig.VERSION_NAME}. Auto-updates check Google Play automatically when connected and installed via Play Store."
                    )
                } else {
                    AppUpdateStatus.Idle
                }
            }
    }

    fun onHostResume() {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _status.value = AppUpdateStatus.ReadyToRestart
                        completeAndInstallUpdate()
                    }
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        startUpdateFlow(info, AppUpdateType.IMMEDIATE)
                    }
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && !hasPromptedThisSession -> {
                        handleUpdateInfo(info, userInitiated = false)
                    }
                }
            }
            .addOnFailureListener { err ->
                Log.d(TAG, "Resume update check skipped: ${err.message}")
            }
    }

    fun completeAndInstallUpdate() {
        appUpdateManager.completeUpdate()
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to complete update installation: ${err.message}")
            }
    }

    fun release() {
        unregisterListener()
    }

    private fun handleUpdateInfo(info: AppUpdateInfo, userInitiated: Boolean) {
        if (info.installStatus() == InstallStatus.DOWNLOADED) {
            _status.value = AppUpdateStatus.ReadyToRestart
            completeAndInstallUpdate()
            return
        }

        if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
            startUpdateFlow(info, AppUpdateType.IMMEDIATE)
            return
        }

        if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
            if (!hasPromptedThisSession || userInitiated) {
                hasPromptedThisSession = true
                when {
                    info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> {
                        startUpdateFlow(info, AppUpdateType.IMMEDIATE)
                    }
                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                        registerListener()
                        startUpdateFlow(info, AppUpdateType.FLEXIBLE)
                    }
                    userInitiated -> {
                        _status.value = AppUpdateStatus.InfoNote("An update is listed on Google Play and will install automatically soon.")
                    }
                }
            }
        } else {
            _status.value = if (userInitiated) AppUpdateStatus.UpToDate else AppUpdateStatus.Idle
        }
    }

    private fun startUpdateFlow(info: AppUpdateInfo, updateType: Int) {
        runCatching {
            appUpdateManager.startUpdateFlowForResult(
                info,
                updateResultLauncher,
                AppUpdateOptions.newBuilder(updateType).build()
            )
        }.onFailure { err ->
            Log.w(TAG, "Could not launch Google Play update flow: ${err.message}")
            _status.value = AppUpdateStatus.Idle
        }
    }

    private fun registerListener() {
        if (!listenerRegistered) {
            appUpdateManager.registerListener(installListener)
            listenerRegistered = true
        }
    }

    private fun unregisterListener() {
        if (listenerRegistered) {
            runCatching { appUpdateManager.unregisterListener(installListener) }
            listenerRegistered = false
        }
    }
}
