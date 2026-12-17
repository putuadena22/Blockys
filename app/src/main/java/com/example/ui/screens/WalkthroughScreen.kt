package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BlokysCurriculum
import com.example.data.model.UserProfile
import com.example.data.model.WalkthroughLesson
import com.example.ui.components.ChunkyPixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PuffyCloudHeader
import com.example.ui.components.SkyGradientBackground
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WalkthroughTeal
import com.example.ui.theme.rememberBlokysStrings

@Composable
fun WalkthroughScreen(
    profile: UserProfile,
    isOnline: Boolean,
    focusTopic: String?,
    onBack: () -> Unit,
    onClearFocus: () -> Unit,
    onCompleteLesson: (String) -> Unit
) {
    val s = rememberBlokysStrings()
    val context = LocalContext.current
    val lessons = remember(profile.educationLevel) {
        BlokysCurriculum.walkthroughsFor(profile.levelEnum())
    }
    var activeLesson by remember { mutableStateOf<WalkthroughLesson?>(null) }
    var stepIndex by remember(activeLesson) { mutableIntStateOf(0) }

    fun openSafeVideoSearch(query: String) {
        val encoded = Uri.encode("$query ${profile.grade} educational")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded"))
        runCatching { context.startActivity(intent) }
    }

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = s.walkthroughHeader,
                    onBackClick = {
                        if (activeLesson != null) activeLesson = null
                        else {
                            onClearFocus()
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
                    val lesson = activeLesson
                    if (lesson == null) {
                        if (!focusTopic.isNullOrBlank()) {
                            PixelCard(containerColor = CloudWhite, borderColor = WalkthroughTeal) {
                                Text(
                                    text = s.topicFromCompanion(profile.companionName, focusTopic),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BlokysDeepBlue
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = s.walkthroughSearchHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(Modifier.height(10.dp))
                                ChunkyPixelButton(
                                    text = if (isOnline) s.searchEduVideosOnline else s.searchEduVideosOffline,
                                    onClick = { openSafeVideoSearch(focusTopic) },
                                    enabled = isOnline,
                                    containerColor = WalkthroughTeal,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "search_topic_videos_button"
                                )
                            }
                        }

                        var selectedSubject by remember { mutableStateOf("All") }
                        val availableSubjects = remember(lessons) {
                            listOf("All") + lessons.map { it.subject }.distinct()
                        }
                        val filteredLessons = remember(lessons, selectedSubject) {
                            if (selectedSubject == "All") lessons else lessons.filter { it.subject == selectedSubject }
                        }

                        Text(
                            text = s.guidedLessonsHeading(profile.educationLevel, profile.grade),
                            style = MaterialTheme.typography.titleLarge,
                            color = CloudWhite
                        )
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
                                    modifier = Modifier.testTag("walkthrough_filter_$subj")
                                )
                            }
                        }

                        filteredLessons.forEach { item ->
                            PixelCard(
                                containerColor = CloudWhite,
                                borderColor = WalkthroughTeal,
                                onClick = { activeLesson = item },
                                modifier = Modifier.fillMaxWidth().testTag("walkthrough_${item.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Explore, contentDescription = null, tint = WalkthroughTeal)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = BlokysNavyOutline)
                                        Text(s.guidedStepsCount(item.subject, item.steps.size), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                    ChunkyPixelButton(
                                        text = s.open,
                                        onClick = { activeLesson = item },
                                        containerColor = WalkthroughTeal
                                    )
                                }
                            }
                        }
                    } else {
                        val step = lesson.steps[stepIndex]
                        PixelCard(containerColor = CloudWhite, borderColor = WalkthroughTeal) {
                            Text(
                                text = "${lesson.title} • ${stepIndex + 1}/${lesson.steps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = WalkthroughTeal
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(step.title, style = MaterialTheme.typography.headlineMedium, color = BlokysDeepBlue)
                            Spacer(Modifier.height(8.dp))
                            Text(step.body, style = MaterialTheme.typography.bodyLarge, color = BlokysNavyOutline)
                            Spacer(Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AcilYellow.copy(alpha = 0.3f),
                                border = BorderStroke(1.5.dp, BlokysNavyOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TipsAndUpdates, contentDescription = null, tint = BlokysNavyOutline)
                                    Spacer(Modifier.width(8.dp))
                                    Text(step.tip, style = MaterialTheme.typography.bodyMedium, color = BlokysNavyOutline)
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { openSafeVideoSearch(lesson.videoSearchQuery) },
                                enabled = isOnline,
                                border = BorderStroke(2.dp, BlokysBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = BlokysDeepBlue)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isOnline) s.watchRelatedVideosOnline else s.watchRelatedVideosOffline,
                                    color = if (isOnline) BlokysDeepBlue else TextSecondary
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (stepIndex > 0) {
                                    ChunkyPixelButton(
                                        text = s.previousButton,
                                        onClick = { stepIndex-- },
                                        containerColor = SkyBottom,
                                        contentColor = BlokysNavyOutline,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                ChunkyPixelButton(
                                    text = if (stepIndex == lesson.steps.lastIndex) s.finishLessonButton else s.nextStepButton,
                                    onClick = {
                                        if (stepIndex == lesson.steps.lastIndex) {
                                            onCompleteLesson(lesson.title)
                                            activeLesson = null
                                        } else {
                                            stepIndex++
                                        }
                                    },
                                    containerColor = QuestGreen,
                                    modifier = Modifier.weight(1f),
                                    testTag = "walkthrough_next_button"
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
