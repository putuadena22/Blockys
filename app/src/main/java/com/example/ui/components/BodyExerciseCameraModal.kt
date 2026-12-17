package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.core.BONE_CONNECTIONS
import com.example.core.BodyExerciseType
import com.example.core.BodyJoint
import com.example.core.DetectedBodyPose
import com.example.core.PoseComparisonResult
import com.example.core.PoseExerciseAnalyzer
import com.example.core.PoseFeedbackKey
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.QuestGreenBg
import com.example.ui.theme.RestDeepBlue
import com.example.ui.theme.RestNightIndigo
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlinx.coroutines.delay

private const val REQUIRED_HOLD_MS = 1500L

@Composable
fun BodyExerciseCameraModal(
    exercises: List<BodyExerciseType>,
    allowClose: Boolean,
    onDismiss: () -> Unit,
    onExerciseCompleted: () -> Unit
) {
    val s = rememberBlokysStrings()
    val context = LocalContext.current
    val hasCameraHardware = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraBindError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var currentStepIndex by remember { mutableIntStateOf(0) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var detectedPose by remember { mutableStateOf<DetectedBodyPose?>(null) }
    var holdMs by remember { mutableLongStateOf(0L) }
    var isAllComplete by remember { mutableStateOf(false) }

    val safeExercises = exercises.ifEmpty { listOf(BodyExerciseType.HANDS_UP) }
    val currentTarget = safeExercises[currentStepIndex.coerceIn(0, safeExercises.lastIndex)]
    val comparison: PoseComparisonResult = remember(currentTarget, detectedPose) {
        PoseExerciseAnalyzer.evaluateExercisePose(currentTarget, detectedPose)
    }

    // Smooth hold timer: advances step when user holds matched body pose steady
    LaunchedEffect(currentStepIndex, isAllComplete, hasCameraPermission, cameraBindError) {
        if (!hasCameraPermission || cameraBindError != null || !hasCameraHardware || isAllComplete) {
            return@LaunchedEffect
        }
        while (!isAllComplete) {
            delay(100L)
            val latestResult = PoseExerciseAnalyzer.evaluateExercisePose(currentTarget, detectedPose)
            if (latestResult.isMatched) {
                holdMs = (holdMs + 100L).coerceAtMost(REQUIRED_HOLD_MS)
                if (holdMs >= REQUIRED_HOLD_MS) {
                    if (currentStepIndex < safeExercises.lastIndex) {
                        currentStepIndex++
                        holdMs = 0L
                    } else {
                        isAllComplete = true
                    }
                }
            } else {
                holdMs = (holdMs - 60L).coerceAtLeast(0L)
            }
        }
    }

    Dialog(
        onDismissRequest = { if (allowClose) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = allowClose,
            dismissOnClickOutside = false
        )
    ) {
        SkyGradientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessibilityNew,
                                contentDescription = null,
                                tint = AcilYellow,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = s.exerciseHeader,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = CloudWhite
                                )
                                Text(
                                    text = s.exerciseStepLabel(
                                        (currentStepIndex + 1).coerceAtMost(safeExercises.size),
                                        safeExercises.size
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AcilYellow
                                )
                            }
                        }

                        if (hasCameraPermission && hasCameraHardware && cameraBindError == null && !isAllComplete) {
                            IconButton(
                                onClick = { useFrontCamera = !useFrontCamera },
                                modifier = Modifier.testTag("exercise_flip_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cameraswitch,
                                    contentDescription = s.exerciseFlipCameraDesc,
                                    tint = CloudWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        if (allowClose) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("exercise_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = s.close,
                                    tint = CloudWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    when {
                        isAllComplete -> {
                            ExerciseCompletedCard(
                                onContinue = onExerciseCompleted
                            )
                        }

                        !hasCameraHardware || cameraBindError != null -> {
                            CameraUnavailableFallbackCard(
                                detail = cameraBindError,
                                onContinue = onExerciseCompleted
                            )
                        }

                        !hasCameraPermission -> {
                            CameraPermissionRequestCard(
                                onRequestPermission = {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            )
                        }

                        else -> {
                            val (title, desc) = when (currentTarget) {
                                BodyExerciseType.HANDS_UP -> s.exerciseHandsUpTitle to s.exerciseHandsUpDesc
                                BodyExerciseType.T_POSE_WINGS -> s.exerciseTPoseTitle to s.exerciseTPoseDesc
                                BodyExerciseType.FLEX_ARMS -> s.exerciseFlexTitle to s.exerciseFlexDesc
                            }

                            // Target Pose Comparison Header Card
                            PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BlokysDeepBlue
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Side-by-side Goal Pose Skeleton diagram
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = RestDeepBlue,
                                        border = BorderStroke(2.dp, AcilYellow),
                                        modifier = Modifier.size(104.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = s.exerciseTargetPoseLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AcilYellow
                                            )
                                            TargetReferenceSkeletonCanvas(
                                                target = currentTarget,
                                                modifier = Modifier.weight(1f).fillMaxWidth()
                                            )
                                        }
                                    }

                                    // Comparison metrics: Match %, Goal vs Live Elbow Angles, Hold bar
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = s.exerciseMatchLabel(comparison.matchPercent),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (comparison.isMatched) QuestGreen else BlokysDeepBlue,
                                                modifier = Modifier.testTag("exercise_match_percent")
                                            )
                                            if (comparison.isMatched) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = QuestGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        LinearProgressIndicator(
                                            progress = { (comparison.matchPercent / 100f).coerceIn(0f, 1f) },
                                            color = if (comparison.isMatched) QuestGreen else AcilYellow,
                                            trackColor = SkyBottom,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(50))
                                        )

                                        Text(
                                            text = s.exerciseTargetAngleLabel(currentTarget.targetElbowDeg),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BlokysNavyOutline
                                        )
                                        Text(
                                            text = s.exerciseLiveAngleLabel(comparison.leftElbowDeg, comparison.rightElbowDeg),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (comparison.isMatched) QuestGreen else TextSecondary
                                        )

                                        val holdRatio = (holdMs.toFloat() / REQUIRED_HOLD_MS).coerceIn(0f, 1f)
                                        if (holdRatio > 0f) {
                                            Text(
                                                text = s.exerciseHoldProgressLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = QuestGreen
                                            )
                                            LinearProgressIndicator(
                                                progress = { holdRatio },
                                                color = QuestGreen,
                                                trackColor = QuestGreenBg,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(50))
                                            )
                                        }
                                    }
                                }
                            }

                            // Live Camera Preview + Real-Time Body Bone Skeleton Overlay
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(
                                    3.dp,
                                    if (comparison.isMatched) QuestGreen else AcilYellow
                                ),
                                color = RestNightIndigo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(340.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    PoseCameraPreview(
                                        useFrontCamera = useFrontCamera,
                                        onPoseDetected = { detectedPose = it },
                                        onCameraError = { cameraBindError = it }
                                    )

                                    LiveBodyBoneOverlay(
                                        pose = detectedPose,
                                        isMatched = comparison.isMatched,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Top badge showing detected skeleton status
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = RestNightIndigo.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, AcilYellow),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = s.exerciseYourBodyLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    // Bottom live guidance pill
                                    val feedbackText = when (comparison.feedbackKey) {
                                        PoseFeedbackKey.NO_BODY_DETECTED -> s.exerciseFeedbackNoBody
                                        PoseFeedbackKey.RAISE_BOTH_HANDS -> s.exerciseFeedbackRaiseHands
                                        PoseFeedbackKey.EXTEND_ARMS_UP -> s.exerciseFeedbackExtendUp
                                        PoseFeedbackKey.STRETCH_ARMS_WIDE -> s.exerciseFeedbackStretchWide
                                        PoseFeedbackKey.LEVEL_YOUR_ARMS -> s.exerciseFeedbackLevelArms
                                        PoseFeedbackKey.BEND_ELBOWS_HERO -> s.exerciseFeedbackBendHero
                                        PoseFeedbackKey.GOOD_HOLD_STEADY -> s.exerciseFeedbackGood
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (comparison.isMatched) {
                                            QuestGreen.copy(alpha = 0.92f)
                                        } else {
                                            RestNightIndigo.copy(alpha = 0.85f)
                                        },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = feedbackText,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = s.exerciseSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = CloudWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PoseCameraPreview(
    useFrontCamera: Boolean,
    onPoseDetected: (DetectedBodyPose?) -> Unit,
    onCameraError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val poseDetector = remember {
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        PoseDetection.getClient(options)
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val cameraController = remember(context) {
        LifecycleCameraController(context)
    }

    LaunchedEffect(useFrontCamera) {
        try {
            cameraController.cameraSelector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
        } catch (e: Exception) {
            onCameraError(e.localizedMessage ?: "Camera unavailable")
        }
    }

    DisposableEffect(lifecycleOwner, poseDetector) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        try {
            val analyzer = MlKitAnalyzer(
                listOf(poseDetector),
                CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                mainExecutor
            ) { result ->
                val pose = result?.getValue(poseDetector)
                if (pose != null && pose.allPoseLandmarks.isNotEmpty()) {
                    val w = previewView.width.toFloat().coerceAtLeast(1f)
                    val h = previewView.height.toFloat().coerceAtLeast(1f)
                    onPoseDetected(PoseExerciseAnalyzer.fromMlKitPose(pose, w, h))
                } else {
                    onPoseDetected(null)
                }
            }
            cameraController.setImageAnalysisAnalyzer(mainExecutor, analyzer)
            cameraController.bindToLifecycle(lifecycleOwner)
            previewView.controller = cameraController
        } catch (e: Exception) {
            onCameraError(e.localizedMessage ?: "Unable to start camera")
        }

        onDispose {
            runCatching { cameraController.clearImageAnalysisAnalyzer() }
            runCatching { cameraController.unbind() }
            runCatching { poseDetector.close() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun LiveBodyBoneOverlay(
    pose: DetectedBodyPose?,
    isMatched: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (pose == null || pose.joints.isEmpty()) return@Canvas
        val scaleX = size.width / pose.frameWidth.coerceAtLeast(1f)
        val scaleY = size.height / pose.frameHeight.coerceAtLeast(1f)
        val boneColor = if (isMatched) Color(0xFF4ADE80) else Color(0xFF38BDF8)
        val jointColor = if (isMatched) Color(0xFFBBF7D0) else AcilYellow

        BONE_CONNECTIONS.forEach { (startJoint, endJoint) ->
            val a = pose.joints[startJoint]
            val b = pose.joints[endJoint]
            if (a != null && b != null) {
                drawLine(
                    color = boneColor,
                    start = Offset(a.x * scaleX, a.y * scaleY),
                    end = Offset(b.x * scaleX, b.y * scaleY),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        pose.joints.forEach { (joint, pt) ->
            val radius = if (joint == BodyJoint.NOSE) 9.dp.toPx() else 6.dp.toPx()
            val center = Offset(pt.x * scaleX, pt.y * scaleY)
            drawCircle(color = BlokysNavyOutline, radius = radius + 2.dp.toPx(), center = center)
            drawCircle(color = jointColor, radius = radius, center = center)
        }
    }
}

@Composable
private fun TargetReferenceSkeletonCanvas(
    target: BodyExerciseType,
    modifier: Modifier = Modifier
) {
    val refPoints = remember(target) {
        PoseExerciseAnalyzer.targetReferenceSkeleton(target)
    }
    Canvas(modifier = modifier) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
        BONE_CONNECTIONS.forEach { (aJoint, bJoint) ->
            val a = refPoints[aJoint]
            val b = refPoints[bJoint]
            if (a != null && b != null) {
                drawLine(
                    color = AcilYellow,
                    start = Offset(a.first * size.width, a.second * size.height),
                    end = Offset(b.first * size.width, b.second * size.height),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (aJoint == BodyJoint.LEFT_EYE || aJoint == BodyJoint.RIGHT_EYE) dash else null
                )
            }
        }
        refPoints.forEach { (joint, pos) ->
            val r = if (joint == BodyJoint.NOSE) 5.dp.toPx() else 3.5.dp.toPx()
            drawCircle(
                color = Color.White,
                radius = r,
                center = Offset(pos.first * size.width, pos.second * size.height)
            )
        }
    }
}

@Composable
private fun CameraPermissionRequestCard(
    onRequestPermission: () -> Unit
) {
    val s = rememberBlokysStrings()
    PixelCard(containerColor = CloudWhite, borderColor = AcilYellow) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = SkyBottom,
                border = BorderStroke(2.dp, BlokysDeepBlue),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = BlokysDeepBlue,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Text(
                text = s.exerciseCameraPermissionTitle,
                style = MaterialTheme.typography.titleLarge,
                color = BlokysDeepBlue,
                textAlign = TextAlign.Center
            )
            Text(
                text = s.exerciseCameraPermissionBody,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            ChunkyPixelButton(
                text = s.exerciseGrantCameraBtn,
                onClick = onRequestPermission,
                containerColor = QuestGreen,
                modifier = Modifier.fillMaxWidth(),
                testTag = "exercise_grant_camera_button"
            )
        }
    }
}

@Composable
private fun CameraUnavailableFallbackCard(
    detail: String?,
    onContinue: () -> Unit
) {
    val s = rememberBlokysStrings()
    PixelCard(containerColor = CloudWhite, borderColor = AcilYellow) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = s.exerciseCameraUnavailableTitle,
                style = MaterialTheme.typography.titleLarge,
                color = ErrorRed,
                textAlign = TextAlign.Center
            )
            Text(
                text = s.exerciseCameraUnavailableBody,
                style = MaterialTheme.typography.bodyMedium,
                color = BlokysNavyOutline,
                textAlign = TextAlign.Center
            )
            if (!detail.isNullOrBlank()) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
            ChunkyPixelButton(
                text = s.exerciseContinueFallbackBtn,
                onClick = onContinue,
                containerColor = QuestGreen,
                modifier = Modifier.fillMaxWidth(),
                testTag = "exercise_camera_unavailable_continue"
            )
        }
    }
}

@Composable
private fun ExerciseCompletedCard(
    onContinue: () -> Unit
) {
    val s = rememberBlokysStrings()
    PixelCard(containerColor = CloudWhite, borderColor = QuestGreen) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = QuestGreenBg,
                border = BorderStroke(3.dp, QuestGreen),
                modifier = Modifier.size(120.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_happy),
                    contentDescription = s.exerciseCompleteTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(10.dp)
                )
            }
            Text(
                text = s.exerciseCompleteTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = QuestGreen,
                textAlign = TextAlign.Center
            )
            Text(
                text = s.exerciseCompleteBody,
                style = MaterialTheme.typography.bodyLarge,
                color = BlokysNavyOutline,
                textAlign = TextAlign.Center
            )
            ChunkyPixelButton(
                text = s.exerciseContinuePlayBtn,
                onClick = onContinue,
                containerColor = QuestGreen,
                modifier = Modifier.fillMaxWidth(),
                testTag = "exercise_complete_continue_button"
            )
        }
    }
}
