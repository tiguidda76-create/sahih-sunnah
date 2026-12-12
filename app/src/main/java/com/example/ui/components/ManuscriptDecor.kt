package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChapterIconKey
import com.example.model.CollectionAccent
import com.example.model.HadithTreasure
import com.example.ui.theme.LocalKunuzColors

@Composable
fun RubElHizbBadge(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    fillColor: Color = MaterialTheme.colorScheme.primaryContainer,
    strokeColor: Color = LocalKunuzColors.current.goldAccent,
    textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val side = this.size.minDimension * 0.68f
            val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            val squareSize = androidx.compose.ui.geometry.Size(side, side)
            val stroke = Stroke(width = 1.5.dp.toPx())

            drawRect(color = fillColor, topLeft = topLeft, size = squareSize)
            drawRect(color = strokeColor, topLeft = topLeft, size = squareSize, style = stroke)

            rotate(degrees = 45f) {
                drawRect(color = fillColor, topLeft = topLeft, size = squareSize)
                drawRect(color = strokeColor, topLeft = topLeft, size = squareSize, style = stroke)
            }
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 40.dp) 12.sp else 11.sp
            ),
            color = textColor
        )
    }
}

@Composable
fun ManuscriptDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalKunuzColors.current.goldAccent.copy(alpha = 0.45f)
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .padding(horizontal = 4.dp)
        ) {
            val centerY = size.height / 2f
            val centerX = size.width / 2f
            val diamondRadius = 4.5.dp.toPx()

            drawLine(
                color = color,
                start = Offset(0f, centerY),
                end = Offset(centerX - diamondRadius - 6.dp.toPx(), centerY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = color,
                start = Offset(centerX + diamondRadius + 6.dp.toPx(), centerY),
                end = Offset(size.width, centerY),
                strokeWidth = 1.dp.toPx()
            )

            val diamond = Path().apply {
                moveTo(centerX, centerY - diamondRadius)
                lineTo(centerX + diamondRadius, centerY)
                lineTo(centerX, centerY + diamondRadius)
                lineTo(centerX - diamondRadius, centerY)
                close()
            }
            drawPath(path = diamond, color = color)
        }
    }
}

fun chapterIcon(iconKey: ChapterIconKey): ImageVector = when (iconKey) {
    ChapterIconKey.DHIKR -> Icons.Outlined.Spa
    ChapterIconKey.SALAWAT -> Icons.Outlined.AutoAwesome
    ChapterIconKey.PARADISE -> Icons.Outlined.Mosque
    ChapterIconKey.LIFESPAN -> Icons.Outlined.HourglassTop
    ChapterIconKey.BLESSINGS -> Icons.Outlined.WbSunny
    ChapterIconKey.CREATION -> Icons.Outlined.Eco
    ChapterIconKey.MERCY -> Icons.Outlined.VolunteerActivism
    ChapterIconKey.HEART -> Icons.Outlined.FavoriteBorder
}

fun collectionAccentColor(accent: CollectionAccent): Color = when (accent) {
    CollectionAccent.EMERALD -> Color(0xFF0F4C3A)
    CollectionAccent.GOLD -> Color(0xFFB38432)
    CollectionAccent.TERRACOTTA -> Color(0xFF9E4B3B)
    CollectionAccent.INDIGO -> Color(0xFF334E7B)
}

fun formatHadithForSharing(hadith: HadithTreasure): String = buildString {
    append("✦ ")
    append(hadith.titleEn)
    append(" — ")
    append(hadith.titleAr)
    append("\n\n")
    append(hadith.arabicText)
    append("\n\n")
    append("“")
    append(hadith.englishText)
    append("”\n\n")
    append("Narrated by: ")
    append(hadith.narrator)
    append("\nSource: ")
    append(hadith.source)
    append(" (")
    append(hadith.grade)
    append(")\n\nFrom Sahih Kunuz as-Sunnah")
}

fun shareHadith(context: Context, hadith: HadithTreasure) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, hadith.titleEn)
        putExtra(Intent.EXTRA_TEXT, formatHadithForSharing(hadith))
    }
    context.startActivity(Intent.createChooser(shareIntent, hadith.titleEn))
}

fun copyHadithToClipboard(context: Context, hadith: HadithTreasure) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(hadith.titleEn, formatHadithForSharing(hadith)))
}
