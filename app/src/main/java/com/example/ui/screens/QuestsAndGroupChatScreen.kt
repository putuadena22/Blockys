package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ChatContentFilter
import com.example.data.model.GroupMessage
import com.example.data.model.QuestCatalog
import com.example.data.model.UserBlock
import com.example.data.model.UserProfile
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
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import com.example.ui.viewmodel.ResourceState

@Composable
fun QuestsAndGroupChatScreen(
    profile: UserProfile,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    todayIso: String,
    groupMessagesState: ResourceState<List<GroupMessage>>,
    blockedUsersState: ResourceState<List<UserBlock>>,
    groupModerationNotice: String? = null,
    hasQuizActivity: Boolean,
    hasFlashcardActivity: Boolean,
    hasAiChatActivity: Boolean,
    onBack: () -> Unit,
    onClaimQuest: (questId: String, coins: Int, xp: Int) -> Unit,
    onSendGroupMessage: (String) -> Unit,
    onBadWordRemoved: () -> Unit = {},
    onDismissModerationNotice: () -> Unit = {},
    onRemoveOwnMessage: (String) -> Unit,
    onReportMessage: (messageId: String, reason: String) -> Unit,
    onBlockUser: (userId: String, name: String) -> Unit,
    onUnblockUser: (userId: String) -> Unit
) {
    val s = rememberBlokysStrings()
    var selectedTab by remember { mutableIntStateOf(0) }

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = if (selectedTab == 0) s.questsHeader else s.chatGroupHeader,
                    onBackClick = onBack,
                    streakCount = profile.currentStreak,
                    coinsCount = profile.coins
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CloudWhite,
                    border = BorderStroke(2.dp, BlokysDeepBlue),
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = BlokysDeepBlue
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text(s.tabDailyQuests, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_daily_quests")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text(s.tabChatGroup, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_group_chat")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (selectedTab == 0) {
                    DailyQuestsTab(
                        profile = profile,
                        todayIso = todayIso,
                        hasQuizActivity = hasQuizActivity,
                        hasFlashcardActivity = hasFlashcardActivity,
                        hasAiChatActivity = hasAiChatActivity,
                        onClaimQuest = onClaimQuest
                    )
                } else {
                    CommunityGroupChatTab(
                        currentUserId = profile.userId,
                        isOnline = isOnline,
                        isGuestOfflineMode = isGuestOfflineMode,
                        groupMessagesState = groupMessagesState,
                        blockedUsersState = blockedUsersState,
                        moderationNotice = groupModerationNotice,
                        onDismissModerationNotice = onDismissModerationNotice,
                        onBadWordRemoved = onBadWordRemoved,
                        onSendMessage = onSendGroupMessage,
                        onRemoveOwnMessage = onRemoveOwnMessage,
                        onReportMessage = onReportMessage,
                        onBlockUser = onBlockUser,
                        onUnblockUser = onUnblockUser
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyQuestsTab(
    profile: UserProfile,
    todayIso: String,
    hasQuizActivity: Boolean,
    hasFlashcardActivity: Boolean,
    hasAiChatActivity: Boolean,
    onClaimQuest: (questId: String, coins: Int, xp: Int) -> Unit
) {
    val s = rememberBlokysStrings()
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(QuestCatalog.dailyQuests, key = { it.id }) { quest ->
            val claimKey = "$todayIso:${quest.id}"
            val claimed = claimKey in profile.claimedQuests
            val completed = when (quest.id) {
                "daily_quiz" -> hasQuizActivity
                "daily_flashcard" -> hasFlashcardActivity
                "daily_acil" -> hasAiChatActivity
                "daily_walkthrough" -> profile.lastStreakDate == todayIso || profile.dailyPoints > 0
                else -> false
            }

            PixelCard(
                containerColor = if (claimed) QuestGreenBg else CloudWhite,
                borderColor = if (claimed) QuestGreen else BlokysBlue
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = quest.iconEmoji, fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quest.localizedTitle(s.isIndonesian),
                            style = MaterialTheme.typography.titleMedium,
                            color = BlokysNavyOutline
                        )
                        Text(
                            text = quest.localizedDescription(s.isIndonesian),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "+${quest.rewardCoins} ${s.coinsUnit}  •  +${quest.rewardXp} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = BlokysDeepBlue
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    when {
                        claimed -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = s.claimedLabel, tint = QuestGreen)
                                Spacer(Modifier.width(4.dp))
                                Text(s.claimedLabel, style = MaterialTheme.typography.labelLarge, color = QuestGreen)
                            }
                        }
                        completed -> {
                            ChunkyPixelButton(
                                text = s.claimButton,
                                onClick = { onClaimQuest(quest.id, quest.rewardCoins, quest.rewardXp) },
                                containerColor = QuestGreen,
                                testTag = "claim_quest_${quest.id}"
                            )
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyBottom,
                                border = BorderStroke(1.5.dp, BlokysBlue)
                            ) {
                                Text(
                                    text = s.inProgressLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BlokysDeepBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun CommunityGroupChatTab(
    currentUserId: String,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    groupMessagesState: ResourceState<List<GroupMessage>>,
    blockedUsersState: ResourceState<List<UserBlock>>,
    moderationNotice: String?,
    onDismissModerationNotice: () -> Unit,
    onBadWordRemoved: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRemoveOwnMessage: (String) -> Unit,
    onReportMessage: (messageId: String, reason: String) -> Unit,
    onBlockUser: (userId: String, name: String) -> Unit,
    onUnblockUser: (userId: String) -> Unit
) {
    val s = rememberBlokysStrings()
    val canChatOnline = isOnline && !isGuestOfflineMode
    var messageInput by remember { mutableStateOf("") }
    var reportTarget by remember { mutableStateOf<GroupMessage?>(null) }
    var showBlockedDialog by remember { mutableStateOf(false) }

    val blockedList = (blockedUsersState as? ResourceState.Success)?.data.orEmpty()
    val blockedIds = remember(blockedList) { blockedList.map { it.blockedUserId }.toSet() }
    val rawMessages = (groupMessagesState as? ResourceState.Success)?.data.orEmpty()
    val visibleMessages = remember(rawMessages, blockedIds) {
        rawMessages.filter {
            !it.removed &&
                it.userId !in blockedIds &&
                !ChatContentFilter.containsInappropriateLanguage(it.content)
        }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) {
            listState.animateScrollToItem(visibleMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        if (blockedList.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showBlockedDialog = true }) {
                    Text(s.blockedUsersBtn(blockedList.size), color = BlokysDeepBlue)
                }
            }
        }

        if (!canChatOnline) {
            PixelCard(containerColor = CloudWhite, borderColor = BlokysDeepBlue) {
                Text(
                    text = if (isGuestOfflineMode) s.chatGuestBanner else s.chatOfflineBanner,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BlokysNavyOutline
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        if (groupMessagesState is ResourceState.Error) {
            PixelCard(containerColor = CloudWhite, borderColor = MaterialTheme.colorScheme.error) {
                Text(
                    text = groupMessagesState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (visibleMessages.isEmpty()) {
                PixelCard(
                    containerColor = CloudWhite,
                    borderColor = BlokysBlue,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = null,
                            tint = BlokysBlue,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = s.chatEmptyState,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = BlokysNavyOutline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visibleMessages, key = { it.id }) { msg ->
                        GroupMessageBubble(
                            message = msg,
                            isMine = msg.userId == currentUserId,
                            onDeleteOwn = { onRemoveOwnMessage(msg.id) },
                            onReport = { reportTarget = msg },
                            onBlock = { onBlockUser(msg.userId, msg.senderName) }
                        )
                    }
                }
            }
        }

        if (!moderationNotice.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Surface(
                color = ErrorRedBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, ErrorRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_moderation_notice")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = moderationNotice,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ErrorRed,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismissModerationNotice) {
                        Text(s.chatModerationDismiss, color = ErrorRed)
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
            val submitMessage = {
                if (messageInput.isNotBlank() && canChatOnline) {
                    val toSend = messageInput
                    messageInput = ""
                    onSendMessage(toSend)
                }
            }
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { rawValue ->
                        val clipped = rawValue.take(500)
                        val (sanitized, didRemove) = ChatContentFilter.sanitizeLiveInput(clipped)
                        messageInput = sanitized
                        if (didRemove) {
                            onBadWordRemoved()
                        }
                    },
                    placeholder = {
                        Text(
                            if (canChatOnline) s.chatInputPlaceholderOnline
                            else s.chatInputPlaceholderOffline
                        )
                    },
                    singleLine = true,
                    enabled = canChatOnline,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitMessage() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("group_chat_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = submitMessage,
                    enabled = canChatOnline,
                    modifier = Modifier.testTag("group_chat_send")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = s.chatSendDesc,
                        tint = if (canChatOnline) BlokysDeepBlue else TextSecondary
                    )
                }
            }
        }
    }

    if (reportTarget != null) {
        val reasons = s.reportReasons
        var reason by remember(reasons) { mutableStateOf(reasons.first()) }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text(s.reportMessageTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(s.reportMessagePrompt(reportTarget?.senderName.orEmpty()))
                    reasons.forEach { option ->
                        Surface(
                            onClick = { reason = option },
                            shape = RoundedCornerShape(10.dp),
                            color = if (reason == option) SkyBottom else CloudWhite,
                            border = BorderStroke(1.5.dp, if (reason == option) BlokysDeepBlue else BlokysBlue.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                ChunkyPixelButton(
                    text = s.submitReportButton,
                    onClick = {
                        reportTarget?.let { onReportMessage(it.id, reason) }
                        reportTarget = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) { Text(s.cancel) }
            }
        )
    }

    if (showBlockedDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedDialog = false },
            title = { Text(s.blockedMembersTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    blockedList.forEach { b ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(b.blockedName, style = MaterialTheme.typography.bodyLarge)
                            TextButton(onClick = { onUnblockUser(b.blockedUserId) }) {
                                Text(s.unblockButton)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBlockedDialog = false }) { Text(s.close) }
            }
        )
    }
}

@Composable
private fun GroupMessageBubble(
    message: GroupMessage,
    isMine: Boolean,
    onDeleteOwn: () -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit
) {
    val s = rememberBlokysStrings()
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isMine) AcilYellow.copy(alpha = 0.45f) else CloudWhite,
            border = BorderStroke(2.dp, if (isMine) BlokysNavyOutline else BlokysBlue),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${message.senderName} • ${message.educationLevel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BlokysDeepBlue
                    )
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = s.messageOptionsDesc,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            if (isMine) {
                                DropdownMenuItem(
                                    text = { Text(s.deleteMessageMenu) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteOwn()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text(s.reportMessageMenu) },
                                    leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onReport()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(s.blockUserMenu) },
                                    leadingIcon = { Icon(Icons.Default.Block, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onBlock()
                                    }
                                )
                            }
                        }
                    }
                }
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BlokysNavyOutline
                )
            }
        }
    }
}
