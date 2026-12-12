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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KunuzBookCatalog
import com.example.model.BookmarkCollection
import com.example.model.HadithTreasure
import com.example.model.KunuzUiState
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.collectionAccentColor
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalKunuzColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    uiState: KunuzUiState,
    onOpenHadith: (chapterId: String, hadithId: String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOrganizeLists: (HadithTreasure) -> Unit,
    onOpenNoteDialog: (HadithTreasure) -> Unit,
    onCreateList: () -> Unit,
    onEditList: (BookmarkCollection) -> Unit,
    onDeleteList: (String) -> Unit,
    onExploreChapters: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCollectionId by rememberSaveable { mutableStateOf<String?>(null) }

    val activeCollection = remember(selectedCollectionId, uiState.collections) {
        uiState.collections.firstOrNull { it.id == selectedCollectionId }
            ?: uiState.collections.firstOrNull()
    }

    val allBookmarked = remember(uiState.bookmarkedIds, uiState.hadiths) {
        uiState.hadiths.filter { it.id in uiState.bookmarkedIds }
    }
    val notedHadiths = remember(uiState.notes, uiState.hadiths) {
        uiState.hadiths.filter { !uiState.notes[it.id].isNullOrBlank() }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.saved_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                FilledTonalButton(
                    onClick = onCreateList,
                    modifier = Modifier.testTag("saved_new_list_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.create_list))
                }
            }

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("${stringResource(R.string.saved_tab_all)} (${allBookmarked.size})") },
                    modifier = Modifier.testTag("saved_tab_all")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${stringResource(R.string.saved_tab_lists)} (${uiState.collections.size})") },
                    modifier = Modifier.testTag("saved_tab_lists")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("${stringResource(R.string.saved_tab_notes)} (${notedHadiths.size})") },
                    modifier = Modifier.testTag("saved_tab_notes")
                )
            }

            when (selectedTab) {
                0 -> {
                    SavedHadithList(
                        items = allBookmarked,
                        uiState = uiState,
                        emptyTitle = stringResource(R.string.saved_empty_bookmarks_title),
                        emptyBody = stringResource(R.string.saved_empty_bookmarks_body),
                        onOpenHadith = onOpenHadith,
                        onToggleBookmark = onToggleBookmark,
                        onOrganizeLists = onOrganizeLists,
                        onOpenNoteDialog = onOpenNoteDialog,
                        onExploreChapters = onExploreChapters
                    )
                }

                1 -> {
                    CustomListsView(
                        collections = uiState.collections,
                        selectedCollection = activeCollection,
                        uiState = uiState,
                        onSelectCollection = { selectedCollectionId = it.id },
                        onEditCollection = onEditList,
                        onDeleteCollection = onDeleteList,
                        onOpenHadith = onOpenHadith,
                        onToggleBookmark = onToggleBookmark,
                        onOrganizeLists = onOrganizeLists,
                        onOpenNoteDialog = onOpenNoteDialog,
                        onExploreChapters = onExploreChapters
                    )
                }

                else -> {
                    SavedHadithList(
                        items = notedHadiths,
                        uiState = uiState,
                        emptyTitle = stringResource(R.string.saved_empty_notes_title),
                        emptyBody = stringResource(R.string.saved_empty_notes_body),
                        onOpenHadith = onOpenHadith,
                        onToggleBookmark = onToggleBookmark,
                        onOrganizeLists = onOrganizeLists,
                        onOpenNoteDialog = onOpenNoteDialog,
                        onExploreChapters = onExploreChapters
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomListsView(
    collections: List<BookmarkCollection>,
    selectedCollection: BookmarkCollection?,
    uiState: KunuzUiState,
    onSelectCollection: (BookmarkCollection) -> Unit,
    onEditCollection: (BookmarkCollection) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onOpenHadith: (String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOrganizeLists: (HadithTreasure) -> Unit,
    onOpenNoteDialog: (HadithTreasure) -> Unit,
    onExploreChapters: () -> Unit
) {
    val itemsInSelected = remember(selectedCollection, uiState.hadiths) {
        if (selectedCollection == null) emptyList()
        else uiState.hadiths.filter { it.id in selectedCollection.hadithIds }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "collections_carousel") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(collections, key = { it.id }) { collection ->
                    val isSelected = selectedCollection?.id == collection.id
                    val accentColor = collectionAccentColor(collection.accent)
                    Surface(
                        onClick = { onSelectCollection(collection) },
                        shape = MaterialTheme.shapes.large,
                        color = if (isSelected) accentColor.copy(alpha = 0.14f) else LocalKunuzColors.current.cardSurface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accentColor else LocalKunuzColors.current.subtleDivider
                        ),
                        modifier = Modifier
                            .width(210.dp)
                            .testTag("collection_card_${collection.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                                Text(
                                    text = stringResource(R.string.list_item_count, collection.hadithIds.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = collection.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (collection.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = collection.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedCollection != null) {
            item(key = "selected_collection_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedCollection.name,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        if (selectedCollection.description.isNotBlank()) {
                            Text(
                                text = selectedCollection.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(
                            onClick = { onEditCollection(selectedCollection) },
                            modifier = Modifier.testTag("edit_list_${selectedCollection.id}")
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.rename_list_title))
                        }
                        IconButton(
                            onClick = { onDeleteCollection(selectedCollection.id) },
                            modifier = Modifier.testTag("delete_list_${selectedCollection.id}")
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.delete_list_confirm))
                        }
                    }
                }
            }

            if (itemsInSelected.isEmpty()) {
                item(key = "empty_custom_list") {
                    SanctuaryEmptyState(
                        title = stringResource(R.string.saved_empty_list_title),
                        body = stringResource(R.string.saved_empty_list_body),
                        onExplore = onExploreChapters
                    )
                }
            } else {
                items(itemsInSelected, key = { it.id }) { hadith ->
                    SavedHadithRowCard(
                        hadith = hadith,
                        note = uiState.notes[hadith.id],
                        assignedLists = uiState.listsForHadith(hadith.id),
                        onClick = { onOpenHadith(hadith.chapterId, hadith.id) },
                        onToggleBookmark = { onToggleBookmark(hadith.id) },
                        onOrganizeLists = { onOrganizeLists(hadith) },
                        onOpenNote = { onOpenNoteDialog(hadith) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedHadithList(
    items: List<HadithTreasure>,
    uiState: KunuzUiState,
    emptyTitle: String,
    emptyBody: String,
    onOpenHadith: (String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOrganizeLists: (HadithTreasure) -> Unit,
    onOpenNoteDialog: (HadithTreasure) -> Unit,
    onExploreChapters: () -> Unit
) {
    if (items.isEmpty()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                SanctuaryEmptyState(
                    title = emptyTitle,
                    body = emptyBody,
                    onExplore = onExploreChapters
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { hadith ->
                SavedHadithRowCard(
                    hadith = hadith,
                    note = uiState.notes[hadith.id],
                    assignedLists = uiState.listsForHadith(hadith.id),
                    onClick = { onOpenHadith(hadith.chapterId, hadith.id) },
                    onToggleBookmark = { onToggleBookmark(hadith.id) },
                    onOrganizeLists = { onOrganizeLists(hadith) },
                    onOpenNote = { onOpenNoteDialog(hadith) }
                )
            }
        }
    }
}

@Composable
private fun SavedHadithRowCard(
    hadith: HadithTreasure,
    note: String?,
    assignedLists: List<BookmarkCollection>,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOrganizeLists: () -> Unit,
    onOpenNote: () -> Unit
) {
    val kunuzColors = LocalKunuzColors.current
    val chapterTitle = KunuzBookCatalog.chapterById(hadith.chapterId)?.titleEn.orEmpty()

    Surface(
        shape = MaterialTheme.shapes.large,
        color = kunuzColors.cardSurface,
        border = BorderStroke(1.dp, kunuzColors.subtleDivider.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("saved_hadith_${hadith.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RubElHizbBadge(number = hadith.numberInBook, size = 38.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapterTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = hadith.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onOrganizeLists) {
                    Icon(
                        imageVector = Icons.Outlined.PlaylistAdd,
                        contentDescription = stringResource(R.string.organize_lists),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onOpenNote) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = stringResource(R.string.edit_note),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = stringResource(R.string.bookmarked_action),
                        tint = kunuzColors.goldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = hadith.arabicText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp
                ),
                color = kunuzColors.arabicInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = hadith.englishText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (assignedLists.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    assignedLists.forEach { list ->
                        val color = collectionAccentColor(list.accent)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = color.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = list.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (!note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SanctuaryEmptyState(
    title: String,
    body: String,
    onExplore: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = LocalKunuzColors.current.cardSurface,
        border = BorderStroke(1.dp, LocalKunuzColors.current.subtleDivider.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_bookmarks_sanctuary_1797086224247),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onExplore,
                modifier = Modifier.testTag("empty_explore_chapters_button")
            ) {
                Text(stringResource(R.string.explore_chapters))
            }
        }
    }
}
