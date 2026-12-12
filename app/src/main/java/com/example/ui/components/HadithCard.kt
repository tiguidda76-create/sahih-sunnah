package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BookmarkCollection
import com.example.model.HadithTreasure
import com.example.model.ReaderPreferences
import com.example.model.ScriptMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LocalKunuzColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HadithTreasureCard(
    hadith: HadithTreasure,
    preferences: ReaderPreferences,
    isBookmarked: Boolean,
    isRead: Boolean,
    assignedLists: List<BookmarkCollection>,
    personalNote: String?,
    dhikrCount: Int,
    isDeepLinkedHighlight: Boolean = false,
    onToggleBookmark: () -> Unit,
    onOrganizeLists: () -> Unit,
    onToggleRead: () -> Unit,
    onOpenNoteDialog: () -> Unit,
    onIncrementDhikr: () -> Unit,
    onResetDhikr: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kunuzColors = LocalKunuzColors.current
    val haptic = LocalHapticFeedback.current
    val borderStroke = if (isDeepLinkedHighlight) {
        BorderStroke(2.dp, kunuzColors.goldAccent)
    } else {
        BorderStroke(1.dp, kunuzColors.subtleDivider.copy(alpha = 0.7f))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hadith_card_${hadith.id}"),
        shape = MaterialTheme.shapes.large,
        color = kunuzColors.cardSurface,
        border = borderStroke,
        tonalElevation = if (isDeepLinkedHighlight) 3.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (isDeepLinkedHighlight) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = kunuzColors.goldContainer,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = kunuzColors.goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.featured_deep_link_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Header with Rub el Hizb medallion + bilingual titles
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RubElHizbBadge(
                    number = hadith.numberInBook,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hadith.titleEn,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = (20f * preferences.fontScale).sp,
                            lineHeight = (26f * preferences.fontScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = hadith.titleAr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = (16f * preferences.fontScale).sp
                            ),
                            color = kunuzColors.goldAccent,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            ManuscriptDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // Arabic Matn
            if (preferences.scriptMode != ScriptMode.ENGLISH_ONLY) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = hadith.arabicText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = (23f * preferences.fontScale).sp,
                            lineHeight = (40f * preferences.fontScale).sp
                        ),
                        color = kunuzColors.arabicInk,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (preferences.scriptMode == ScriptMode.BILINGUAL) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // English Translation
            if (preferences.scriptMode != ScriptMode.ARABIC_ONLY) {
                Text(
                    text = "“${hadith.englishText}”",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (19f * preferences.fontScale).sp,
                        lineHeight = (28f * preferences.fontScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Narrator & Authenticity Metadata
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = hadith.narrator,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = hadith.source,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = hadith.grade,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Custom List Badges
            if (assignedLists.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    assignedLists.forEach { list ->
                        val accentColor = collectionAccentColor(list.accent)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier.clickable(onClick = onOrganizeLists)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                                Text(
                                    text = list.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Treasure Reflection
            AnimatedVisibility(visible = preferences.showReflections) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(kunuzColors.goldContainer.copy(alpha = 0.55f))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(kunuzColors.goldAccent)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.treasure_reflection),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = kunuzColors.goldAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = hadith.treasureReflection,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Interactive Dhikr Practice Counter (when Hadith prescribes a count)
            if (hadith.dhikrTargetCount != null) {
                Spacer(modifier = Modifier.height(14.dp))
                DhikrCounterWidget(
                    hadithId = hadith.id,
                    phraseAr = hadith.dhikrPhraseAr.orEmpty(),
                    phraseTranslit = hadith.dhikrPhraseTranslit.orEmpty(),
                    current = dhikrCount,
                    target = hadith.dhikrTargetCount,
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onIncrementDhikr()
                    },
                    onReset = onResetDhikr
                )
            }

            // Personal Study Note
            if (!personalNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenNoteDialog)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(R.string.personal_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = personalNote,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mark Read Pill
                Surface(
                    onClick = onToggleRead,
                    shape = RoundedCornerShape(50),
                    color = if (isRead) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("read_toggle_${hadith.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isRead) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isRead) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(if (isRead) R.string.marked_read else R.string.mark_read),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isRead) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_toggle_${hadith.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(if (isBookmarked) R.string.bookmarked_action else R.string.bookmark_action),
                            tint = if (isBookmarked) kunuzColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOrganizeLists,
                        modifier = Modifier.testTag("organize_lists_${hadith.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlaylistAdd,
                            contentDescription = stringResource(R.string.organize_lists),
                            tint = if (assignedLists.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenNoteDialog,
                        modifier = Modifier.testTag("note_button_${hadith.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = stringResource(if (personalNote.isNullOrBlank()) R.string.add_note else R.string.edit_note),
                            tint = if (!personalNote.isNullOrBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_button_${hadith.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.copy_hadith),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_button_${hadith.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_hadith),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DhikrCounterWidget(
    hadithId: String,
    phraseAr: String,
    phraseTranslit: String,
    current: Int,
    target: Int,
    onTap: () -> Unit,
    onReset: () -> Unit
) {
    val kunuzColors = LocalKunuzColors.current
    val progress by animateFloatAsState(
        targetValue = (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 320f),
        label = "dhikr_progress"
    )
    val completed = current >= target

    Surface(
        onClick = onTap,
        shape = MaterialTheme.shapes.medium,
        color = if (completed) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (completed) MaterialTheme.colorScheme.primary else kunuzColors.goldAccent.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dhikr_counter_$hadithId")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(56.dp),
                    color = if (completed) MaterialTheme.colorScheme.primary else kunuzColors.goldAccent,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    strokeWidth = 4.dp
                )
                Text(
                    text = "$current/$target",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (completed) {
                        stringResource(R.string.dhikr_completed)
                    } else {
                        "${stringResource(R.string.dhikr_practice)} • ${stringResource(R.string.dhikr_tap_hint)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completed) MaterialTheme.colorScheme.primary else kunuzColors.goldAccent
                )
                if (phraseAr.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = phraseAr,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 17.sp
                        ),
                        color = kunuzColors.arabicInk
                    )
                }
                if (phraseTranslit.isNotBlank()) {
                    Text(
                        text = phraseTranslit,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (current > 0) {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("dhikr_reset_$hadithId")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.dhikr_reset),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
