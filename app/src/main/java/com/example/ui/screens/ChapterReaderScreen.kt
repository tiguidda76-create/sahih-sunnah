package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KunuzBookCatalog
import com.example.model.HadithTreasure
import com.example.model.KunuzUiState
import com.example.ui.components.HadithTreasureCard
import com.example.ui.components.ManuscriptDivider
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.copyHadithToClipboard
import com.example.ui.components.shareHadith
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalKunuzColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterReaderScreen(
    chapterId: String,
    focusHadithId: String?,
    fromDeepLink: Boolean,
    uiState: KunuzUiState,
    onBack: () -> Unit,
    onNavigateChapter: (String) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOrganizeLists: (HadithTreasure) -> Unit,
    onToggleRead: (String) -> Unit,
    onOpenNoteDialog: (HadithTreasure) -> Unit,
    onIncrementDhikr: (String, Int) -> Unit,
    onResetDhikr: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val kunuzColors = LocalKunuzColors.current
    val copiedMessage = stringResource(R.string.copied_feedback)

    val chapterIndex = uiState.chapters.indexOfFirst { it.id == chapterId }.coerceAtLeast(0)
    val chapter = uiState.chapters.getOrNull(chapterIndex) ?: KunuzBookCatalog.chapters.first()
    val chapterHadiths = remember(chapter.id, uiState.hadiths) {
        uiState.hadiths.filter { it.chapterId == chapter.id }
    }
    val prevChapter = uiState.chapters.getOrNull(chapterIndex - 1)
    val nextChapter = uiState.chapters.getOrNull(chapterIndex + 1)

    LaunchedEffect(chapter.id, focusHadithId) {
        if (!focusHadithId.isNullOrBlank()) {
            val targetIdx = chapterHadiths.indexOfFirst { it.id == focusHadithId }
            if (targetIdx >= 0) {
                // +1 accounts for the chapter intro header item
                listState.animateScrollToItem(targetIdx + 1)
            }
        } else {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_description)
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = chapter.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = chapter.titleAr,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 14.sp
                            ),
                            color = kunuzColors.goldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenDisplaySettings,
                        modifier = Modifier.testTag("reader_display_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.display_settings)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "chapter_preface") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, kunuzColors.goldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RubElHizbBadge(number = chapter.number, size = 48.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = chapter.titleAr,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp
                                ),
                                color = kunuzColors.goldAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = chapter.titleEn,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            ManuscriptDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = chapter.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(chapterHadiths, key = { it.id }) { hadith ->
                    HadithTreasureCard(
                        hadith = hadith,
                        preferences = uiState.preferences,
                        isBookmarked = hadith.id in uiState.bookmarkedIds,
                        isRead = hadith.id in uiState.readIds,
                        assignedLists = uiState.listsForHadith(hadith.id),
                        personalNote = uiState.notes[hadith.id],
                        dhikrCount = uiState.dhikrCounts[hadith.id] ?: 0,
                        isDeepLinkedHighlight = fromDeepLink && focusHadithId == hadith.id,
                        onToggleBookmark = { onToggleBookmark(hadith.id) },
                        onOrganizeLists = { onOrganizeLists(hadith) },
                        onToggleRead = { onToggleRead(hadith.id) },
                        onOpenNoteDialog = { onOpenNoteDialog(hadith) },
                        onIncrementDhikr = {
                            hadith.dhikrTargetCount?.let { target ->
                                onIncrementDhikr(hadith.id, target)
                            }
                        },
                        onResetDhikr = { onResetDhikr(hadith.id) },
                        onCopy = {
                            copyHadithToClipboard(context, hadith)
                            scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
                        },
                        onShare = { shareHadith(context, hadith) }
                    )
                }

                item(key = "chapter_nav_footer") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (prevChapter != null) {
                            OutlinedButton(
                                onClick = { onNavigateChapter(prevChapter.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prev_chapter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.prev_chapter))
                            }
                        }
                        if (nextChapter != null) {
                            Button(
                                onClick = { onNavigateChapter(nextChapter.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("next_chapter_button")
                            ) {
                                Text(stringResource(R.string.next_chapter))
                                Spacer(modifier = Modifier.width(6.dp))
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
        }
    }
}
