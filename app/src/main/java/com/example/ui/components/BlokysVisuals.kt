package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.ShopCatalog
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudShadow
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DottedAuthBg
import com.example.ui.theme.DottedAuthDot
import com.example.ui.theme.RewardGold
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakFlameBg
import com.example.ui.theme.rememberBlokysStrings

@Composable
fun SkyGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyTop, SkyMid, SkyBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle drifting pixel-style decorative cloud silhouettes
            val w = size.width
            val h = size.height
            val cloudColor = Color.White.copy(alpha = 0.22f)
            drawCircle(cloudColor, radius = 56.dp.toPx(), center = Offset(w * 0.12f, h * 0.16f))
            drawCircle(cloudColor, radius = 42.dp.toPx(), center = Offset(w * 0.22f, h * 0.17f))
            drawCircle(cloudColor, radius = 64.dp.toPx(), center = Offset(w * 0.86f, h * 0.25f))
            drawCircle(cloudColor, radius = 44.dp.toPx(), center = Offset(w * 0.74f, h * 0.26f))
            drawCircle(cloudColor, radius = 52.dp.toPx(), center = Offset(w * 0.18f, h * 0.78f))
            drawCircle(cloudColor, radius = 68.dp.toPx(), center = Offset(w * 0.88f, h * 0.86f))
        }
        content()
    }
}

@Composable
fun DottedBlueAuthBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DottedAuthBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 26.dp.toPx()
            val radius = 3.5.dp.toPx()
            var y = spacing / 2f
            var row = 0
            while (y < size.height) {
                var x = if (row % 2 == 0) spacing / 2f else spacing
                while (x < size.width) {
                    drawCircle(
                        color = DottedAuthDot.copy(alpha = 0.45f),
                        radius = radius,
                        center = Offset(x, y)
                    )
                    x += spacing
                }
                y += spacing
                row++
            }
        }
        content()
    }
}

@Composable
fun PuffyCloudHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    streakCount: Long? = null,
    coinsCount: Long? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val s = rememberBlokysStrings()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CloudWhite,
            border = BorderStroke(3.dp, BlokysDeepBlue),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CloudWhite, CloudShadow.copy(alpha = 0.45f))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SkyBottom)
                            .border(2.dp, BlokysBlue, CircleShape)
                            .testTag("header_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.backContentDesc,
                            tint = BlokysNavyOutline
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                }

                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = BlokysDeepBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (streakCount != null) {
                    StatBadgePill(
                        icon = Icons.Default.LocalFireDepartment,
                        tint = StreakFlame,
                        bg = StreakFlameBg,
                        value = "$streakCount",
                        contentDesc = "Streak $streakCount days"
                    )
                    Spacer(Modifier.width(6.dp))
                }
                if (coinsCount != null) {
                    StatBadgePill(
                        icon = Icons.Default.MonetizationOn,
                        tint = RewardGold,
                        bg = AcilYellow.copy(alpha = 0.28f),
                        value = "$coinsCount",
                        contentDesc = "$coinsCount coins"
                    )
                }
                if (trailingContent != null) {
                    Spacer(Modifier.width(6.dp))
                    trailingContent()
                }
            }
        }
    }
}

@Composable
fun StatBadgePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    bg: Color,
    value: String,
    contentDesc: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(2.dp, tint.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = BlokysNavyOutline
            )
        }
    }
}

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CloudWhite,
    borderColor: Color = BlokysBlue,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    } else {
        modifier.shadow(4.dp, RoundedCornerShape(20.dp))
    }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(2.5.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun ChunkyPixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BlokysBlue,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val btnMod = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(2.5.dp, BlokysNavyOutline),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = btnMod.minimumInteractiveComponentSize()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PixelGearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    testTag: String = "settings_gear_button"
) {
    val s = rememberBlokysStrings()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SkyBottom,
        border = BorderStroke(3.dp, BlokysDeepBlue),
        shadowElevation = 4.dp,
        modifier = modifier
            .size(size)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = s.settingsDesc,
                tint = BlokysDeepBlue,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
fun AcilMascotAvatar(
    equippedClothesId: String?,
    equippedAccessoryIds: List<String>,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    drawableRes: Int = R.drawable.img_mascot_acil
) {
    val clothesItem = ShopCatalog.findById(equippedClothesId)
    val accessoryItems = equippedAccessoryIds.mapNotNull { ShopCatalog.findById(it) }
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(),
        label = "acil_scale"
    )

    Box(
        modifier = modifier.size(size * scale),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SkyBottom,
            border = BorderStroke(3.dp, BlokysDeepBlue),
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = "Acil Elephant Companion",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            )
        }
        // Clothes & accessory badges overlaid neatly on corners
        if (clothesItem != null) {
            Surface(
                shape = CircleShape,
                color = AcilYellow,
                border = BorderStroke(2.dp, BlokysNavyOutline),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 4.dp, y = 4.dp)
            ) {
                Text(
                    text = clothesItem.badgeEmoji,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(4.dp)
                )
            }
        }
        if (accessoryItems.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CloudWhite,
                border = BorderStroke(2.dp, BlokysDeepBlue),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
            ) {
                Text(
                    text = accessoryItems.joinToString("") { it.badgeEmoji },
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun StreakCelebrationDialog(
    streakDays: Long,
    companionName: String,
    onDismiss: () -> Unit
) {
    val s = rememberBlokysStrings()
    Dialog(onDismissRequest = onDismiss) {
        PixelCard(
            containerColor = CloudWhite,
            borderColor = StreakFlame
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = s.streakModalTitle(streakDays),
                    style = MaterialTheme.typography.headlineMedium,
                    color = StreakFlame,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SkyBottom,
                    border = BorderStroke(3.dp, BlokysDeepBlue),
                    modifier = Modifier.size(116.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_happy),
                        contentDescription = companionName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = s.streakModalBody(companionName),
                    style = MaterialTheme.typography.bodyLarge,
                    color = BlokysNavyOutline,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                ChunkyPixelButton(
                    text = s.keepLearningBtn,
                    onClick = onDismiss,
                    containerColor = StreakFlame,
                    testTag = "dismiss_streak_modal"
                )
            }
        }
    }
}

@Composable
fun OnlineOfflineStatusBar(
    isOnline: Boolean,
    isGuestOfflineMode: Boolean,
    onConnectGoogle: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = rememberBlokysStrings()
    val (bg, border, icon, label) = when {
        !isOnline -> listOf(
            AcilYellow.copy(alpha = 0.25f),
            BlokysDeepBlue,
            Icons.Default.CloudOff,
            s.statusOffline
        )
        isGuestOfflineMode -> listOf(
            SkyBottom,
            BlokysDeepBlue,
            Icons.Default.CloudSync,
            s.statusGuestOnline
        )
        else -> listOf(
            CloudWhite,
            BlokysBlue,
            Icons.Default.CloudDone,
            s.statusOnlineSynced
        )
    }

    @Suppress("UNCHECKED_CAST")
    val bgColor = bg as Color
    @Suppress("UNCHECKED_CAST")
    val borderColor = border as Color
    @Suppress("UNCHECKED_CAST")
    val statusIcon = icon as androidx.compose.ui.graphics.vector.ImageVector
    val statusText = label as String

    val clickable = isGuestOfflineMode && isOnline && onConnectGoogle != null
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .then(if (clickable) Modifier.clickable { onConnectGoogle?.invoke() } else Modifier)
            .testTag("online_offline_status_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = statusText,
                tint = borderColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelLarge,
                color = BlokysNavyOutline,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

