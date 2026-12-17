package com.example.core

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot

enum class BodyExerciseType(
    val targetElbowDeg: Int,
    val targetShoulderDeg: Int
) {
    HANDS_UP(targetElbowDeg = 170, targetShoulderDeg = 170),
    T_POSE_WINGS(targetElbowDeg = 175, targetShoulderDeg = 90),
    FLEX_ARMS(targetElbowDeg = 90, targetShoulderDeg = 90)
}

enum class BodyJoint {
    NOSE,
    LEFT_EYE,
    RIGHT_EYE,
    LEFT_SHOULDER,
    RIGHT_SHOULDER,
    LEFT_ELBOW,
    RIGHT_ELBOW,
    LEFT_WRIST,
    RIGHT_WRIST,
    LEFT_HIP,
    RIGHT_HIP,
    LEFT_KNEE,
    RIGHT_KNEE,
    LEFT_ANKLE,
    RIGHT_ANKLE
}

data class BodyPoint(
    val x: Float,
    val y: Float,
    val confidence: Float = 1f
)

data class DetectedBodyPose(
    val joints: Map<BodyJoint, BodyPoint>,
    val frameWidth: Float = 1f,
    val frameHeight: Float = 1f
)

enum class PoseFeedbackKey {
    NO_BODY_DETECTED,
    RAISE_BOTH_HANDS,
    EXTEND_ARMS_UP,
    STRETCH_ARMS_WIDE,
    LEVEL_YOUR_ARMS,
    BEND_ELBOWS_HERO,
    GOOD_HOLD_STEADY
}

data class PoseComparisonResult(
    val matchPercent: Int,
    val isMatched: Boolean,
    val leftElbowDeg: Int?,
    val rightElbowDeg: Int?,
    val leftShoulderDeg: Int?,
    val rightShoulderDeg: Int?,
    val feedbackKey: PoseFeedbackKey
)

val BONE_CONNECTIONS: List<Pair<BodyJoint, BodyJoint>> = listOf(
    BodyJoint.LEFT_EYE to BodyJoint.NOSE,
    BodyJoint.RIGHT_EYE to BodyJoint.NOSE,
    BodyJoint.LEFT_SHOULDER to BodyJoint.RIGHT_SHOULDER,
    BodyJoint.LEFT_SHOULDER to BodyJoint.LEFT_ELBOW,
    BodyJoint.LEFT_ELBOW to BodyJoint.LEFT_WRIST,
    BodyJoint.RIGHT_SHOULDER to BodyJoint.RIGHT_ELBOW,
    BodyJoint.RIGHT_ELBOW to BodyJoint.RIGHT_WRIST,
    BodyJoint.LEFT_SHOULDER to BodyJoint.LEFT_HIP,
    BodyJoint.RIGHT_SHOULDER to BodyJoint.RIGHT_HIP,
    BodyJoint.LEFT_HIP to BodyJoint.RIGHT_HIP,
    BodyJoint.LEFT_HIP to BodyJoint.LEFT_KNEE,
    BodyJoint.LEFT_KNEE to BodyJoint.LEFT_ANKLE,
    BodyJoint.RIGHT_HIP to BodyJoint.RIGHT_KNEE,
    BodyJoint.RIGHT_KNEE to BodyJoint.RIGHT_ANKLE
)

object PoseExerciseAnalyzer {
    private const val MIN_CONFIDENCE = 0.42f
    const val MATCH_THRESHOLD_PERCENT = 75

