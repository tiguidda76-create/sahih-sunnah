package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KunuzBookCatalog
import com.example.model.HadithTreasure
import com.example.model.KunuzUiState
import com.example.model.SearchSourceFilter
import com.example.ui.components.RubElHizbBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalKunuzColors

@Composable
fun SearchScreen(
    uiState: KunuzUiState,
    filteredResults: List<HadithTreasure>,
    onQueryChange: (String) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSelectSource: (SearchSourceFilter) -> Unit,
    onToggleKeyword: (String) -> Unit,
    onResetFilters: () -> Unit,
    onOpenHadith: (chapterId: String, hadithId: String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOrganizeLists: (HadithTreasure) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasActiveFilters = uiState.searchQuery.isNotBlank() ||
        uiState.selectedChapterFilter != KunuzUiState.FILTER_ALL_CHAPTERS ||
        uiState.selectedSourceFilter != SearchSourceFilter.ALL ||
        uiState.activeKeywords.isNotEmpty()

    val groupedByChapter = remember(filteredResults) {
        filteredResults.groupBy { it.chapterId }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "search_header") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.search_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (hasActiveFilters) {
                            TextButton(
                                onClick = onResetFilters,
                                modifier = Modifier.testTag("reset_search_filters_button")
                            ) {
                                Text(stringResource(R.string.reset_filters))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text(stringResource(R.string.search_placeholder)) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.clear_search)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input_field")
                    )

                    // Quick Topic Keyword Filters
                    Text(
                        text = stringResource(R.string.filter_keywords_heading),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(KunuzUiState.SUGGESTED_KEYWORDS, key = { it }) { keyword ->
                            FilterChip(
                                selected = keyword in uiState.activeKeywords,
                                onClick = { onToggleKeyword(keyword) },
                                label = { Text(keyword) },
                                modifier = Modifier.testTag("keyword_chip_$keyword")
                            )
                        }
                    }

                    // Source & Practice Categorization
                    Text(
                        text = stringResource(R.string.filter_source_heading),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val sourceItems = listOf(
                        SearchSourceFilter.ALL to R.string.filter_source_all,
                        SearchSourceFilter.BUKHARI to R.string.filter_source_bukhari,
                        SearchSourceFilter.MUSLIM to R.string.filter_source_muslim,
                        SearchSourceFilter.TIRMIDHI to R.string.filter_source_tirmidhi,
                        SearchSourceFilter.ABU_DAWUD to R.string.filter_source_abudawud,
                        SearchSourceFilter.DHIKR_ONLY to R.string.filter_countable
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sourceItems, key = { it.first.key }) { (filter, labelRes) ->
                            FilterChip(
                                selected = uiState.selectedSourceFilter == filter,
                                onClick = { onSelectSource(filter) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier.testTag("source_chip_${filter.key}")
                            )
                        }
                    }

                    // Chapter Categorization
                    Text(
                        text = stringResource(R.string.filter_chapter_heading),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item(key = "all_chapters") {
                            FilterChip(
                                selected = uiState.selectedChapterFilter == KunuzUiState.FILTER_ALL_CHAPTERS,
                                onClick = { onSelectChapter(KunuzUiState.FILTER_ALL_CHAPTERS) },
                                label = { Text(stringResource(R.string.filter_all)) },
                                modifier = Modifier.testTag("chapter_chip_all")
                            )
                        }
                        items(uiState.chapters, key = { it.id }) { chapter ->
                            FilterChip(
                                selected = uiState.selectedChapterFilter == chapter.id,
                                onClick = { onSelectChapter(chapter.id) },
                                label = { Text(chapter.titleEn, maxLines = 1) },
                                modifier = Modifier.testTag("chapter_chip_${chapter.id}")
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.search_results_count, filteredResults.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (filteredResults.isEmpty()) {
                item(key = "search_empty") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = stringResource(R.string.search_empty_title),
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = stringResource(R.string.search_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (hasActiveFilters) {
                                TextButton(onClick = onResetFilters) {
                                    Text(stringResource(R.string.reset_filters))
                                }
                            }
                        }
                    }
                }
            } else {
                groupedByChapter.forEach { (chapterId, itemsInChapter) ->
                    val chapter = KunuzBookCatalog.chapterById(chapterId)
                    if (chapter != null) {
                        item(key = "group_${chapter.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, start = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = chapter.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = chapter.titleAr,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 14.sp
                                    ),
                                    color = LocalKunuzColors.current.goldAccent
                                )
                            }
                        }
                    }

                    items(itemsInChapter, key = { it.id }) { hadith ->
                        SearchResultCard(
                            hadith = hadith,
                            isBookmarked = hadith.id in uiState.bookmarkedIds,
                            listCount = uiState.listsForHadith(hadith.id).size,
                            onClick = { onOpenHadith(hadith.chapterId, hadith.id) },
                            onToggleBookmark = { onToggleBookmark(hadith.id) },
                            onOrganizeLists = { onOrganizeLists(hadith) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    hadith: HadithTreasure,
    isBookmarked: Boolean,
    listCount: Int,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOrganizeLists: () -> Unit
) {
    val kunuzColors = LocalKunuzColors.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = kunuzColors.cardSurface,
        border = BorderStroke(1.dp, kunuzColors.subtleDivider.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("search_result_${hadith.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RubElHizbBadge(number = hadith.numberInBook, size = 36.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hadith.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${hadith.source} • ${hadith.grade}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onOrganizeLists) {
                    Icon(
                        imageVector = Icons.Outlined.PlaylistAdd,
                        contentDescription = stringResource(R.string.organize_lists),
                        tint = if (listCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.bookmark_action),
                        tint = if (isBookmarked) kunuzColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = hadith.arabicText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 30.sp
                    ),
                    color = kunuzColors.arabicInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = hadith.englishText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
