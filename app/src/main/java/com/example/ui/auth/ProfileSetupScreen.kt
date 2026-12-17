package com.example.ui.auth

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.CURRICULUM_PRESETS
import com.example.data.model.EducationLevel
import com.example.data.model.LANGUAGE_PRESETS
import com.example.data.model.SUBJECT_OPTIONS
import com.example.data.model.normalizeSupportedLanguage
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.DottedBlueAuthBackground
import com.example.ui.components.PixelCard
import com.example.ui.components.PuffyCloudHeader
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.rememberBlokysStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    defaultEmail: String,
    defaultDisplayName: String,
    initialLanguage: String = LocalAppLanguage.current,
    onLanguageSelected: (String) -> Unit = {},
    onSubmitProfile: (
        username: String,
        email: String,
        level: EducationLevel,
        grade: String,
        curriculum: String?,
        subjects: List<String>,
        preferredLanguage: String,
        companionName: String,
        guardianPin: String?,
        onDone: (String?) -> Unit
    ) -> Unit
) {
    val s = rememberBlokysStrings()
    var nickname by remember { mutableStateOf(defaultDisplayName.ifBlank { "" }.take(30)) }
    var companionName by remember { mutableStateOf("Acil") }
    var selectedLevel by remember { mutableStateOf(EducationLevel.SD) }
    var selectedGrade by remember { mutableStateOf(EducationLevel.SD.grades.first()) }
    var curriculum by remember { mutableStateOf("") }
    var selectedLanguage by remember(initialLanguage) { mutableStateOf(normalizeSupportedLanguage(initialLanguage)) }
    val selectedSubjects = remember { mutableStateListOf("Math", "Science") }
    var guardianPin by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    DottedBlueAuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PuffyCloudHeader(title = s.setupHeader)

            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                PixelCard(
                    containerColor = CloudWhite,
                    borderColor = BlokysDeepBlue
                ) {
                    Text(
                        text = s.setupTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = BlokysDeepBlue
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.setupSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = s.setupLanguageLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = BlokysNavyOutline
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LANGUAGE_PRESETS.forEach { lang ->
                            FilterChip(
                                selected = selectedLanguage == lang,
                                onClick = {
                                    selectedLanguage = lang
                                    onLanguageSelected(lang)
                                },
                                label = { Text(lang, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcilYellow,
                                    selectedLabelColor = BlokysNavyOutline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("setup_lang_chip_$lang")
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { if (it.length <= 30) nickname = it },
                        label = { Text(s.setupNicknameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_nickname_input")
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = companionName,
                        onValueChange = { if (it.length <= 24) companionName = it },
                        label = { Text(s.setupCompanionLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_companion_input")
                    )
                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = s.setupEduLevelLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = BlokysNavyOutline
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EducationLevel.entries.forEach { level ->
                            val selected = level == selectedLevel
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedLevel = level
                                    selectedGrade = level.grades.first()
                                },
                                label = { Text(level.code, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BlokysBlue,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f).testTag("level_chip_${level.code}")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${s.setupGradeLabel} (${selectedLevel.localizedLabel(s.isIndonesian)}) *",
                        style = MaterialTheme.typography.titleMedium,
                        color = BlokysNavyOutline
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedLevel.grades.forEach { grade ->
                            FilterChip(
                                selected = selectedGrade == grade,
                                onClick = { selectedGrade = grade },
                                label = { Text(grade) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcilYellow,
                                    selectedLabelColor = BlokysNavyOutline
                                ),
                                modifier = Modifier.testTag("grade_chip_$grade")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = s.setupCurriculumLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = BlokysNavyOutline
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CURRICULUM_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = curriculum.equals(preset, ignoreCase = true),
                                onClick = { curriculum = preset },
                                label = { Text(preset) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcilYellow,
                                    selectedLabelColor = BlokysNavyOutline
                                ),
                                modifier = Modifier.testTag("setup_curriculum_chip_$preset")
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = curriculum,
                        onValueChange = { if (it.length <= 60) curriculum = it },
                        label = { Text(s.setupCurriculumInputLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_curriculum_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = s.setupSubjectsLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = BlokysNavyOutline
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SUBJECT_OPTIONS.forEach { subject ->
                            val active = subject in selectedSubjects
                            FilterChip(
                                selected = active,
                                onClick = {
                                    if (active && selectedSubjects.size > 1) {
                                        selectedSubjects.remove(subject)
                                    } else if (!active) {
                                        selectedSubjects.add(subject)
                                    }
                                },
                                label = { Text(subject) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyBottom,
                                    selectedLabelColor = BlokysDeepBlue
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = guardianPin,
                        onValueChange = { input ->
                            if (input.length <= 8 && input.all { it.isDigit() }) guardianPin = input
                        },
                        label = { Text(s.setupPinLabel) },
                        supportingText = { Text(s.setupPinSupport) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = ErrorRedBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, ErrorRed)
                        ) {
                            Text(
                                text = errorMsg.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    ChunkyPixelButton(
                        text = if (isSaving) s.setupSaving else s.setupStartButton,
                        onClick = {
                            if (nickname.trim().length < 2) {
                                errorMsg = s.setupNicknameError
                                return@ChunkyPixelButton
                            }
                            isSaving = true
                            errorMsg = null
                            onSubmitProfile(
                                nickname.trim(),
                                defaultEmail,
                                selectedLevel,
                                selectedGrade,
                                curriculum.trim().takeIf { it.isNotEmpty() },
                                selectedSubjects.toList(),
                                normalizeSupportedLanguage(selectedLanguage),
                                companionName.trim().ifBlank { "Acil" },
                                guardianPin.takeIf { it.length >= 4 }
                            ) { err ->
                                isSaving = false
                                errorMsg = err
                            }
                        },
                        enabled = !isSaving,
                        containerColor = QuestGreen,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "complete_setup_button"
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