    fun fromMlKitPose(pose: Pose, frameWidth: Float, frameHeight: Float): DetectedBodyPose {
        val map = mutableMapOf<BodyJoint, BodyPoint>()
        fun addIfConfident(joint: BodyJoint, type: Int) {
            val lm = pose.getPoseLandmark(type) ?: return
            if (lm.inFrameLikelihood >= MIN_CONFIDENCE) {
                map[joint] = BodyPoint(lm.position.x, lm.position.y, lm.inFrameLikelihood)
            }
        }
        addIfConfident(BodyJoint.NOSE, PoseLandmark.NOSE)
        addIfConfident(BodyJoint.LEFT_EYE, PoseLandmark.LEFT_EYE)
        addIfConfident(BodyJoint.RIGHT_EYE, PoseLandmark.RIGHT_EYE)
        addIfConfident(BodyJoint.LEFT_SHOULDER, PoseLandmark.LEFT_SHOULDER)
        addIfConfident(BodyJoint.RIGHT_SHOULDER, PoseLandmark.RIGHT_SHOULDER)
        addIfConfident(BodyJoint.LEFT_ELBOW, PoseLandmark.LEFT_ELBOW)
        addIfConfident(BodyJoint.RIGHT_ELBOW, PoseLandmark.RIGHT_ELBOW)
        addIfConfident(BodyJoint.LEFT_WRIST, PoseLandmark.LEFT_WRIST)
        addIfConfident(BodyJoint.RIGHT_WRIST, PoseLandmark.RIGHT_WRIST)
        addIfConfident(BodyJoint.LEFT_HIP, PoseLandmark.LEFT_HIP)
        addIfConfident(BodyJoint.RIGHT_HIP, PoseLandmark.RIGHT_HIP)
        addIfConfident(BodyJoint.LEFT_KNEE, PoseLandmark.LEFT_KNEE)
        addIfConfident(BodyJoint.RIGHT_KNEE, PoseLandmark.RIGHT_KNEE)
        addIfConfident(BodyJoint.LEFT_ANKLE, PoseLandmark.LEFT_ANKLE)
        addIfConfident(BodyJoint.RIGHT_ANKLE, PoseLandmark.RIGHT_ANKLE)
        return DetectedBodyPose(
            joints = map,
            frameWidth = frameWidth.coerceAtLeast(1f),
            frameHeight = frameHeight.coerceAtLeast(1f)
        )
    }

    fun computeAngleDegrees(a: BodyPoint, b: BodyPoint, c: BodyPoint): Float {
        val bax = a.x - b.x
        val bay = a.y - b.y
        val bcx = c.x - b.x
        val bcy = c.y - b.y
        val magA = hypot(bax, bay)
        val magC = hypot(bcx, bcy)
        if (magA < 1e-4f || magC < 1e-4f) return 0f
        val dot = (bax * bcx + bay * bcy) / (magA * magC)
        val clamped = dot.coerceIn(-1f, 1f)
        return Math.toDegrees(acos(clamped.toDouble())).toFloat()
    }

    fun evaluateExercisePose(
        target: BodyExerciseType,
        pose: DetectedBodyPose?
    ): PoseComparisonResult {
        if (pose == null || pose.joints.isEmpty()) {
            return PoseComparisonResult(
                matchPercent = 0,
                isMatched = false,
                leftElbowDeg = null,
                rightElbowDeg = null,
                leftShoulderDeg = null,
                rightShoulderDeg = null,
                feedbackKey = PoseFeedbackKey.NO_BODY_DETECTED
            )
        }

        val j = pose.joints
        val ls = j[BodyJoint.LEFT_SHOULDER]
        val rs = j[BodyJoint.RIGHT_SHOULDER]
        val le = j[BodyJoint.LEFT_ELBOW]
        val re = j[BodyJoint.RIGHT_ELBOW]
        val lw = j[BodyJoint.LEFT_WRIST]
        val rw = j[BodyJoint.RIGHT_WRIST]
        val lh = j[BodyJoint.LEFT_HIP]
        val rh = j[BodyJoint.RIGHT_HIP]

        if (ls == null || rs == null || le == null || re == null || lw == null || rw == null) {
            return PoseComparisonResult(
                matchPercent = 0,
                isMatched = false,
                leftElbowDeg = null,
                rightElbowDeg = null,
                leftShoulderDeg = null,
                rightShoulderDeg = null,
                feedbackKey = PoseFeedbackKey.NO_BODY_DETECTED
            )
        }

        val shoulderWidth = hypot(ls.x - rs.x, ls.y - rs.y).coerceAtLeast(20f)
        val leftElbowAngle = computeAngleDegrees(ls, le, lw)
        val rightElbowAngle = computeAngleDegrees(rs, re, rw)

        // Approximate vertical reference downward from shoulder if hip is out of camera frame
        val leftHipRef = lh ?: BodyPoint(ls.x, ls.y + shoulderWidth * 1.4f)
        val rightHipRef = rh ?: BodyPoint(rs.x, rs.y + shoulderWidth * 1.4f)
        val leftShoulderAngle = computeAngleDegrees(leftHipRef, ls, le)
        val rightShoulderAngle = computeAngleDegrees(rightHipRef, rs, re)

        val (scorePercent, feedback) = when (target) {
            BodyExerciseType.HANDS_UP -> scoreHandsUp(
                ls, rs, le, re, lw, rw, shoulderWidth, leftElbowAngle, rightElbowAngle
            )
            BodyExerciseType.T_POSE_WINGS -> scoreTPose(
                ls, rs, lw, rw, shoulderWidth, leftElbowAngle, rightElbowAngle
            )
            BodyExerciseType.FLEX_ARMS -> scoreFlexArms(
                ls, rs, le, re, lw, rw, shoulderWidth, leftElbowAngle, rightElbowAngle
            )
        }

        return PoseComparisonResult(
            matchPercent = scorePercent,
            isMatched = scorePercent >= MATCH_THRESHOLD_PERCENT,
            leftElbowDeg = leftElbowAngle.toInt(),
            rightElbowDeg = rightElbowAngle.toInt(),
            leftShoulderDeg = leftShoulderAngle.toInt(),
            rightShoulderDeg = rightShoulderAngle.toInt(),
            feedbackKey = feedback
        )
    }

