package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ACTIVE_LIMIT_SECONDS
import com.example.data.model.UserProfile
import com.example.ui.components.AcilMascotAvatar
import com.example.ui.components.OnlineOfflineStatusBar
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelGearButton
import com.example.ui.components.PuffyCloudHeader
import com.example.ui.components.ShareAppQrDialog
import com.example.ui.components.SkyGradientBackground
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.FlashcardPurple
import com.example.ui.theme.FlashcardPurpleBg
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.QuestGreenBg
import com.example.ui.theme.QuizzOrange
import com.example.ui.theme.QuizzOrangeBg
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RewardGoldBg
import com.example.ui.theme.ShopPink
import com.example.ui.theme.ShopPinkBg
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WalkthroughTeal
import com.example.ui.theme.WalkthroughTealBg
import com.example.ui.theme.rememberBlokysStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    activeUsageSeconds: Int,
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    onConnectGoogleAccount: (() -> Unit)? = null,
    onOpenQuests: () -> Unit,
    onOpenQuizz: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenWalkthrough: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenReward: () -> Unit,
    onOpenAcilChat: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val copy = rememberBlokysStrings()
    var showShareQrDialog by remember { mutableStateOf(false) }
    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = "BLOKYS",
                    streakCount = profile.currentStreak,
                    coinsCount = profile.coins
                )
            },
            bottomBar = {
                HomeBottomBar(
                    companionName = profile.companionName,
                    chatPrefix = copy.chatPrefix,
                    profileDesc = copy.profileButtonDesc,
                    onOpenSettings = onOpenSettings,
                    onOpenAcilChat = onOpenAcilChat,
                    onOpenProfile = onOpenProfile
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OnlineOfflineStatusBar(
                        isOnline = isOnline,
                        isGuestOfflineMode = isGuestOfflineMode,
                        onConnectGoogle = onConnectGoogleAccount
                    )
                    // Hero Mascot & Student Card
                    PixelCard(
                        containerColor = CloudWhite,
                        borderColor = BlokysDeepBlue
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AcilMascotAvatar(
                                equippedClothesId = profile.equippedClothes,
                                equippedAccessoryIds = profile.equippedAccessories,
                                size = 96.dp
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${copy.hiPrefix}, ${profile.username}!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BlokysDeepBlue
                                )
                                Text(
                                    text = "${profile.educationLevel} • ${profile.grade}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BlokysBlue
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SkyBottom,
                                        border = BorderStroke(1.5.dp, BlokysBlue)
                                    ) {
                                        Text(
                                            text = "XP ${profile.xp}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BlokysNavyOutline,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AcilYellow.copy(alpha = 0.35f),
                                        border = BorderStroke(1.5.dp, RewardGold)
                                    ) {
                                        Text(
                                            text = "${copy.todayLabel} ${profile.dailyPoints} pts",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BlokysNavyOutline,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = QuestGreenBg,
                                        border = BorderStroke(1.5.dp, QuestGreen)
                                    ) {
                                        Text(
                                            text = "🌐 ${profile.preferredLanguage}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BlokysNavyOutline,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { showShareQrDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        color = CloudWhite,
                                        border = BorderStroke(1.5.dp, BlokysDeepBlue),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("home_share_qr_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.QrCode2,
                                                contentDescription = copy.appLinkQrBtn,
                                                tint = BlokysDeepBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = copy.shareQrShort,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BlokysDeepBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        val minsUsed = activeUsageSeconds / 60
                        val minsLimit = ACTIVE_LIMIT_SECONDS / 60
                        val progress = (activeUsageSeconds.toFloat() / ACTIVE_LIMIT_SECONDS).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = copy.healthyTimerLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary
                            )
                            Text(
                                text = "$minsUsed / $minsLimit ${copy.minUnit}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BlokysDeepBlue
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = BlokysBlue,
                            trackColor = SkyBottom,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }

                    // 2x3 BLOKYS Module Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleTile(
                            title = copy.questsTitle,
                            subtitle = copy.questsSubtitle,
                            icon = Icons.Default.Flag,
                            accent = QuestGreen,
                            bg = QuestGreenBg,
                            onClick = onOpenQuests,
                            modifier = Modifier.weight(1f),
                            testTag = "home_quests_tile"
                        )
                        HomeModuleTile(
                            title = copy.quizzTitle,
                            subtitle = copy.quizzSubtitle,
                            icon = Icons.Default.Quiz,
                            accent = QuizzOrange,
                            bg = QuizzOrangeBg,
                            onClick = onOpenQuizz,
                            modifier = Modifier.weight(1f),
                            testTag = "home_quizz_tile"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleTile(
                            title = copy.flashcardsTitle,
                            subtitle = copy.flashcardsSubtitle,
                            icon = Icons.Default.Style,
                            accent = FlashcardPurple,
                            bg = FlashcardPurpleBg,
                            onClick = onOpenFlashcards,
                            modifier = Modifier.weight(1f),
                            testTag = "home_flashcards_tile"
                        )
                        HomeModuleTile(
                            title = copy.walkthroughTitle,
                            subtitle = copy.walkthroughSubtitle,
                            icon = Icons.Default.Explore,
                            accent = WalkthroughTeal,
                            bg = WalkthroughTealBg,
                            onClick = onOpenWalkthrough,
                            modifier = Modifier.weight(1f),
                            testTag = "home_walkthrough_tile"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeModuleTile(
                            title = copy.shopTitle,
                            subtitle = "${copy.shopSubtitlePrefix} ${profile.companionName}",
                            icon = Icons.Default.ShoppingBag,
                            accent = ShopPink,
                            bg = ShopPinkBg,
                            onClick = onOpenShop,
                            modifier = Modifier.weight(1f),
                            testTag = "home_shop_tile"
                        )
                        HomeModuleTile(
                            title = copy.rewardTitle,
                            subtitle = copy.rewardSubtitle,
                            icon = Icons.Default.EmojiEvents,
                            accent = RewardGold,
                            bg = RewardGoldBg,
                            onClick = onOpenReward,
                            modifier = Modifier.weight(1f),
                            testTag = "home_reward_tile"
                        )
                    }

                    // Pixel Clouds Study Banner
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.5.dp, BlokysDeepBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_clouds),
                                contentDescription = "BLOKYS Sky Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = CloudWhite.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoStories,
                                        contentDescription = null,
                                        tint = BlokysDeepBlue
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isOnline && !isGuestOfflineMode) {
                                            copy.homeBannerOnline(profile.companionName)
                                        } else {
                                            copy.homeBannerOffline
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BlokysNavyOutline
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showShareQrDialog) {
        ShareAppQrDialog(onDismiss = { showShareQrDialog = false })
    }
}

@Composable
private fun HomeModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    PixelCard(
        containerColor = CloudWhite,
        borderColor = accent,
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = bg,
            border = BorderStroke(2.dp, accent),
            modifier = Modifier.size(46.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = BlokysNavyOutline
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun HomeBottomBar(
    companionName: String,
    chatPrefix: String,
    profileDesc: String,
    onOpenSettings: () -> Unit,
    onOpenAcilChat: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Surface(
        color = CloudWhite,
        border = BorderStroke(2.5.dp, BlokysDeepBlue),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bottom-left gear button -> Account Settings
            PixelGearButton(
                onClick = onOpenSettings,
                size = 50.dp,
                testTag = "home_gear_settings_button"
            )

            // Bottom-center AI mascot button -> Chat ACIL
            Surface(
                onClick = onOpenAcilChat,
                shape = RoundedCornerShape(24.dp),
                color = AcilYellow,
                border = BorderStroke(3.dp, BlokysNavyOutline),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("home_chat_acil_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = "$chatPrefix $companionName",
                        tint = BlokysNavyOutline,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$chatPrefix ${companionName.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BlokysNavyOutline
                    )
                }
            }

            // Bottom-right profile button
            Surface(
                onClick = onOpenProfile,
                shape = CircleShape,
                color = SkyBottom,
                border = BorderStroke(3.dp, BlokysDeepBlue),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(50.dp)
                    .testTag("home_profile_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = profileDesc,
                        tint = BlokysDeepBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
