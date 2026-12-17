package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.BodyExerciseType
import com.example.core.getRemainingRestFormatted
import com.example.ui.components.BodyExerciseCameraModal
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.PixelCard
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.RestDeepBlue
import com.example.ui.theme.RestMoonYellow
import com.example.ui.theme.RestNightIndigo
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import kotlinx.coroutines.delay

@Composable
fun RestLockoutOverlay(
    restUntilEpochMs: Long,
    hasGuardianPin: Boolean,
    onVerifyOverride: (enteredPin: String, newPinIfUnset: String?) -> Boolean,
    onVerifyCredentialsOnly: ((enteredPin: String, newPinIfUnset: String?) -> Boolean)? = null,
    onUnlockAfterExercise: (() -> Unit)? = null
) {
    // Block system back navigation while 2-hour rest lockout is active
    BackHandler(enabled = true) {}

    val s = rememberBlokysStrings()
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showOverrideDialog by remember { mutableStateOf(false) }
    var showBreakExerciseOnly by remember { mutableStateOf(false) }
    var showUnlockExerciseGate by remember { mutableStateOf(false) }

    LaunchedEffect(restUntilEpochMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val formattedTime = getRemainingRestFormatted(restUntilEpochMs, nowMs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RestDeepBlue, RestNightIndigo)
                )
            )
            .safeDrawingPadding()
            .testTag("rest_lockout_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                0.15f to 0.12f, 0.82f to 0.14f, 0.28f to 0.24f,
                0.72f to 0.28f, 0.12f to 0.72f, 0.88f to 0.76f
            )
            stars.forEach { (xr, yr) ->
                drawCircle(
                    color = RestMoonYellow.copy(alpha = 0.55f),
                    radius = 3.dp.toPx(),
                    center = Offset(size.width * xr, size.height * yr)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = CloudWhite.copy(alpha = 0.95f),
                    border = BorderStroke(4.dp, RestMoonYellow),
                    modifier = Modifier.size(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_sleeping),
                        contentDescription = s.restTimeHeading,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = RestNightIndigo.copy(alpha = 0.8f),
                    border = BorderStroke(3.dp, RestMoonYellow)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = s.restTimeHeading,
                            style = MaterialTheme.typography.labelLarge,
                            color = RestMoonYellow
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 40.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("rest_countdown_timer")
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                PixelCard(
                    containerColor = CloudWhite,
                    borderColor = RestMoonYellow
                ) {
                    Text(
                        text = s.restMessage,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = RestNightIndigo,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(16.dp))
                ChunkyPixelButton(
                    text = s.restBodyExerciseBtn,
                    onClick = { showBreakExerciseOnly = true },
                    containerColor = QuestGreen,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "rest_body_exercise_button"
                )

                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showOverrideDialog = true },
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("guardian_override_button")
                ) {
                    Text(
                        text = s.guardianOverrideBtn,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }

    if (showOverrideDialog) {
        var pinInput by remember { mutableStateOf("") }
        var mathAnswer by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showOverrideDialog = false },
            title = { Text(s.guardianOverrideBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (hasGuardianPin) {
                        Text(s.guardianOverridePrompt)
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinInput = it },
                            label = { Text(s.guardianPinFieldLabel) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(s.guardianCreateCheckPrompt)
                        OutlinedTextField(
                            value = mathAnswer,
                            onValueChange = { if (it.all(Char::isDigit)) mathAnswer = it },
                            label = { Text("14 × 7 = ?") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinInput = it },
                            label = { Text(s.createPinFieldLabel) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (onVerifyCredentialsOnly != null && onUnlockAfterExercise != null) {
                        Text(
                            text = s.restOverrideExerciseHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (pinError != null) {
                        Text(pinError.orEmpty(), color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                ChunkyPixelButton(
                    text = s.unlockBtn,
                    onClick = {
                        val verifyCreds = onVerifyCredentialsOnly ?: onVerifyOverride
                        if (hasGuardianPin) {
                            val ok = verifyCreds(pinInput, null)
                            if (ok) {
                                showOverrideDialog = false
                                if (onVerifyCredentialsOnly != null && onUnlockAfterExercise != null) {
                                    showUnlockExerciseGate = true
                                }
                            } else {
                                pinError = s.incorrectPinErr
                            }
                        } else {
                            if (mathAnswer.trim() != "98") {
                                pinError = s.incorrectMathErr
                            } else if (pinInput.length < 4) {
                                pinError = s.pinLengthErr
                            } else {
                                val ok = verifyCreds("", pinInput)
                                if (ok) {
                                    showOverrideDialog = false
                                    if (onVerifyCredentialsOnly != null && onUnlockAfterExercise != null) {
                                        showUnlockExerciseGate = true
                                    }
                                }
                            }
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showOverrideDialog = false }) {
                    Text(s.cancel)
                }
            }
        )
    }

    if (showBreakExerciseOnly) {
        BodyExerciseCameraModal(
            exercises = listOf(
                BodyExerciseType.HANDS_UP,
                BodyExerciseType.T_POSE_WINGS,
                BodyExerciseType.FLEX_ARMS
            ),
            allowClose = true,
            onDismiss = { showBreakExerciseOnly = false },
            onExerciseCompleted = { showBreakExerciseOnly = false }
        )
    }

    if (showUnlockExerciseGate) {
        BodyExerciseCameraModal(
            exercises = listOf(
                BodyExerciseType.HANDS_UP,
                BodyExerciseType.T_POSE_WINGS,
                BodyExerciseType.FLEX_ARMS
            ),
            allowClose = true,
            onDismiss = { showUnlockExerciseGate = false },
            onExerciseCompleted = {
                showUnlockExerciseGate = false
                onUnlockAfterExercise?.invoke()
            }
        )
    }
}

