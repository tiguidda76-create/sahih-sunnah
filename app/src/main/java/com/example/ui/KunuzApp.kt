package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.KunuzBookCatalog
import com.example.model.BookmarkCollection
import com.example.model.HadithTreasure
import com.example.ui.components.CreateOrEditListDialog
import com.example.ui.components.DisplaySettingsSheet
import com.example.ui.components.MorningReminderSheet
import com.example.ui.components.SaveToListsSheet
import com.example.ui.components.StudyNoteDialog
import com.example.ui.screens.ChapterReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WebBookScreen

private const val ROUTE_TREASURES = "treasures"
private const val ROUTE_SEARCH = "search"
private const val ROUTE_SAVED = "saved"
private const val ROUTE_WEB = "web_book"
private const val ROUTE_CHAPTER = "chapter/{chapterId}?focus={focusHadithId}&deepLink={fromDeepLink}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_TREASURES,
        labelRes = R.string.nav_treasures,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_treasures"
    ),
    TopLevelDestination(
        route = ROUTE_SEARCH,
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    TopLevelDestination(
        route = ROUTE_SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved"
    ),
    TopLevelDestination(
        route = ROUTE_WEB,
        labelRes = R.string.nav_web,
        selectedIcon = Icons.Filled.Language,
        unselectedIcon = Icons.Outlined.Language,
        testTag = "nav_web"
    )
)

private fun buildChapterRoute(
    chapterId: String,
    focusHadithId: String? = null,
    fromDeepLink: Boolean = false
): String {
    val focusParam = focusHadithId.orEmpty()
    return "chapter/$chapterId?focus=$focusParam&deepLink=$fromDeepLink"
}

