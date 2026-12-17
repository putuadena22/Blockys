package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.AppUpdateStatus
import com.example.data.model.CURRICULUM_PRESETS
import com.example.data.model.EducationLevel
import com.example.data.model.LANGUAGE_PRESETS
import com.example.data.model.SUBJECT_OPTIONS
import com.example.data.model.UserProfile
import com.example.data.model.normalizeSupportedLanguage
import com.example.ui.components.AcilMascotAvatar
import com.example.ui.components.AutoUpdateSettingsCard
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.OnlineOfflineStatusBar
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelGearButton
import com.example.ui.components.PuffyCloudHeader
import com.example.ui.components.ShareAppQrDialog
import com.example.ui.components.SkyGradientBackground
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakFlameBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings

@Composable
fun ProfileScreen(
    profile: UserProfile,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    onConnectGoogleAccount: (() -> Unit)? = null,
    onLanguageChanged: (String) -> Unit = {},
    onBack: () -> Unit,
    onOpenAccountSettings: () -> Unit,
    onUpdateNickname: (String) -> Unit
) {
    val s = rememberBlokysStrings()
    var showNicknameDialog by remember { mutableStateOf(false) }
    var showShareQrDialog by remember { mutableStateOf(false) }
    val activeLang = normalizeSupportedLanguage(profile.preferredLanguage)

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = s.profileHeader,
                    onBackClick = onBack,
                    trailingContent = {
                        PixelGearButton(
                            onClick = onOpenAccountSettings,
                            size = 44.dp,
                            testTag = "profile_gear_settings_button"
                        )
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AcilMascotAvatar(
                                equippedClothesId = profile.equippedClothes,
                                equippedAccessoryIds = profile.equippedAccessories,
                                size = 104.dp
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.username,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BlokysDeepBlue
                                )
                                IconButton(
                                    onClick = { showNicknameDialog = true },
                                    modifier = Modifier.testTag("edit_nickname_button")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = s.editNicknameDesc, tint = BlokysBlue)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StreakFlameBg,
                                border = BorderStroke(2.dp, StreakFlame)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = StreakFlame)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = s.dayStreakBadge(profile.currentStreak),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StreakFlame
                                    )
                                }
                            }
                        }
                    }

                    PixelCard(containerColor = CloudWhite, borderColor = BlokysBlue) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = BlokysDeepBlue)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(s.levelOfSchoolLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Text(
                                    text = "${profile.educationLevel} • ${profile.grade}" +
                                        (profile.curriculum?.let { " ($it)" } ?: ""),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BlokysNavyOutline
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = BlokysDeepBlue)
                            Spacer(Modifier.width(10.dp))
                            Text(s.languageLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LANGUAGE_PRESETS.forEach { lang ->
                                FilterChip(
                                    selected = activeLang == lang,
                                    onClick = { onLanguageChanged(lang) },
                                    label = { Text(lang, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcilYellow,
                                        selectedLabelColor = BlokysNavyOutline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_lang_chip_$lang")
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = BlokysDeepBlue)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(s.emailLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Text(profile.email, style = MaterialTheme.typography.titleMedium, color = BlokysNavyOutline)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        OnlineOfflineStatusBar(
                            isOnline = isOnline,
                            isGuestOfflineMode = isGuestOfflineMode,
                            onConnectGoogle = onConnectGoogleAccount
                        )
                        if (isGuestOfflineMode && onConnectGoogleAccount != null) {
                            Spacer(Modifier.height(10.dp))
                            ChunkyPixelButton(
                                text = if (isOnline) s.signInSyncProgress else s.connectGoogleNeedsInternet,
                                onClick = onConnectGoogleAccount,
                                enabled = isOnline,
                                containerColor = AcilYellow,
                                contentColor = BlokysNavyOutline,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "connect_google_sync_button"
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ChunkyPixelButton(
                                text = s.editProfileSettingsBtn,
                                onClick = onOpenAccountSettings,
                                containerColor = BlokysBlue,
                                modifier = Modifier.weight(1f),
                                testTag = "edit_profile_button"
                            )
                            Spacer(Modifier.width(10.dp))
                            PixelGearButton(
                                onClick = onOpenAccountSettings,
                                size = 50.dp,
                                testTag = "profile_bottom_gear_button"
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        ChunkyPixelButton(
                            text = s.appLinkQrBtn,
                            onClick = { showShareQrDialog = true },
                            containerColor = AcilYellow,
                            contentColor = BlokysNavyOutline,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "profile_share_qr_button"
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }

    if (showShareQrDialog) {
        ShareAppQrDialog(onDismiss = { showShareQrDialog = false })
    }

    if (showNicknameDialog) {
        var nick by remember { mutableStateOf(profile.username) }
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            title = { Text(s.editNicknameTitle) },
            text = {
                OutlinedTextField(
                    value = nick,
                    onValueChange = { if (it.length <= 30) nick = it },
                    label = { Text(s.nicknameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                ChunkyPixelButton(
                    text = s.save,
                    onClick = {
                        if (nick.trim().length >= 2) {
                            onUpdateNickname(nick.trim())
                            showNicknameDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showNicknameDialog = false }) { Text(s.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSettingsScreen(
    profile: UserProfile,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    autoUpdateStatus: AppUpdateStatus = AppUpdateStatus.Idle,
    onCheckForUpdateNow: () -> Unit = {},
    onInstallReadyUpdate: () -> Unit = {},
    onConnectGoogleAccount: (() -> Unit)? = null,
    onLanguageChanged: (String) -> Unit = {},
    onBack: () -> Unit,
    onSaveLearningProfile: (
        username: String,
        level: EducationLevel,
        grade: String,
        curriculum: String?,
        subjects: List<String>,
        preferredLanguage: String,
        companionName: String,
        onDone: (Boolean, String?) -> Unit
    ) -> Unit,
    onUpdateGuardianPin: (String) -> Unit,
    onLogOut: () -> Unit,
    onDeleteAccount: (onError: (String) -> Unit) -> Unit
) {
    val s = rememberBlokysStrings()
    var username by remember(profile.username) { mutableStateOf(profile.username) }
    var companionName by remember(profile.companionName) { mutableStateOf(profile.companionName) }
    var selectedLevel by remember(profile.educationLevel) { mutableStateOf(profile.levelEnum()) }
    var selectedGrade by remember(profile.grade) { mutableStateOf(profile.grade) }
    var curriculum by remember(profile.curriculum) { mutableStateOf(profile.curriculum.orEmpty()) }
    var selectedLanguage by remember(profile.preferredLanguage) {
        mutableStateOf(normalizeSupportedLanguage(profile.preferredLanguage))
    }
    val subjects = remember(profile.preferredSubjects) {
        mutableStateListOf<String>().apply {
            addAll(profile.preferredSubjects.ifEmpty { listOf("Math") })
        }
    }
    var newPin by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteConfirmText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(title = s.settingsHeader, onBackClick = onBack)
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                        Text(s.editLearningProfileTitle, style = MaterialTheme.typography.titleLarge, color = BlokysDeepBlue)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = username,
                            onValueChange = { if (it.length <= 30) username = it },
                            label = { Text(s.nicknameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = companionName,
                            onValueChange = { if (it.length <= 24) companionName = it },
                            label = { Text(s.companionNameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(s.educationLevelLabel, style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EducationLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = selectedLevel == lvl,
                                    onClick = {
                                        selectedLevel = lvl
                                        selectedGrade = lvl.grades.first()
                                    },
                                    label = { Text(lvl.code, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlokysBlue,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedLevel.grades.forEach { g ->
                                FilterChip(
                                    selected = selectedGrade == g,
                                    onClick = { selectedGrade = g },
                                    label = { Text(g) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcilYellow,
                                        selectedLabelColor = BlokysNavyOutline
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(s.schoolCurriculumLabel, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CURRICULUM_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = curriculum.equals(preset, ignoreCase = true),
                                    onClick = { curriculum = preset },
                                    label = { Text(preset) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcilYellow,
                                        selectedLabelColor = BlokysNavyOutline
                                    ),
                                    modifier = Modifier.testTag("settings_curriculum_chip_$preset")
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = curriculum,
                            onValueChange = { if (it.length <= 60) curriculum = it },
                            label = { Text(s.curriculumInputHint) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_curriculum_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(s.languageLabel, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LANGUAGE_PRESETS.forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = {
                                        selectedLanguage = lang
                                        onLanguageChanged(lang)
                                    },
                                    label = { Text(lang, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcilYellow,
                                        selectedLabelColor = BlokysNavyOutline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_lang_chip_$lang")
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(s.subjectsLabel, style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SUBJECT_OPTIONS.forEach { subj ->
                                val active = subj in subjects
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        if (active && subjects.size > 1) subjects.remove(subj)
                                        else if (!active) subjects.add(subj)
                                    },
                                    label = { Text(subj) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        ChunkyPixelButton(
                            text = s.saveLearningProfileBtn,
                            onClick = {
                                onSaveLearningProfile(
                                    username,
                                    selectedLevel,
                                    selectedGrade,
                                    curriculum.takeIf { it.isNotBlank() },
                                    subjects.toList(),
                                    normalizeSupportedLanguage(selectedLanguage),
                                    companionName
                                ) { _, err -> errorMsg = err }
                            },
                            containerColor = QuestGreen,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "save_learning_profile_button"
                        )
                    }

                    PixelCard(containerColor = CloudWhite, borderColor = BlokysBlue) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = BlokysDeepBlue)
                            Spacer(Modifier.width(8.dp))
                            Text(s.guardianPinTitle, style = MaterialTheme.typography.titleLarge, color = BlokysDeepBlue)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (profile.guardianPinHash.isNullOrBlank()) s.guardianPinNotSet else s.guardianPinActive,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) newPin = it },
                            label = { Text(s.setUpdatePinLabel) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        ChunkyPixelButton(
                            text = s.saveGuardianPinBtn,
                            onClick = {
                                onUpdateGuardianPin(newPin)
                                newPin = ""
                            },
                            containerColor = BlokysBlue,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (errorMsg != null) {
                        Surface(
                            color = ErrorRedBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, ErrorRed)
                        ) {
                            Text(errorMsg.orEmpty(), color = ErrorRed, modifier = Modifier.padding(12.dp))
                        }
                    }

                    AutoUpdateSettingsCard(
                        updateStatus = autoUpdateStatus,
                        onCheckForUpdateNow = onCheckForUpdateNow,
                        onInstallReadyUpdate = onInstallReadyUpdate
                    )

                    PixelCard(containerColor = CloudWhite, borderColor = BlokysNavyOutline) {
                        Text(s.accountControlsTitle, style = MaterialTheme.typography.titleLarge, color = BlokysNavyOutline)
                        Spacer(Modifier.height(10.dp))
                        if (isGuestOfflineMode && onConnectGoogleAccount != null) {
                            ChunkyPixelButton(
                                text = if (isOnline) s.signInGoogleSyncShort else s.syncGoogleNeedsNetShort,
                                onClick = onConnectGoogleAccount,
                                enabled = isOnline,
                                containerColor = AcilYellow,
                                contentColor = BlokysNavyOutline,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "settings_connect_google_button"
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        OutlinedButton(
                            onClick = onLogOut,
                            border = BorderStroke(2.dp, BlokysDeepBlue),
                            modifier = Modifier.fillMaxWidth().testTag("logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = BlokysDeepBlue)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isGuestOfflineMode) s.exitOfflineModeBtn else s.logOutBtn,
                                color = BlokysDeepBlue
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            border = BorderStroke(2.dp, ErrorRed),
                            modifier = Modifier.fillMaxWidth().testTag("delete_account_button")
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = ErrorRed)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isGuestOfflineMode) s.eraseOfflineProfileBtn else s.deleteAccountBtn,
                                color = ErrorRed
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(s.deleteAccountTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.deleteAccountMessage)
                    OutlinedTextField(
                        value = deleteConfirmText,
                        onValueChange = { deleteConfirmText = it },
                        label = { Text(s.typeDeleteLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                ChunkyPixelButton(
                    text = s.deleteForeverBtn,
                    onClick = {
                        if (deleteConfirmText.trim().equals("DELETE", ignoreCase = true)) {
                            showDeleteConfirm = false
                            onDeleteAccount { err -> errorMsg = err }
                        }
                    },
                    containerColor = ErrorRed
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(s.cancel) }
            }
        )
    }
}
