package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KunuzBookCatalog
import com.example.model.BookChapter
import com.example.model.HadithTreasure
import com.example.model.KunuzUiState
import com.example.notifications.DailyHadithNotifier
import com.example.ui.components.ManuscriptDivider
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.chapterIcon
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LocalKunuzColors

@Composable
fun HomeScreen(
    uiState: KunuzUiState,
    onOpenChapter: (chapterId: String, focusHadithId: String?) -> Unit,
    onShuffleDaily: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredHadith = KunuzBookCatalog.hadithById(uiState.featuredHadithId)
        ?: uiState.hadiths.firstOrNull()
    val resumeChapterId = uiState.lastChapterId ?: uiState.chapters.firstOrNull()?.id
    val resumeHadithId = uiState.lastHadithId

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "hero_card") {
                ManuscriptHeroCard(
                    readCount = uiState.totalReadCount,
                    totalCount = uiState.totalHadithCount,
                    hasProgress = uiState.lastChapterId != null,
                    notificationsEnabled = uiState.notificationSettings.enabled,
                    onContinueReading = {
                        if (resumeChapterId != null) {
                            onOpenChapter(resumeChapterId, resumeHadithId)
                        }
                    },
                    onOpenDisplaySettings = onOpenDisplaySettings,
                    onOpenReminderSettings = onOpenReminderSettings
                )
            }

            item(key = "morning_reminder_banner") {
                MorningReminderStrip(
                    enabled = uiState.notificationSettings.enabled,
                    formattedTime = DailyHadithNotifier.formatTime(
                        uiState.notificationSettings.hour,
                        uiState.notificationSettings.minute
                    ),
                    onClick = onOpenReminderSettings
                )
            }

            if (featuredHadith != null) {
                item(key = "daily_treasure") {
                    DailyTreasureSpotlight(
                        hadith = featuredHadith,
                        isBookmarked = featuredHadith.id in uiState.bookmarkedIds,
                        onShuffle = onShuffleDaily,
                        onToggleBookmark = { onToggleBookmark(featuredHadith.id) },
                        onOpenInChapter = { onOpenChapter(featuredHadith.chapterId, featuredHadith.id) }
                    )
                }
            }

            item(key = "chapters_header") {
                Column(modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp)) {
                    Text(
                        text = stringResource(R.string.chapters_heading),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.chapters_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(uiState.chapters, key = { it.id }) { chapter ->
                val chapterHadiths = uiState.hadiths.filter { it.chapterId == chapter.id }
                val readInChapter = chapterHadiths.count { it.id in uiState.readIds }
                ChapterListCard(
                    chapter = chapter,
                    totalHadiths = chapterHadiths.size,
                    readHadiths = readInChapter,
                    onClick = { onOpenChapter(chapter.id, null) }
                )
            }
        }
    }
}

