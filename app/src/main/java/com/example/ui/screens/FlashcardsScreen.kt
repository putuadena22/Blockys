package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BlokysCurriculum
import com.example.data.model.FlashcardDeck
import com.example.data.model.SUBJECT_OPTIONS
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
import com.example.ui.theme.FlashcardPurple
import com.example.ui.theme.FlashcardPurpleBg
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import com.example.ui.viewmodel.ResourceState

@Composable
fun FlashcardsScreen(
    profile: UserProfile,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    decksState: ResourceState<List<FlashcardDeck>>,
    pendingDeckId: String?,
    isGeneratingDeck: Boolean,
    onBack: () -> Unit,
    onClearPendingDeck: () -> Unit,
    onUpdateMastery: (deckId: String, masteredCount: Int) -> Unit,
    onGenerateDeckWithAi: (topic: String, subject: String) -> Unit,
    onAddStarterDeck: (subject: String, title: String, cards: List<String>) -> Unit = { _, _, _ -> }
) {
    val s = rememberBlokysStrings()
    val decks = (decksState as? ResourceState.Success)?.data.orEmpty()
    var activeDeck by remember { mutableStateOf<FlashcardDeck?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pendingDeckId, decks) {
        if (pendingDeckId != null) {
            val found = decks.firstOrNull { it.id == pendingDeckId }
            if (found != null) {
                activeDeck = found
                onClearPendingDeck()
            }
        }
    }

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = s.flashcardsHeader,
                    onBackClick = {
                        if (activeDeck != null) activeDeck = null else onBack()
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val currentDeck = activeDeck
                    if (currentDeck == null) {
                        val canUseAi = isOnline && !isGuestOfflineMode
                        ChunkyPixelButton(
                            text = when {
                                isGeneratingDeck -> s.generatingDeckWith(profile.companionName)
                                !canUseAi -> s.aiDeckOnlineOnly
                                else -> s.aiGenerateDeckButton
                            },
                            onClick = { showCreateDialog = true },
                            enabled = !isGeneratingDeck && canUseAi,
                            containerColor = FlashcardPurple,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ai_generate_deck_button"
                        )

                        if (decks.isEmpty()) {
                            PixelCard(containerColor = CloudWhite, borderColor = FlashcardPurple) {
                                Text(
                                    text = s.noDecksYet(profile.companionName),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            decks.forEach { deck ->
                                val progress = if (deck.totalCards > 0) {
                                    (deck.masteredCards.toFloat() / deck.totalCards).coerceIn(0f, 1f)
                                } else 0f
                                PixelCard(
                                    containerColor = CloudWhite,
                                    borderColor = FlashcardPurple,
                                    onClick = { activeDeck = deck },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Style, contentDescription = null, tint = FlashcardPurple)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(deck.deckName, style = MaterialTheme.typography.titleMedium, color = BlokysNavyOutline)
                                            Text(
                                                text = s.masteredProgress(deck.subject, deck.masteredCards, deck.totalCards),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = FlashcardPurple,
                                        trackColor = FlashcardPurpleBg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                        val starterOptions = remember(profile.educationLevel, decks) {
                            val existingTitles = decks.map { it.deckName.lowercase() }.toSet()
                            BlokysCurriculum.starterDecksFor(profile.levelEnum())
                                .filter { (_, title, _) -> title.lowercase() !in existingTitles }
                        }
                        if (starterOptions.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.addSubjectDecks(profile.educationLevel),
                                style = MaterialTheme.typography.titleMedium,
                                color = CloudWhite
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                starterOptions.forEach { (subj, title, cards) ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onAddStarterDeck(subj, title, cards) },
                                        leadingIcon = {
                                            Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                                        },
                                        label = { Text("$subj: $title") }
                                    )
                                }
                            }
                        }
                    } else {
                        val cards = remember(currentDeck) { currentDeck.parsedCards() }
                        var cardIdx by remember(currentDeck.id) { mutableIntStateOf(0) }
                        var flipped by remember(currentDeck.id, cardIdx) { mutableStateOf(false) }
                        var masteredCount by remember(currentDeck.id) { mutableIntStateOf(currentDeck.masteredCards.toInt()) }

                        if (cards.isNotEmpty()) {
                            val card = cards[cardIdx]
                            Text(
                                text = "${currentDeck.deckName} (${cardIdx + 1}/${cards.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = CloudWhite
                            )
                            PixelCard(
                                containerColor = if (flipped) FlashcardPurpleBg else CloudWhite,
                                borderColor = FlashcardPurple,
                                onClick = { flipped = !flipped },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .testTag("flashcard_flip_surface")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Flip, contentDescription = null, tint = FlashcardPurple)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (flipped) s.cardAnswerSide else s.cardQuestionSide,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = FlashcardPurple
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = if (flipped) card.back else card.front,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = BlokysNavyOutline,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = s.tapCardToFlip,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ChunkyPixelButton(
                                    text = s.stillLearningButton,
                                    onClick = {
                                        if (cardIdx < cards.lastIndex) cardIdx++
                                        else {
                                            onUpdateMastery(currentDeck.id, masteredCount)
                                            activeDeck = null
                                        }
                                    },
                                    containerColor = AcilYellow,
                                    contentColor = BlokysNavyOutline,
                                    modifier = Modifier.weight(1f)
                                )
                                ChunkyPixelButton(
                                    text = s.gotItButton,
                                    onClick = {
                                        val nextMastered = (masteredCount + 1).coerceAtMost(cards.size)
                                        masteredCount = nextMastered
                                        if (cardIdx < cards.lastIndex) {
                                            cardIdx++
                                        } else {
                                            onUpdateMastery(currentDeck.id, nextMastered)
                                            activeDeck = null
                                        }
                                    },
                                    containerColor = QuestGreen,
                                    modifier = Modifier.weight(1f),
                                    testTag = "flashcard_got_it_button"
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }

    if (showCreateDialog) {
        var topic by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(profile.preferredSubjects.firstOrNull() ?: "Math") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = FlashcardPurple)
                    Spacer(Modifier.width(8.dp))
                    Text(s.generateFlashcardsTitle)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SUBJECT_OPTIONS.forEach { option ->
                            FilterChip(
                                selected = subject == option,
                                onClick = { subject = option },
                                label = { Text(option) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { if (it.length <= 40) subject = it },
                        label = { Text(s.subjectFieldLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { if (it.length <= 60) topic = it },
                        label = { Text(s.topicFieldLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                ChunkyPixelButton(
                    text = s.generateButton,
                    onClick = {
                        if (topic.isNotBlank()) {
                            onGenerateDeckWithAi(topic.trim(), subject.trim().ifBlank { "General" })
                            showCreateDialog = false
                        }
                    },
                    containerColor = FlashcardPurple
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(s.cancel) }
            }
        )
    }
}