    private fun scoreHandsUp(
        ls: BodyPoint,
        rs: BodyPoint,
        le: BodyPoint,
        re: BodyPoint,
        lw: BodyPoint,
        rw: BodyPoint,
        shoulderWidth: Float,
        leftElbowAngle: Float,
        rightElbowAngle: Float
    ): Pair<Int, PoseFeedbackKey> {
        fun armScore(shoulder: BodyPoint, elbow: BodyPoint, wrist: BodyPoint, elbowAngle: Float): Pair<Float, Boolean> {
            val wristAboveShoulder = (shoulder.y - wrist.y) / shoulderWidth
            val elbowAboveShoulder = (shoulder.y - elbow.y) / shoulderWidth
            val heightRatio = ((wristAboveShoulder - 0.1f) / 0.85f).coerceIn(0f, 1f)
            val elbowHeightRatio = ((elbowAboveShoulder + 0.1f) / 0.55f).coerceIn(0f, 1f)
            val straightRatio = ((elbowAngle - 105f) / 60f).coerceIn(0f, 1f)
            val total = heightRatio * 0.55f + elbowHeightRatio * 0.2f + straightRatio * 0.25f
            return total to (wristAboveShoulder >= 0.45f)
        }

        val (leftScore, leftHigh) = armScore(ls, le, lw, leftElbowAngle)
        val (rightScore, rightHigh) = armScore(rs, re, rw, rightElbowAngle)
        val pct = (((leftScore + rightScore) / 2f) * 100f).toInt().coerceIn(0, 100)

        val feedback = when {
            pct >= MATCH_THRESHOLD_PERCENT -> PoseFeedbackKey.GOOD_HOLD_STEADY
            !leftHigh || !rightHigh -> PoseFeedbackKey.RAISE_BOTH_HANDS
            else -> PoseFeedbackKey.EXTEND_ARMS_UP
        }
        return pct to feedback
    }

    private fun scoreTPose(
        ls: BodyPoint,
        rs: BodyPoint,
        lw: BodyPoint,
        rw: BodyPoint,
        shoulderWidth: Float,
        leftElbowAngle: Float,
        rightElbowAngle: Float
    ): Pair<Int, PoseFeedbackKey> {
        fun armScore(shoulder: BodyPoint, wrist: BodyPoint, elbowAngle: Float): Triple<Float, Boolean, Boolean> {
            val horizontalReach = abs(wrist.x - shoulder.x) / shoulderWidth
            val verticalOffset = abs(wrist.y - shoulder.y) / shoulderWidth
            val reachScore = ((horizontalReach - 0.35f) / 0.75f).coerceIn(0f, 1f)
            val levelScore = (1f - (verticalOffset - 0.15f) / 0.65f).coerceIn(0f, 1f)
            val straightScore = ((elbowAngle - 115f) / 50f).coerceIn(0f, 1f)
            val total = reachScore * 0.45f + levelScore * 0.35f + straightScore * 0.2f
            return Triple(total, horizontalReach >= 0.7f, verticalOffset <= 0.45f)
        }

        val (lScore, lWide, lLevel) = armScore(ls, lw, leftElbowAngle)
        val (rScore, rWide, rLevel) = armScore(rs, rw, rightElbowAngle)
        val pct = (((lScore + rScore) / 2f) * 100f).toInt().coerceIn(0, 100)

        val feedback = when {
            pct >= MATCH_THRESHOLD_PERCENT -> PoseFeedbackKey.GOOD_HOLD_STEADY
            !lWide || !rWide -> PoseFeedbackKey.STRETCH_ARMS_WIDE
            !lLevel || !rLevel -> PoseFeedbackKey.LEVEL_YOUR_ARMS
            else -> PoseFeedbackKey.STRETCH_ARMS_WIDE
        }
        return pct to feedback
    }

