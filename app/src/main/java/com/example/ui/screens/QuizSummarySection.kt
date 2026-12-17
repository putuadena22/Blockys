package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizTopicPack
import com.example.data.model.UserProfile
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.PixelCard
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.QuestGreenBg
import com.example.ui.theme.QuizzOrange
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import java.util.UUID

data class ActiveQuizSession(
    val sessionId: String = UUID.randomUUID().toString(),
    val packId: String?,
    val subject: String,
    val topic: String,
    val curriculumTag: String,
    val learningObjective: String,
    val questions: List<QuizQuestion>
)

data class AnsweredQuestionRecord(
    val questionIndex: Int,
    val question: QuizQuestion,
    val selectedIndex: Int,
    val isCorrect: Boolean
)

@Composable
fun QuizCompleteAndReviewSection(
    profile: UserProfile,
    session: ActiveQuizSession,
    score: Int,
    mistakesCount: Int,
    answeredRecords: List<AnsweredQuestionRecord>,
    nextPack: QuizTopicPack?,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    isGeneratingAiQuiz: Boolean,
    stretchCompleted: Boolean = false,
    onOpenBreakExercise: () -> Unit = {},
    onStartNextPack: (QuizTopicPack) -> Unit,
    onGenerateNextAiQuiz: () -> Unit,
    onReviewMistakesInChat: () -> Unit,
    onBackToQuizzes: () -> Unit
) {
    val s = rememberBlokysStrings()
    PixelCard(containerColor = CloudWhite, borderColor = QuestGreen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SkyBottom,
                border = BorderStroke(2.dp, BlokysDeepBlue),
                modifier = Modifier.size(64.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_happy),
                    contentDescription = profile.companionName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(6.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.quizCompleteTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BlokysDeepBlue
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SkyBottom,
                    border = BorderStroke(1.dp, BlokysBlue)
                ) {
                    Text(
                        text = session.curriculumTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = BlokysDeepBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = s.quizScoredSummary(score, session.questions.size, session.topic),
            style = MaterialTheme.typography.titleMedium,
            color = BlokysNavyOutline
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = s.quizEarnedSummary(score * 10 + 10, score * 5 + 5),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = QuestGreen
        )
        Spacer(Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (stretchCompleted) QuestGreenBg else AcilYellow.copy(alpha = 0.25f),
            border = BorderStroke(1.5.dp, if (stretchCompleted) QuestGreen else QuizzOrange),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_break_exercise_card")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (stretchCompleted) Icons.Default.CheckCircle else Icons.Default.AccessibilityNew,
                        contentDescription = null,
                        tint = if (stretchCompleted) QuestGreen else QuizzOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.quizBreakStretchTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = BlokysNavyOutline
                    )
                }
                Text(
                    text = if (stretchCompleted) s.quizBreakStretchDone else s.quizBreakStretchPending,
                    style = MaterialTheme.typography.bodySmall,
                    color = BlokysNavyOutline
                )
                if (!stretchCompleted) {
                    ChunkyPixelButton(
                        text = s.quizBreakStretchStartBtn,
                        onClick = onOpenBreakExercise,
                        containerColor = QuizzOrange,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "quiz_break_exercise_button"
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (nextPack != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SkyBottom.copy(alpha = 0.65f),
                border = BorderStroke(1.5.dp, BlokysBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = s.quizUpNextLabel(nextPack.subject, nextPack.questions.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = BlokysDeepBlue
                    )
                    if (nextPack.learningObjective.isNotBlank()) {
                        Text(
                            text = nextPack.learningObjective,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            ChunkyPixelButton(
                text = s.quizNextButtonPrefix(nextPack.title),
                onClick = { onStartNextPack(nextPack) },
                containerColor = QuestGreen,
                modifier = Modifier.fillMaxWidth(),
                testTag = "quiz_next_pack_button"
            )
            Spacer(Modifier.height(8.dp))
        }

        if (isOnline && !isGuestOfflineMode) {
            val curriculumLabel = profile.curriculum?.takeIf { it.isNotBlank() } ?: profile.grade
            ChunkyPixelButton(
                text = if (isGeneratingAiQuiz) {
                    s.quizGeneratingAi
                } else {
                    s.quizAiNextButton(curriculumLabel)
                },
                onClick = onGenerateNextAiQuiz,
                enabled = !isGeneratingAiQuiz,
                containerColor = AcilYellow,
                contentColor = BlokysNavyOutline,
                modifier = Modifier.fillMaxWidth(),
                testTag = "quiz_ai_next_button"
            )
            Spacer(Modifier.height(8.dp))
        }

        if (mistakesCount > 0 && isOnline && !isGuestOfflineMode) {
            ChunkyPixelButton(
                text = s.quizAskMistakesButton(profile.companionName),
                onClick = onReviewMistakesInChat,
                containerColor = QuizzOrange,
                modifier = Modifier.fillMaxWidth(),
                testTag = "quiz_review_mistakes_button"
            )
            Spacer(Modifier.height(8.dp))
        }

        ChunkyPixelButton(
            text = s.quizBackToAllButton,
            onClick = onBackToQuizzes,
            containerColor = BlokysBlue,
            modifier = Modifier.fillMaxWidth(),
            testTag = "quiz_back_to_list_button"
        )
    }

    if (answeredRecords.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = CloudWhite)
            Text(
                text = s.questionExplanationsHeader(answeredRecords.size),
                style = MaterialTheme.typography.titleLarge,
                color = CloudWhite
            )
        }
        answeredRecords.forEach { record ->
            val borderCol = if (record.isCorrect) QuestGreen else ErrorRed
            val badgeBg = if (record.isCorrect) QuestGreenBg else ErrorRedBg
            val userChoice = record.question.options.getOrNull(record.selectedIndex) ?: "-"
            val rightChoice = record.question.options.getOrNull(record.question.correctIndex) ?: "-"

            PixelCard(
                containerColor = CloudWhite,
                borderColor = borderCol,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_explanation_item_${record.questionIndex}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.questionNumberLabel(record.questionIndex + 1),
                        style = MaterialTheme.typography.labelLarge,
                        color = BlokysDeepBlue
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg,
                        border = BorderStroke(1.dp, borderCol)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (record.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = if (record.isCorrect) s.correctBadge else s.needsReviewBadge,
                                tint = borderCol,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (record.isCorrect) s.correctBadge else s.needsReviewBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = borderCol
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = record.question.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = BlokysNavyOutline
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s.yourAnswerLabel(userChoice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (record.isCorrect) QuestGreen else ErrorRed
                )
                if (!record.isCorrect) {
                    Text(
                        text = s.correctAnswerLabel(rightChoice),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = QuestGreen
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = SkyBottom,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BlokysBlue.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = BlokysDeepBlue,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.explanationPrefix(record.question.explanation),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BlokysNavyOutline
                        )
                    }
                }
            }
        }
    }
}
