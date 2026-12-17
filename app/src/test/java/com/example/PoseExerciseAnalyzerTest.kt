package com.example

import com.example.core.BONE_CONNECTIONS
import com.example.core.BodyExerciseType
import com.example.core.BodyJoint
import com.example.core.BodyPoint
import com.example.core.DetectedBodyPose
import com.example.core.PoseExerciseAnalyzer
import com.example.core.PoseFeedbackKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoseExerciseAnalyzerTest {

    @Test
    fun computeAngleDegreesMeasuresExactJointAngles() {
        val rightAngle = PoseExerciseAnalyzer.computeAngleDegrees(
            a = BodyPoint(0f, 100f),
            b = BodyPoint(0f, 0f),
            c = BodyPoint(100f, 0f)
        )
        assertEquals(90f, rightAngle, 0.5f)

        val straightAngle = PoseExerciseAnalyzer.computeAngleDegrees(
            a = BodyPoint(0f, 200f),
            b = BodyPoint(0f, 100f),
            c = BodyPoint(0f, 0f)
        )
        assertEquals(180f, straightAngle, 0.5f)
    }

    @Test
    fun evaluatesHandsUpExerciseMatchAndGuidance() {
        // Raised both arms straight overhead
        val matchedPose = DetectedBodyPose(
            joints = mapOf(
                BodyJoint.LEFT_SHOULDER to BodyPoint(200f, 300f),
                BodyJoint.RIGHT_SHOULDER to BodyPoint(300f, 300f),
                BodyJoint.LEFT_ELBOW to BodyPoint(190f, 220f),
                BodyJoint.RIGHT_ELBOW to BodyPoint(310f, 220f),
                BodyJoint.LEFT_WRIST to BodyPoint(190f, 130f),
                BodyJoint.RIGHT_WRIST to BodyPoint(310f, 130f)
            )
        )
        val ok = PoseExerciseAnalyzer.evaluateExercisePose(BodyExerciseType.HANDS_UP, matchedPose)
        assertTrue("Expected HANDS_UP match >= 75%, was ${ok.matchPercent}", ok.isMatched)
        assertEquals(PoseFeedbackKey.GOOD_HOLD_STEADY, ok.feedbackKey)

        // Arms hanging down
        val relaxedPose = DetectedBodyPose(
            joints = mapOf(
                BodyJoint.LEFT_SHOULDER to BodyPoint(200f, 300f),
                BodyJoint.RIGHT_SHOULDER to BodyPoint(300f, 300f),
                BodyJoint.LEFT_ELBOW to BodyPoint(190f, 390f),
                BodyJoint.RIGHT_ELBOW to BodyPoint(310f, 390f),
                BodyJoint.LEFT_WRIST to BodyPoint(190f, 480f),
                BodyJoint.RIGHT_WRIST to BodyPoint(310f, 480f)
            )
        )
        val low = PoseExerciseAnalyzer.evaluateExercisePose(BodyExerciseType.HANDS_UP, relaxedPose)
        assertFalse(low.isMatched)
        assertEquals(PoseFeedbackKey.RAISE_BOTH_HANDS, low.feedbackKey)
    }

    @Test
    fun evaluatesTPoseWingsAndFlexArms() {
        // T-Pose: arms stretched wide horizontally at shoulder height
        val tPose = DetectedBodyPose(
            joints = mapOf(
                BodyJoint.LEFT_SHOULDER to BodyPoint(200f, 300f),
                BodyJoint.RIGHT_SHOULDER to BodyPoint(300f, 300f),
                BodyJoint.LEFT_ELBOW to BodyPoint(120f, 300f),
                BodyJoint.RIGHT_ELBOW to BodyPoint(380f, 300f),
                BodyJoint.LEFT_WRIST to BodyPoint(40f, 300f),
                BodyJoint.RIGHT_WRIST to BodyPoint(460f, 300f)
            )
        )
        val tResult = PoseExerciseAnalyzer.evaluateExercisePose(BodyExerciseType.T_POSE_WINGS, tPose)
        assertTrue("Expected T_POSE_WINGS match >= 75%, was ${tResult.matchPercent}", tResult.isMatched)
        assertEquals(PoseFeedbackKey.GOOD_HOLD_STEADY, tResult.feedbackKey)

        // Same T-Pose should NOT match FLEX_ARMS (elbows straight ~180° instead of 90°)
        val flexMismatch = PoseExerciseAnalyzer.evaluateExercisePose(BodyExerciseType.FLEX_ARMS, tPose)
        assertFalse(flexMismatch.isMatched)
        assertEquals(PoseFeedbackKey.BEND_ELBOWS_HERO, flexMismatch.feedbackKey)

        // Hero Flex: elbows out & bent 90° with wrists up
        val flexPose = DetectedBodyPose(
            joints = mapOf(
                BodyJoint.LEFT_SHOULDER to BodyPoint(200f, 300f),
                BodyJoint.RIGHT_SHOULDER to BodyPoint(300f, 300f),
                BodyJoint.LEFT_ELBOW to BodyPoint(140f, 300f),
                BodyJoint.RIGHT_ELBOW to BodyPoint(360f, 300f),
                BodyJoint.LEFT_WRIST to BodyPoint(140f, 220f),
                BodyJoint.RIGHT_WRIST to BodyPoint(360f, 220f)
            )
        )
        val flexResult = PoseExerciseAnalyzer.evaluateExercisePose(BodyExerciseType.FLEX_ARMS, flexPose)
        assertTrue("Expected FLEX_ARMS match >= 75%, was ${flexResult.matchPercent}", flexResult.isMatched)
        assertEquals(90, flexResult.leftElbowDeg ?: 0)
        assertEquals(90, flexResult.rightElbowDeg ?: 0)
    }

    @Test
    fun missingPoseReturnsZeroPercentAndReferenceSkeletonsExist() {
        val empty = PoseExerciseAnalyzer.evaluateExercisePose(BodyExerciseType.HANDS_UP, null)
        assertFalse(empty.isMatched)
        assertEquals(0, empty.matchPercent)
        assertEquals(PoseFeedbackKey.NO_BODY_DETECTED, empty.feedbackKey)

        assertTrue(BONE_CONNECTIONS.isNotEmpty())
        for (exercise in BodyExerciseType.entries) {
            val ref = PoseExerciseAnalyzer.targetReferenceSkeleton(exercise)
            assertTrue(BodyJoint.LEFT_WRIST in ref)
            assertTrue(BodyJoint.RIGHT_WRIST in ref)
            assertTrue(BodyJoint.LEFT_SHOULDER in ref)
            assertTrue(BodyJoint.RIGHT_SHOULDER in ref)
        }
    }
}
