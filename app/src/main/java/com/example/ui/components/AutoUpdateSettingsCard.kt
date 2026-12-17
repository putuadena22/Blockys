package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.AppUpdateStatus
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings

@Composable
fun AutoUpdateSettingsCard(
    updateStatus: AppUpdateStatus,
    onCheckForUpdateNow: () -> Unit,
    onInstallReadyUpdate: () -> Unit
) {
    val s = rememberBlokysStrings()
    PixelCard(containerColor = CloudWhite, borderColor = BlokysBlue) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = BlokysDeepBlue)
            Spacer(Modifier.width(8.dp))
            Text(
                text = s.appUpdatesTitle,
                style = MaterialTheme.typography.titleLarge,
                color = BlokysDeepBlue
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = s.appUpdatesDescription(BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))
        val statusText = when (updateStatus) {
            AppUpdateStatus.Idle -> s.updateIdle
            AppUpdateStatus.Checking -> s.updateChecking
            AppUpdateStatus.UpToDate -> s.updateUpToDate
            is AppUpdateStatus.Downloading -> s.updateDownloading(updateStatus.progressPercent)
            AppUpdateStatus.ReadyToRestart -> s.updateReady
            is AppUpdateStatus.InfoNote -> updateStatus.message
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = if (updateStatus is AppUpdateStatus.UpToDate || updateStatus is AppUpdateStatus.ReadyToRestart) {
                QuestGreen
            } else {
                BlokysDeepBlue
            }
        )
        Spacer(Modifier.height(10.dp))
        if (updateStatus is AppUpdateStatus.ReadyToRestart) {
            ChunkyPixelButton(
                text = s.restartFinishUpdate,
                onClick = onInstallReadyUpdate,
                containerColor = QuestGreen,
                modifier = Modifier.fillMaxWidth(),
                testTag = "install_ready_update_button"
            )
        } else {
            ChunkyPixelButton(
                text = if (updateStatus is AppUpdateStatus.Checking) s.checkingLabel else s.checkForUpdateNow,
                onClick = onCheckForUpdateNow,
                enabled = updateStatus !is AppUpdateStatus.Checking && updateStatus !is AppUpdateStatus.Downloading,
                containerColor = AcilYellow,
                contentColor = BlokysNavyOutline,
                modifier = Modifier.fillMaxWidth(),
                testTag = "check_app_update_button"
            )
        }
    }
}
