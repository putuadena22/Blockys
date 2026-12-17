package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.BodyExerciseType
import com.example.data.model.BlokysCurriculum
import com.example.data.model.CurriculumTrack
import com.example.data.model.QuizAttempt
import com.example.data.model.UserProfile
import com.example.ui.components.BodyExerciseCameraModal
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PuffyCloudHeader
import com.example.ui.components.SkyGradientBackground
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
import com.example.ui.viewmodel.AiGeneratedQuizSession
import com.example.ui.viewmodel.ResourceState

@Composable
fun QuizzScreen(
    profile: UserProfile,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    aiQuizSession: AiGeneratedQuizSession?,
    isGeneratingAiQuiz: Boolean = false,
    attemptsState: ResourceState<List<QuizAttempt>>,
    onBack: () -> Unit,
    onClearAiQuiz: () -> Unit,
    onGenerateNextAiQuiz: (previousTopic: String, preferredSubject: String) -> Unit = { _, _ -> },
    onSubmitQuiz: (subject: String, topic: String, score: Int, total: Int, incorrect: List<String>) -> Unit,
    onBodyExerciseCompleted: () -> Unit = {},
    onReviewMistakesInChat: () -> Unit
) {
    val s = rememberBlokysStrings()
    val packs = remember(
        profile.educationLevel,
        profile.curriculum,
        profile.grade,
        profile.preferredSubjects
    ) {
        BlokysCurriculum.quizzesFor(
            level = profile.levelEnum(),
            curriculum = profile.curriculum,
            grade = profile.grade,
            preferredSubjects = profile.preferredSubjects
        )
    }

    var activeSession by remember {
        mutableStateOf<ActiveQuizSession?>(
            aiQuizSession?.let {
                ActiveQuizSession(
                    packId = null,
                    subject = it.subject,
                    topic = it.topic,
                    curriculumTag = it.curriculumTag,
                    learningObjective = s.quizObjectiveAi(profile.curriculum?.ifBlank { profile.grade } ?: profile.grade),
                    questions = it.questions
                )
            }
        )
    }

    LaunchedEffect(aiQuizSession) {
        if (aiQuizSession != null) {
            activeSession = ActiveQuizSession(
                packId = null,
                subject = aiQuizSession.subject,
                topic = aiQuizSession.topic,
                curriculumTag = aiQuizSession.curriculumTag,
                learningObjective = s.quizObjectiveAi(profile.curriculum?.ifBlank { profile.grade } ?: profile.grade),
                questions = aiQuizSession.questions
            )
        }
    }

    val completedPackIds = remember { mutableStateListOf<String>() }

    BackHandler(enabled = activeSession != null) {
        activeSession = null
        onClearAiQuiz()
    }

    val sessionKey = activeSession?.sessionId
    var qIndex by remember(sessionKey) { mutableIntStateOf(0) }
    var selectedOption by remember(sessionKey, qIndex) { mutableIntStateOf(-1) }
    var answered by remember(sessionKey, qIndex) { mutableStateOf(false) }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    val mistakes = remember(sessionKey) { mutableStateListOf<String>() }
    val answeredRecords = remember(sessionKey) { mutableStateListOf<AnsweredQuestionRecord>() }
    var finished by remember(sessionKey) { mutableStateOf(false) }
    var stretchCompleted by remember(sessionKey) { mutableStateOf(false) }
    var showBreakExerciseModal by remember(sessionKey) { mutableStateOf(false) }
    var pendingContinueAction by remember(sessionKey) { mutableStateOf<(() -> Unit)?>(null) }

    val scrollState = rememberScrollState()
    LaunchedEffect(sessionKey, finished) {
        scrollState.scrollTo(0)
    }

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = s.quizzHeader,
                    onBackClick = {
                        if (activeSession != null) {
                            activeSession = null
                            onClearAiQuiz()
                        } else {
                            onBack()
                        }
                    },
                    streakCount = profile.currentStreak,
                    coinsCount = profile.coins
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val session = activeSession
                    if (session == null) {
                        var selectedSubject by remember { mutableStateOf("All") }
                        val availableSubjects = remember(packs) {
                            listOf("All") + packs.map { it.subject }.distinct()
                        }
                        val filteredPacks = remember(packs, selectedSubject) {
                            if (selectedSubject == "All") packs else packs.filter { it.subject == selectedSubject }
                        }

                        val track = CurriculumTrack.fromRaw(profile.curriculum)
                        val curriculumTitle = profile.curriculum?.takeIf { it.isNotBlank() }
                            ?: track.displayName
                        val faseSuffix = if (track == CurriculumTrack.KURIKULUM_MERDEKA) {
                            " • ${CurriculumTrack.faseLabel(profile.levelEnum(), profile.grade)}"
                        } else {
                            ""
                        }

                        PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, tint = BlokysDeepBlue)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$curriculumTitle$faseSuffix",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BlokysDeepBlue
                                    )
                                    Text(
                                        text = s.quizHeaderSubtitle(profile.educationLevel, profile.grade),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableSubjects.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(if (subj == "All") s.allFilter else subj) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcilYellow,
                                        selectedLabelColor = BlokysNavyOutline,
                                        containerColor = CloudWhite,
                                        labelColor = BlokysDeepBlue
                                    ),
                                    modifier = Modifier.testTag("quiz_filter_$subj")
                                )
                            }
                        }

                        filteredPacks.forEach { pack ->
                            val startPack = {
                                onClearAiQuiz()
                                activeSession = ActiveQuizSession(
                                    packId = pack.id,
                                    subject = pack.subject,
                                    topic = pack.title,
                                    curriculumTag = pack.curriculumTag,
                                    learningObjective = pack.learningObjective,
                                    questions = pack.questions
                                )
                            }
                            PixelCard(
                                containerColor = CloudWhite,
                                borderColor = QuizzOrange,
                                onClick = startPack,
                                modifier = Modifier.fillMaxWidth().testTag("quiz_pack_${pack.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, tint = QuizzOrange)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pack.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = BlokysNavyOutline
                                        )
                                        Text(
                                            text = s.quizQuestionsCount(pack.subject, pack.questions.size, pack.curriculumTag),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BlokysDeepBlue
                                        )
                                        if (pack.learningObjective.isNotBlank()) {
                                            Text(
                                                text = pack.learningObjective,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    ChunkyPixelButton(
                                        text = if (pack.id in completedPackIds) s.replay else s.start,
                                        onClick = startPack,
                                        containerColor = if (pack.id in completedPackIds) BlokysBlue else QuizzOrange
                                    )
                                }
                            }
                        }

                        val attempts = (attemptsState as? ResourceState.Success)?.data.orEmpty()
                        if (attempts.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(s.recentQuizAttempts, style = MaterialTheme.typography.titleLarge, color = CloudWhite)
                            attempts.take(5).forEach { attempt ->
                                PixelCard(containerColor = CloudWhite, borderColor = BlokysBlue) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(attempt.topic, style = MaterialTheme.typography.titleMedium, color = BlokysNavyOutline)
                                            Text(attempt.subject, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                        }
                                        Text(
                                            text = "${attempt.score}/${attempt.totalQuestions}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = BlokysDeepBlue
                                        )
                                    }
                                }
                            }
                        }
                    } else if (finished) {
                        val nextPack = remember(packs, session.sessionId, completedPackIds.size) {
                            packs.firstOrNull { it.id != session.packId && it.id !in completedPackIds }
                                ?: packs.firstOrNull { it.id != session.packId }
                                ?: packs.firstOrNull()
                        }

                        val startNextPackAction = { upcoming: com.example.data.model.QuizTopicPack ->
                            onClearAiQuiz()
                            activeSession = ActiveQuizSession(
                                packId = upcoming.id,
                                subject = upcoming.subject,
                                topic = upcoming.title,
                                curriculumTag = upcoming.curriculumTag,
                                learningObjective = upcoming.learningObjective,
                                questions = upcoming.questions
                            )
                        }

                        QuizCompleteAndReviewSection(
                            profile = profile,
                            session = session,
                            score = score,
                            mistakesCount = mistakes.size,
                            answeredRecords = answeredRecords.toList(),
                            nextPack = nextPack,
                            isOnline = isOnline,
                            isGuestOfflineMode = isGuestOfflineMode,
                            isGeneratingAiQuiz = isGeneratingAiQuiz,
                            stretchCompleted = stretchCompleted,
                            onOpenBreakExercise = {
                                pendingContinueAction = null
                                showBreakExerciseModal = true
                            },
                            onStartNextPack = { upcoming ->
                                if (stretchCompleted) {
                                    startNextPackAction(upcoming)
                                } else {
                                    pendingContinueAction = { startNextPackAction(upcoming) }
                                    showBreakExerciseModal = true
                                }
                            },
                            onGenerateNextAiQuiz = {
                                val nextAiAction = { onGenerateNextAiQuiz(session.topic, session.subject) }
                                if (stretchCompleted) {
                                    nextAiAction()
                                } else {
                                    pendingContinueAction = nextAiAction
                                    showBreakExerciseModal = true
                                }
                            },
                            onReviewMistakesInChat = {
                                activeSession = null
                                onClearAiQuiz()
                                onReviewMistakesInChat()
                            },
                            onBackToQuizzes = {
                                activeSession = null
                                onClearAiQuiz()
                            }
                        )

                        if (showBreakExerciseModal) {
                            BodyExerciseCameraModal(
                                exercises = listOf(
                                    BodyExerciseType.HANDS_UP,
                                    BodyExerciseType.T_POSE_WINGS
                                ),
                                allowClose = true,
                                onDismiss = {
                                    showBreakExerciseModal = false
                                    pendingContinueAction = null
                                },
                                onExerciseCompleted = {
                                    stretchCompleted = true
                                    showBreakExerciseModal = false
                                    onBodyExerciseCompleted()
                                    val continueAction = pendingContinueAction
                                    pendingContinueAction = null
                                    continueAction?.invoke()
                                }
                            )
                        }
                    } else {
                        val questions = session.questions
                        val currentQ = questions[qIndex]
                        LinearProgressIndicator(
                            progress = { (qIndex + 1).toFloat() / questions.size },
                            color = AcilYellow,
                            trackColor = CloudWhite.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = s.questionProgress(session.subject, qIndex + 1, questions.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = QuizzOrange
                                )
                                Text(
                                    text = session.curriculumTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BlokysDeepBlue
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = currentQ.question,
                                style = MaterialTheme.typography.titleLarge,
                                color = BlokysNavyOutline
                            )
                            Spacer(Modifier.height(14.dp))

                            currentQ.options.forEachIndexed { idx, option ->
                                val isCorrectOpt = idx == currentQ.correctIndex
                                val isSelected = idx == selectedOption
                                val bg = when {
                                    !answered && isSelected -> SkyBottom
                                    answered && isCorrectOpt -> QuestGreenBg
                                    answered && isSelected && !isCorrectOpt -> ErrorRedBg
                                    else -> CloudWhite
                                }
                                val border = when {
                                    answered && isCorrectOpt -> QuestGreen
                                    answered && isSelected && !isCorrectOpt -> ErrorRed
                                    isSelected -> BlokysDeepBlue
                                    else -> BlokysBlue.copy(alpha = 0.45f)
                                }
                                Surface(
                                    onClick = {
                                        if (!answered) {
                                            selectedOption = idx
                                            answered = true
                                            val isRight = idx == currentQ.correctIndex
                                            if (isRight) {
                                                score++
                                            } else {
                                                mistakes.add("${currentQ.question} | Correct: ${currentQ.options[currentQ.correctIndex]} | Yours: $option")
                                            }
                                            if (answeredRecords.none { it.questionIndex == qIndex }) {
                                                answeredRecords.add(
                                                    AnsweredQuestionRecord(
                                                        questionIndex = qIndex,
                                                        question = currentQ,
                                                        selectedIndex = idx,
                                                        isCorrect = isRight
                                                    )
                                                )
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg,
                                    border = BorderStroke(2.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .testTag("quiz_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = BlokysNavyOutline,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answered && isCorrectOpt) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = s.correctBadge, tint = QuestGreen)
                                        }
                                    }
                                }
                            }

                            if (answered) {
                                val wasCorrect = selectedOption == currentQ.correctIndex
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = if (wasCorrect) QuestGreenBg else SkyBottom,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (wasCorrect) QuestGreen else BlokysBlue
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_immediate_explanation")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = if (wasCorrect) QuestGreen else BlokysDeepBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (wasCorrect) {
                                                    s.correctWhy
                                                } else {
                                                    s.correctAnswerPrefix(currentQ.options.getOrNull(currentQ.correctIndex).orEmpty())
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (wasCorrect) QuestGreen else BlokysDeepBlue
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = currentQ.explanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BlokysNavyOutline
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                ChunkyPixelButton(
                                    text = if (qIndex == questions.lastIndex) s.seeScoreExplanationsButton else s.nextQuestionButton,
                                    onClick = {
                                        if (qIndex == questions.lastIndex) {
                                            session.packId?.let { id ->
                                                if (id !in completedPackIds) completedPackIds.add(id)
                                            }
                                            onSubmitQuiz(session.subject, session.topic, score, questions.size, mistakes.toList())
                                            finished = true
                                        } else {
                                            qIndex++
                                        }
                                    },
                                    containerColor = QuestGreen,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "quiz_next_button"
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}
