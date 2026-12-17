package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.ui.theme.AcilYellow
import com.example.ui.theme.BlokysBlue
import com.example.ui.theme.BlokysDeepBlue
import com.example.ui.theme.BlokysNavyOutline
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.QuestGreen
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.rememberBlokysStrings
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object BlokysAppLinks {
    const val SHARE_WEB_URL = "https://ais-pre-dpbvohzqz22slvske6erfg-646584527586.asia-east1.run.app"
    val PLAY_STORE_URL: String
        get() = "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
    const val OPEN_DEEP_LINK = "blokys://open"
}

private enum class ShareLinkOption(val url: String) {
    WEB_SHARE(url = BlokysAppLinks.SHARE_WEB_URL),
    PLAY_DOWNLOAD(url = BlokysAppLinks.PLAY_STORE_URL),
    OPEN_DIRECT(url = BlokysAppLinks.OPEN_DEEP_LINK)
}

fun generateQrBarcodeBitmap(content: String, sizePx: Int = 512): ImageBitmap? =
    runCatching {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val darkColor = 0xFF0F2D4A.toInt()
        val whiteColor = 0xFFFFFFFF.toInt()
        val pixels = IntArray(sizePx * sizePx) { idx ->
            val x = idx % sizePx
            val y = idx / sizePx
            if (matrix[x, y]) darkColor else whiteColor
        }
        Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888).asImageBitmap()
    }.getOrNull()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShareAppQrDialog(
    onDismiss: () -> Unit
) {
    val s = rememberBlokysStrings()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedOption by remember { mutableStateOf(ShareLinkOption.WEB_SHARE) }
    var copiedRecently by remember { mutableStateOf(false) }

    val qrBitmap = remember(selectedOption.url) {
        generateQrBarcodeBitmap(selectedOption.url, sizePx = 512)
    }

    val labelForOption = { opt: ShareLinkOption ->
        when (opt) {
            ShareLinkOption.WEB_SHARE -> s.qrAppLinkLabel
            ShareLinkOption.PLAY_DOWNLOAD -> s.qrDownloadLabel
            ShareLinkOption.OPEN_DIRECT -> s.qrOpenAppLabel
        }
    }
    val descForOption = { opt: ShareLinkOption ->
        when (opt) {
            ShareLinkOption.WEB_SHARE -> s.qrAppLinkDesc
            ShareLinkOption.PLAY_DOWNLOAD -> s.qrDownloadDesc
            ShareLinkOption.OPEN_DIRECT -> s.qrOpenAppDesc
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        PixelCard(
            containerColor = CloudWhite,
            borderColor = BlokysDeepBlue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = BlokysDeepBlue,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.qrDialogTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = BlokysDeepBlue
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_share_qr_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = s.close, tint = BlokysDeepBlue)
                    }
                }

                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShareLinkOption.entries.forEach { option ->
                        FilterChip(
                            selected = selectedOption == option,
                            onClick = {
                                selectedOption = option
                                copiedRecently = false
                            },
                            label = { Text(labelForOption(option)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcilYellow,
                                selectedLabelColor = BlokysNavyOutline
                            ),
                            modifier = Modifier.testTag("qr_mode_chip_${option.name}")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, BlokysDeepBlue)
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "QR ${labelForOption(selectedOption)}",
                            modifier = Modifier
                                .padding(12.dp)
                                .size(210.dp)
                                .background(Color.White)
                                .testTag("blokys_qr_barcode_image")
                        )
                    } else {
                        Text(
                            text = "Could not render QR barcode.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = descForOption(selectedOption),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = SkyBottom,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, BlokysBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectionContainer {
                        Text(
                            text = selectedOption.url,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = BlokysNavyOutline,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(selectedOption.url))
                            copiedRecently = true
                        },
                        border = BorderStroke(2.dp, BlokysDeepBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_app_link_button")
                    ) {
                        Icon(
                            imageVector = if (copiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = s.copyLinkLabel,
                            tint = if (copiedRecently) QuestGreen else BlokysDeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (copiedRecently) s.copiedLabel else s.copyLinkLabel,
                            color = if (copiedRecently) QuestGreen else BlokysDeepBlue
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(selectedOption.url))
                            runCatching { context.startActivity(intent) }
                        },
                        border = BorderStroke(2.dp, BlokysDeepBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_app_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInBrowser,
                            contentDescription = s.open,
                            tint = BlokysDeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(s.open, color = BlokysDeepBlue)
                    }
                }

                Spacer(Modifier.height(8.dp))
                ChunkyPixelButton(
                    text = s.shareLinkToFriends,
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "BLOKYS")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "BLOKYS:\n${s.qrAppLinkLabel}: ${BlokysAppLinks.SHARE_WEB_URL}\n${s.qrDownloadLabel}: ${BlokysAppLinks.PLAY_STORE_URL}"
                            )
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, s.shareLinkToFriends))
                        }
                    },
                    containerColor = QuestGreen,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "share_app_link_button"
                )
            }
        }
    }
}