    private fun scoreFlexArms(
        ls: BodyPoint,
        rs: BodyPoint,
        le: BodyPoint,
        re: BodyPoint,
        lw: BodyPoint,
        rw: BodyPoint,
        shoulderWidth: Float,
        leftElbowAngle: Float,
        rightElbowAngle: Float
    ): Pair<Int, PoseFeedbackKey> {
        fun armScore(shoulder: BodyPoint, elbow: BodyPoint, wrist: BodyPoint, elbowAngle: Float): Float {
            val elbowOut = (abs(elbow.x - shoulder.x) / shoulderWidth).let { ((it - 0.2f) / 0.45f).coerceIn(0f, 1f) }
            val elbowLevel = (1f - abs(elbow.y - shoulder.y) / (shoulderWidth * 0.75f)).coerceIn(0f, 1f)
            val angleDiff = abs(elbowAngle - 90f)
            val angleScore = (1f - (angleDiff - 12f) / 55f).coerceIn(0f, 1f)
            val wristUp = ((elbow.y - wrist.y) / (shoulderWidth * 0.45f)).coerceIn(0f, 1f)
            return elbowOut * 0.25f + elbowLevel * 0.2f + angleScore * 0.35f + wristUp * 0.2f
        }

        val lScore = armScore(ls, le, lw, leftElbowAngle)
        val rScore = armScore(rs, re, rw, rightElbowAngle)
        val pct = (((lScore + rScore) / 2f) * 100f).toInt().coerceIn(0, 100)
        val feedback = if (pct >= MATCH_THRESHOLD_PERCENT) {
            PoseFeedbackKey.GOOD_HOLD_STEADY
        } else {
            PoseFeedbackKey.BEND_ELBOWS_HERO
        }
        return pct to feedback
    }

    /**
     * Normalized (0..1) anatomical reference skeleton coordinates for side-by-side comparison UI.
     */
    fun targetReferenceSkeleton(target: BodyExerciseType): Map<BodyJoint, Pair<Float, Float>> {
        val base = mutableMapOf(
            BodyJoint.NOSE to (0.50f to 0.24f),
            BodyJoint.LEFT_EYE to (0.47f to 0.21f),
            BodyJoint.RIGHT_EYE to (0.53f to 0.21f),
            BodyJoint.LEFT_SHOULDER to (0.38f to 0.38f),
            BodyJoint.RIGHT_SHOULDER to (0.62f to 0.38f),
            BodyJoint.LEFT_HIP to (0.42f to 0.65f),
            BodyJoint.RIGHT_HIP to (0.58f to 0.65f),
            BodyJoint.LEFT_KNEE to (0.41f to 0.80f),
            BodyJoint.RIGHT_KNEE to (0.59f to 0.80f),
            BodyJoint.LEFT_ANKLE to (0.40f to 0.94f),
            BodyJoint.RIGHT_ANKLE to (0.60f to 0.94f)
        )
        when (target) {
            BodyExerciseType.HANDS_UP -> {
                base[BodyJoint.LEFT_ELBOW] = 0.33f to 0.24f
                base[BodyJoint.LEFT_WRIST] = 0.34f to 0.10f
                base[BodyJoint.RIGHT_ELBOW] = 0.67f to 0.24f
                base[BodyJoint.RIGHT_WRIST] = 0.66f to 0.10f
            }
            BodyExerciseType.T_POSE_WINGS -> {
                base[BodyJoint.LEFT_ELBOW] = 0.23f to 0.38f
                base[BodyJoint.LEFT_WRIST] = 0.08f to 0.38f
                base[BodyJoint.RIGHT_ELBOW] = 0.77f to 0.38f
                base[BodyJoint.RIGHT_WRIST] = 0.92f to 0.38f
            }
            BodyExerciseType.FLEX_ARMS -> {
                base[BodyJoint.LEFT_ELBOW] = 0.22f to 0.40f
                base[BodyJoint.LEFT_WRIST] = 0.22f to 0.22f
                base[BodyJoint.RIGHT_ELBOW] = 0.78f to 0.40f
                base[BodyJoint.RIGHT_WRIST] = 0.78f to 0.22f
            }
        }
        return base
    }
}
