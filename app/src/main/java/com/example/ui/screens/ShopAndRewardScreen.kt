package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CosmeticSlot
import com.example.data.model.ShopCatalog
import com.example.data.model.UserProfile
import com.example.ui.components.AcilMascotAvatar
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
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RewardGoldBg
import com.example.ui.theme.ShopPink
import com.example.ui.theme.ShopPinkBg
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakFlameBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings

@Composable
fun ShopScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onBuyOrEquip: (cosmeticId: String) -> Unit
) {
    val s = rememberBlokysStrings()
    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = s.shopHeader,
                    onBackClick = onBack,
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
                    PixelCard(containerColor = CloudWhite, borderColor = ShopPink) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AcilMascotAvatar(
                                equippedClothesId = profile.equippedClothes,
                                equippedAccessoryIds = profile.equippedAccessories,
                                size = 90.dp
                            )
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = s.wardrobeTitle(profile.companionName),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BlokysDeepBlue
                                )
                                Text(
                                    text = s.wardrobeSubtitle(profile.companionName),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    ShopCatalog.items.forEach { item ->
                        val owned = item.id in profile.ownedCosmetics
                        val equipped = if (item.slot == CosmeticSlot.CLOTHES) {
                            profile.equippedClothes == item.id
                        } else {
                            item.id in profile.equippedAccessories
                        }
                        val canAfford = profile.coins >= item.priceCoins

                        PixelCard(
                            containerColor = if (equipped) ShopPinkBg else CloudWhite,
                            borderColor = if (equipped) ShopPink else BlokysBlue
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SkyBottom,
                                    border = BorderStroke(2.dp, BlokysBlue)
                                ) {
                                    Text(
                                        text = item.badgeEmoji,
                                        fontSize = 28.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.localizedName(s.isIndonesian),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BlokysNavyOutline
                                    )
                                    Text(
                                        item.localizedDescription(s.isIndonesian),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = if (owned) s.ownedLabel else "${item.priceCoins} ${s.coinsUnit}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (owned) QuestGreen else RewardGold
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                ChunkyPixelButton(
                                    text = when {
                                        equipped -> if (item.slot == CosmeticSlot.CLOTHES) s.equippedLabel else s.removeLabel
                                        owned -> s.equipLabel
                                        else -> s.buyLabel
                                    },
                                    onClick = { onBuyOrEquip(item.id) },
                                    enabled = owned || canAfford,
                                    containerColor = when {
                                        equipped -> QuestGreen
                                        owned -> BlokysBlue
                                        else -> ShopPink
                                    },
                                    testTag = "shop_action_${item.id}"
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

@Composable
fun RewardScreen(
    profile: UserProfile,
    quizCount: Int,
    deckCount: Int,
    onBack: () -> Unit
) {
    val s = rememberBlokysStrings()
    val badges = listOf(
        Triple(s.badgeFirstSparkTitle, s.badgeFirstSparkDesc, quizCount >= 1) to "⚡",
        Triple(s.badgeQuizWhizTitle, s.badgeQuizWhizDesc, quizCount >= 5) to "🧠",
        Triple(s.badgeStreak3Title, s.badgeStreak3Desc, profile.longestStreak >= 3) to "🔥",
        Triple(s.badgeStreak7Title, s.badgeStreak7Desc, profile.longestStreak >= 7) to "👑",
        Triple(s.badgeDeckBuilderTitle, s.badgeDeckBuilderDesc, deckCount >= 3) to "🃏",
        Triple(s.badgeXpExplorerTitle, s.badgeXpExplorerDesc, profile.xp >= 200) to "🌟"
    )

    SkyGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                PuffyCloudHeader(
                    title = s.rewardHeader,
                    onBackClick = onBack,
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PixelCard(
                            containerColor = StreakFlameBg,
                            borderColor = StreakFlame,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = StreakFlame)
                            Text("${profile.currentStreak} ${s.daysUnit}", style = MaterialTheme.typography.headlineMedium, color = StreakFlame)
                            Text(s.currentStreakBest(profile.longestStreak), style = MaterialTheme.typography.bodyMedium, color = BlokysNavyOutline)
                        }
                        PixelCard(
                            containerColor = RewardGoldBg,
                            borderColor = RewardGold,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = RewardGold)
                            Text("${profile.xp} XP", style = MaterialTheme.typography.headlineMedium, color = BlokysDeepBlue)
                            Text(s.todayPointsLabel(profile.dailyPoints), style = MaterialTheme.typography.bodyMedium, color = BlokysNavyOutline)
                        }
                    }

                    Text(s.learningBadgesTitle, style = MaterialTheme.typography.titleLarge, color = CloudWhite)

                    badges.forEach { (info, emoji) ->
                        val (title, desc, unlocked) = info
                        PixelCard(
                            containerColor = if (unlocked) CloudWhite else CloudWhite.copy(alpha = 0.72f),
                            borderColor = if (unlocked) AcilYellow else BlokysBlue.copy(alpha = 0.4f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = if (unlocked) emoji else "🔒", fontSize = 28.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium, color = BlokysNavyOutline)
                                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                                if (unlocked) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = RewardGold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}