@Composable
private fun ManuscriptHeroCard(
    readCount: Int,
    totalCount: Int,
    hasProgress: Boolean,
    notificationsEnabled: Boolean,
    onContinueReading: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenReminderSettings: () -> Unit
) {
    val progress = if (totalCount > 0) readCount.toFloat() / totalCount.toFloat() else 0f

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_manuscript_1797086223033),
                contentDescription = stringResource(R.string.book_title_en),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Deep Andalusian emerald scrim for high-contrast manuscript legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0A2E24),
                                Color(0xE60B3529),
                                Color(0xF507241C)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Author label + Reminder & Display icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x33E2BA6A),
                        border = BorderStroke(1.dp, Color(0x66E2BA6A))
                    ) {
                        Text(
                            text = stringResource(R.string.book_author),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF6E3B6),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onOpenReminderSettings,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF))
                                .testTag("hero_reminder_button")
                        ) {
                            Icon(
                                imageVector = if (notificationsEnabled) {
                                    Icons.Filled.NotificationsActive
                                } else {
                                    Icons.Outlined.NotificationsNone
                                },
                                contentDescription = stringResource(R.string.morning_reminder_icon_desc),
                                tint = if (notificationsEnabled) Color(0xFFE2BA6A) else Color.White
                            )
                        }

                        IconButton(
                            onClick = onOpenDisplaySettings,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF))
                                .testTag("hero_display_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = stringResource(R.string.display_settings),
                                tint = Color.White
                            )
                        }
                    }
                }

                // Center Title Block
                Column {
                    Text(
                        text = stringResource(R.string.book_title_ar),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp
                        ),
                        color = Color(0xFFE6C275)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.book_title_en),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFFFAF6EE)
                    )
                    Text(
                        text = stringResource(R.string.book_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD0DDD6)
                    )
                }

                // Bottom Progress + CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.reading_progress_label, readCount, totalCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE6C275)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFE2BA6A),
                            trackColor = Color(0x3DFFFFFF)
                        )
                    }

                    Button(
                        onClick = onContinueReading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE2BA6A),
                            contentColor = Color(0xFF14241E)
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("continue_reading_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(if (hasProgress) R.string.continue_reading else R.string.start_reading),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MorningReminderStrip(
    enabled: Boolean,
    formattedTime: String,
    onClick: () -> Unit
) {
    val kunuzColors = LocalKunuzColors.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = kunuzColors.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else kunuzColors.subtleDivider
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("morning_reminder_strip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (enabled) MaterialTheme.colorScheme.primaryContainer else kunuzColors.goldContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (enabled) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsNone,
                        contentDescription = null,
                        tint = if (enabled) MaterialTheme.colorScheme.primary else kunuzColors.goldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.morning_reminder_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (enabled) {
                        stringResource(R.string.morning_reminder_enabled_status, formattedTime)
                    } else {
                        stringResource(R.string.morning_reminder_disabled_status)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DailyTreasureSpotlight(
    hadith: HadithTreasure,
    isBookmarked: Boolean,
    onShuffle: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenInChapter: () -> Unit
) {
    val kunuzColors = LocalKunuzColors.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = kunuzColors.cardSurface,
        border = BorderStroke(1.dp, kunuzColors.goldAccent.copy(alpha = 0.5f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_treasure_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = kunuzColors.goldContainer
                ) {
                    Text(
                        text = stringResource(R.string.daily_treasure),
                        style = MaterialTheme.typography.labelMedium,
                        color = kunuzColors.goldAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShuffle,
                        modifier = Modifier.testTag("shuffle_daily_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shuffle,
                            contentDescription = stringResource(R.string.shuffle_treasure),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("daily_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.bookmark_action),
                            tint = if (isBookmarked) kunuzColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = hadith.titleEn,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = hadith.arabicText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp
                    ),
                    color = kunuzColors.arabicInk,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "“${hadith.englishText}”",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = CormorantFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 25.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))
            ManuscriptDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hadith.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(
                    onClick = onOpenInChapter,
                    modifier = Modifier.testTag("daily_open_chapter_button")
                ) {
                    Text(stringResource(R.string.read_chapter))
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterListCard(
    chapter: BookChapter,
    totalHadiths: Int,
    readHadiths: Int,
    onClick: () -> Unit
) {
    val kunuzColors = LocalKunuzColors.current
    val progress = if (totalHadiths > 0) readHadiths.toFloat() / totalHadiths.toFloat() else 0f

    Surface(
        shape = MaterialTheme.shapes.large,
        color = kunuzColors.cardSurface,
        border = BorderStroke(1.dp, kunuzColors.subtleDivider.copy(alpha = 0.7f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RubElHizbBadge(number = chapter.number, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.titleAr,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 17.sp
                        ),
                        color = kunuzColors.goldAccent
                    )
                    Text(
                        text = chapter.titleEn,
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 19.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = chapterIcon(chapter.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = chapter.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "$readHadiths/$totalHadiths • ${stringResource(R.string.hadith_count_format, totalHadiths)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