@Composable
fun KunuzApp(
    viewModel: KunuzViewModel,
    pendingDeepLinkHadithId: String?,
    onDeepLinkConsumed: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showDisplaySettings by remember { mutableStateOf(false) }
    var showMorningReminder by remember { mutableStateOf(false) }
    var organizeTargetHadith by remember { mutableStateOf<HadithTreasure?>(null) }
    var noteTargetHadith by remember { mutableStateOf<HadithTreasure?>(null) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var editingCollection by remember { mutableStateOf<BookmarkCollection?>(null) }
    var pendingHadithForNewList by remember { mutableStateOf<String?>(null) }

    fun navigateToChapter(
        chapterId: String,
        focusHadithId: String? = null,
        fromDeepLink: Boolean = false
    ) {
        viewModel.recordChapterOpened(chapterId, focusHadithId)
        navController.navigate(buildChapterRoute(chapterId, focusHadithId, fromDeepLink)) {
            launchSingleTop = true
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Handle morning Hadith notification deep links
    LaunchedEffect(pendingDeepLinkHadithId) {
        if (!pendingDeepLinkHadithId.isNullOrBlank()) {
            val hadith = KunuzBookCatalog.hadithById(pendingDeepLinkHadithId)
            if (hadith != null) {
                navigateToChapter(
                    chapterId = hadith.chapterId,
                    focusHadithId = hadith.id,
                    fromDeepLink = true
                )
            }
            onDeepLinkConsumed()
        }
    }

    val isTopLevelRoute = topLevelDestinations.any { it.route == currentRoute }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_TREASURES
                    ) {
                        composable(ROUTE_TREASURES) {
                            HomeScreen(
                                uiState = uiState,
                                onOpenChapter = { chapterId, focusId ->
                                    navigateToChapter(chapterId, focusId)
                                },
                                onShuffleDaily = viewModel::shuffleDailyTreasure,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenDisplaySettings = { showDisplaySettings = true },
                                onOpenReminderSettings = { showMorningReminder = true }
                            )
                        }

                        composable(ROUTE_SEARCH) {
                            val results = remember(
                                uiState.hadiths,
                                uiState.searchQuery,
                                uiState.selectedChapterFilter,
                                uiState.selectedSourceFilter,
                                uiState.activeKeywords
                            ) {
                                viewModel.filterHadiths(uiState)
                            }
                            SearchScreen(
                                uiState = uiState,
                                filteredResults = results,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSelectChapter = viewModel::selectChapterFilter,
                                onSelectSource = viewModel::selectSourceFilter,
                                onToggleKeyword = viewModel::toggleKeyword,
                                onResetFilters = viewModel::resetSearchFilters,
                                onOpenHadith = { chapterId, hadithId ->
                                    navigateToChapter(chapterId, hadithId)
                                },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOrganizeLists = { organizeTargetHadith = it }
                            )
                        }

                        composable(ROUTE_SAVED) {
                            SavedScreen(
                                uiState = uiState,
                                onOpenHadith = { chapterId, hadithId ->
                                    navigateToChapter(chapterId, hadithId)
                                },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOrganizeLists = { organizeTargetHadith = it },
                                onOpenNoteDialog = { noteTargetHadith = it },
                                onCreateList = {
                                    pendingHadithForNewList = null
                                    editingCollection = null
                                    showCreateListDialog = true
                                },
                                onEditList = { col ->
                                    editingCollection = col
                                    showCreateListDialog = true
                                },
                                onDeleteList = viewModel::deleteCollection,
                                onExploreChapters = { navigateTopLevel(ROUTE_TREASURES) }
                            )
                        }

                        composable(ROUTE_WEB) {
                            WebBookScreen()
                        }

                        composable(
                            route = ROUTE_CHAPTER,
                            arguments = listOf(
                                navArgument("chapterId") { type = NavType.StringType },
                                navArgument("focusHadithId") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                },
                                navArgument("fromDeepLink") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                }
                            )
                        ) { entry ->
                            val chapterId = entry.arguments?.getString("chapterId")
                                ?: KunuzBookCatalog.chapters.first().id
                            val focusId = entry.arguments?.getString("focusHadithId")
                                ?.takeIf { it.isNotBlank() }
                            val fromDeepLink = entry.arguments?.getBoolean("fromDeepLink") ?: false

                            ChapterReaderScreen(
                                chapterId = chapterId,
                                focusHadithId = focusId,
                                fromDeepLink = fromDeepLink,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onNavigateChapter = { nextChapterId ->
                                    viewModel.recordChapterOpened(nextChapterId, null)
                                    navController.navigate(buildChapterRoute(nextChapterId)) {
                                        popUpTo(ROUTE_TREASURES) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                onOpenDisplaySettings = { showDisplaySettings = true },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOrganizeLists = { organizeTargetHadith = it },
                                onToggleRead = viewModel::toggleRead,
                                onOpenNoteDialog = { noteTargetHadith = it },
                                onIncrementDhikr = viewModel::incrementDhikr,
                                onResetDhikr = viewModel::resetDhikr
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDisplaySettings) {
        DisplaySettingsSheet(
            preferences = uiState.preferences,
            onDismiss = { showDisplaySettings = false },
            onSelectTheme = viewModel::setReadingTheme,
            onSelectScript = viewModel::setScriptMode,
            onChangeFontScale = viewModel::setFontScale,
            onToggleReflections = viewModel::setShowReflections
        )
    }

    if (showMorningReminder) {
        MorningReminderSheet(
            settings = uiState.notificationSettings,
            onDismiss = { showMorningReminder = false },
            onUpdateSettings = viewModel::setDailyNotification,
            onSendSampleNotification = viewModel::sendPreviewNotificationNow
        )
    }

    organizeTargetHadith?.let { target ->
        SaveToListsSheet(
            hadithId = target.id,
            hadithTitle = target.titleEn,
            collections = uiState.collections,
            onDismiss = { organizeTargetHadith = null },
            onToggleCollection = { colId ->
                viewModel.toggleHadithInCollection(target.id, colId)
            },
            onOpenCreateList = {
                pendingHadithForNewList = target.id
                editingCollection = null
                organizeTargetHadith = null
                showCreateListDialog = true
            }
        )
    }

    if (showCreateListDialog) {
        CreateOrEditListDialog(
            existingCollection = editingCollection,
            onDismiss = {
                showCreateListDialog = false
                editingCollection = null
                pendingHadithForNewList = null
            },
            onConfirm = { name, description, accent ->
                val existing = editingCollection
                if (existing == null) {
                    viewModel.createCollection(
                        name = name,
                        description = description,
                        accent = accent,
                        initialHadithId = pendingHadithForNewList
                    )
                } else {
                    viewModel.updateCollection(
                        collectionId = existing.id,
                        name = name,
                        description = description,
                        accent = accent
                    )
                }
                showCreateListDialog = false
                editingCollection = null
                pendingHadithForNewList = null
            }
        )
    }

    noteTargetHadith?.let { target ->
        StudyNoteDialog(
            hadithTitle = target.titleEn,
            initialNote = uiState.notes[target.id].orEmpty(),
            onDismiss = { noteTargetHadith = null },
            onSave = { updated ->
                viewModel.saveNote(target.id, updated)
                noteTargetHadith = null
            }
        )
    }
}
