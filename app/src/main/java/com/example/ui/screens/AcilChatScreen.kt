package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import com.example.data.model.UserProfile
import com.example.ui.components.OnlineOfflineStatusBar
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
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import com.example.ui.viewmodel.ResourceState

@Composable
fun AcilChatScreen(
    profile: UserProfile,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    conversationsState: ResourceState<List<AiConversation>>,
    activeConversationId: String?,
    messagesState: ResourceState<List<AiMessage>>,
    streamingText: String?,
    isBusy: Boolean,
    aiError: String?,
    onBack: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onNewConversation: () -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onActionGenerateFlashcards: (topic: String, subject: String) -> Unit,
    onActionPracticeQuiz: (topic: String, subject: String) -> Unit,
    onActionFindVideos: (topic: String) -> Unit,
    onActionReviewMistakes: () -> Unit,
    onDismissError: () -> Unit
) {
    val s = rememberBlokysStrings()
    val canUseOnlineAi = isOnline && !isGuestOfflineMode
    var input by remember { mutableStateOf("") }
    var currentTopic by remember {
        mutableStateOf(profile.preferredSubjects.firstOrNull() ?: "Math")
    }
    val currentSubject = profile.preferredSubjects.firstOrNull() ?: "General"

    val conversations = (conversationsState as? ResourceState.Success)?.data.orEmpty()
    val messages = (messagesState as? ResourceState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText) {
        if (messages.isNotEmpty() || streamingText != null) {
            val idx = (messages.size + (if (streamingText != null) 1 else 0) - 1).coerceAtLeast(0)
            listState.animateScrollToItem(idx)
        }
    }

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = "${s.chatPrefix.uppercase()} ${profile.companionName.uppercase()}",
                    onBackClick = onBack,
                    trailingContent = {
                        IconButton(
                            onClick = onNewConversation,
                            modifier = Modifier.testTag("new_acil_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddComment,
                                contentDescription = s.newChatDesc,
                                tint = BlokysDeepBlue
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                ) {
                    if (!canUseOnlineAi) {
                        OnlineOfflineStatusBar(
                            isOnline = isOnline,
                            isGuestOfflineMode = isGuestOfflineMode
                        )
                        Spacer(Modifier.height(6.dp))
                        PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                            Text(
                                text = if (isGuestOfflineMode) {
                                    s.aiGuestBanner(profile.companionName)
                                } else {
                                    s.aiOfflineBanner(profile.companionName)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlokysNavyOutline
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }

                    if (conversations.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            conversations.take(8).forEach { conv ->
                                FilterChip(
                                    selected = conv.id == activeConversationId,
                                    onClick = { onSelectConversation(conv.id) },
                                    label = { Text(conv.title.take(22)) }
                                )
                            }
                        }
                    }

                    if (aiError != null) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = ErrorRedBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, ErrorRed),
                            onClick = onDismissError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("acil_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ErrorRed)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "$aiError ${s.tapToDismiss}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ErrorRed
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        if (messages.isEmpty() && streamingText == null) {
                            item {
                                PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = SkyBottom,
                                            border = BorderStroke(2.dp, BlokysDeepBlue),
                                            modifier = Modifier.size(60.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_mascot_acil),
                                                contentDescription = profile.companionName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(4.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = s.aiGreetingTitle(profile.username, profile.companionName),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = BlokysDeepBlue
                                            )
                                            Text(
                                                text = s.aiGreetingSubtitle(
                                                    profile.educationLevel,
                                                    profile.grade,
                                                    profile.preferredLanguage
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    AcilActionChipsRow(
                                        canUseOnlineAi = canUseOnlineAi,
                                        onExplain = {
                                            val prompt = if (s.isIndonesian) {
                                                "Jelaskan satu topik penting $currentSubject untuk ${profile.grade} secara sederhana beserta contohnya."
                                            } else {
                                                "Explain a key ${profile.grade} $currentSubject topic simply with an example."
                                            }
                                            onSendMessage(prompt, currentSubject)
                                        },
                                        onFlashcards = { onActionGenerateFlashcards(currentTopic, currentSubject) },
                                        onQuiz = { onActionPracticeQuiz(currentTopic, currentSubject) },
                                        onVideos = { onActionFindVideos(currentTopic) },
                                        onMistakes = onActionReviewMistakes
                                    )
                                }
                            }
                        }

                        items(messages, key = { it.id }) { msg ->
                            val isUser = msg.role == "user"
                            AcilMessageBubble(
                                isUser = isUser,
                                companionName = profile.companionName,
                                content = msg.content,
                                showActionChips = !isUser && msg.id == messages.lastOrNull()?.id && streamingText == null,
                                canUseOnlineAi = canUseOnlineAi,
                                onExplain = {
                                    val prompt = if (s.isIndonesian) {
                                        "Jelaskan '$currentTopic' lebih jelas langkah demi langkah untuk ${profile.grade}."
                                    } else {
                                        "Explain '$currentTopic' even more clearly step-by-step for ${profile.grade}."
                                    }
                                    onSendMessage(prompt, currentSubject)
                                },
                                onFlashcards = { onActionGenerateFlashcards(currentTopic, currentSubject) },
                                onQuiz = { onActionPracticeQuiz(currentTopic, currentSubject) },
                                onVideos = { onActionFindVideos(currentTopic) },
                                onMistakes = onActionReviewMistakes
                            )
                        }

                        if (streamingText != null) {
                            item {
                                AcilMessageBubble(
                                    isUser = false,
                                    companionName = profile.companionName,
                                    content = streamingText,
                                    showActionChips = false,
                                    canUseOnlineAi = canUseOnlineAi,
                                    onExplain = {},
                                    onFlashcards = {},
                                    onQuiz = {},
                                    onVideos = {},
                                    onMistakes = {}
                                )
                            }
                        } else if (isBusy) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CloudWhite,
                                    border = BorderStroke(2.dp, BlokysBlue)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SkyBottom,
                                            border = BorderStroke(1.5.dp, BlokysDeepBlue),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_mascot_thinking),
                                                contentDescription = s.thinkingText(profile.companionName),
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(4.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Text(s.thinkingText(profile.companionName), style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CloudWhite,
                        border = BorderStroke(2.5.dp, BlokysDeepBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it },
                                placeholder = {
                                    Text(
                                        if (canUseOnlineAi) s.askAnythingPlaceholder(profile.companionName)
                                        else s.reconnectToChatPlaceholder(profile.companionName)
                                    )
                                },
                                singleLine = true,
                                enabled = !isBusy && canUseOnlineAi,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("acil_chat_input")
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (input.isNotBlank() && !isBusy && canUseOnlineAi) {
                                        currentTopic = input.trim().take(50)
                                        onSendMessage(input, currentSubject)
                                        input = ""
                                    }
                                },
                                enabled = !isBusy && canUseOnlineAi,
                                modifier = Modifier.testTag("acil_chat_send")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = s.chatSendDesc,
                                    tint = if (canUseOnlineAi) BlokysDeepBlue else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AcilMessageBubble(
    isUser: Boolean,
    companionName: String,
    content: String,
    showActionChips: Boolean,
    canUseOnlineAi: Boolean,
    onExplain: () -> Unit,
    onFlashcards: () -> Unit,
    onQuiz: () -> Unit,
    onVideos: () -> Unit,
    onMistakes: () -> Unit
) {
    val s = rememberBlokysStrings()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isUser) AcilYellow.copy(alpha = 0.45f) else CloudWhite,
            border = BorderStroke(2.dp, if (isUser) BlokysNavyOutline else BlokysDeepBlue),
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (isUser) s.youLabel else "🐘 $companionName",
                    style = MaterialTheme.typography.labelMedium,
                    color = BlokysDeepBlue
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BlokysNavyOutline
                )
            }
        }
        if (showActionChips) {
            Spacer(Modifier.height(6.dp))
            AcilActionChipsRow(
                canUseOnlineAi = canUseOnlineAi,
                onExplain = onExplain,
                onFlashcards = onFlashcards,
                onQuiz = onQuiz,
                onVideos = onVideos,
                onMistakes = onMistakes
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AcilActionChipsRow(
    canUseOnlineAi: Boolean,
    onExplain: () -> Unit,
    onFlashcards: () -> Unit,
    onQuiz: () -> Unit,
    onVideos: () -> Unit,
    onMistakes: () -> Unit
) {
    val s = rememberBlokysStrings()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val chipColors = AssistChipDefaults.assistChipColors(
            containerColor = SkyBottom,
            labelColor = BlokysNavyOutline
        )
        AssistChip(onClick = onExplain, enabled = canUseOnlineAi, label = { Text(s.chipExplainTopic) }, colors = chipColors, modifier = Modifier.testTag("chip_explain_topic"))
        AssistChip(onClick = onFlashcards, enabled = canUseOnlineAi, label = { Text(s.chipGenerateFlashcards) }, colors = chipColors, modifier = Modifier.testTag("chip_generate_flashcards"))
        AssistChip(onClick = onQuiz, enabled = canUseOnlineAi, label = { Text(s.chipPracticeQuiz) }, colors = chipColors, modifier = Modifier.testTag("chip_practice_quiz"))
        AssistChip(onClick = onVideos, label = { Text(s.chipGuidedLessons) }, colors = chipColors, modifier = Modifier.testTag("chip_find_videos"))
        AssistChip(onClick = onMistakes, enabled = canUseOnlineAi, label = { Text(s.chipReviewMistakes) }, colors = chipColors, modifier = Modifier.testTag("chip_review_mistakes"))
    }
}
