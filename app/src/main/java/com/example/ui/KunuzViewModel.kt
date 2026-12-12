package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KunuzBookCatalog
import com.example.data.ReaderPreferencesRepository
import com.example.model.CollectionAccent
import com.example.model.HadithTreasure
import com.example.model.KunuzUiState
import com.example.model.ScriptMode
import com.example.model.SearchSourceFilter
import com.example.notifications.DailyHadithNotifier
import com.example.ui.theme.ReadingTheme
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class SearchFilterState(
    val query: String = "",
    val chapterFilter: String = KunuzUiState.FILTER_ALL_CHAPTERS,
    val sourceFilter: SearchSourceFilter = SearchSourceFilter.ALL,
    val activeKeywords: Set<String> = emptySet()
)

class KunuzViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ReaderPreferencesRepository(appContext)

    private val initialDailyIndex: Int = run {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        dayOfYear % KunuzBookCatalog.hadiths.size
    }

    private val featuredIndex = MutableStateFlow(initialDailyIndex)
    private val searchState = MutableStateFlow(SearchFilterState())

    val uiState: StateFlow<KunuzUiState> = combine(
        repository.persistedState,
        featuredIndex,
        searchState
    ) { persisted, dailyIdx, search ->
        val safeIdx = dailyIdx.mod(KunuzBookCatalog.hadiths.size)
        KunuzUiState(
            chapters = KunuzBookCatalog.chapters,
            hadiths = KunuzBookCatalog.hadiths,
            preferences = persisted.preferences,
            notificationSettings = persisted.notificationSettings,
            bookmarkedIds = persisted.bookmarkedIds,
            collections = persisted.collections,
            readIds = persisted.readIds,
            lastChapterId = persisted.lastChapterId,
            lastHadithId = persisted.lastHadithId,
            notes = persisted.notes,
            dhikrCounts = persisted.dhikrCounts,
            featuredHadithId = KunuzBookCatalog.hadiths[safeIdx].id,
            searchQuery = search.query,
            selectedChapterFilter = search.chapterFilter,
            selectedSourceFilter = search.sourceFilter,
            activeKeywords = search.activeKeywords
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KunuzUiState(
            chapters = KunuzBookCatalog.chapters,
            hadiths = KunuzBookCatalog.hadiths,
            featuredHadithId = KunuzBookCatalog.hadiths[initialDailyIndex].id
        )
    )

    fun shuffleDailyTreasure() {
        val size = KunuzBookCatalog.hadiths.size
        featuredIndex.value = (featuredIndex.value + 1) % size
    }

    fun updateSearchQuery(query: String) {
        searchState.value = searchState.value.copy(query = query)
    }

    fun selectChapterFilter(chapterId: String) {
        searchState.value = searchState.value.copy(chapterFilter = chapterId)
    }

    fun selectSourceFilter(sourceFilter: SearchSourceFilter) {
        searchState.value = searchState.value.copy(sourceFilter = sourceFilter)
    }

    fun toggleKeyword(keyword: String) {
        val current = searchState.value.activeKeywords
        val next = if (keyword in current) current - keyword else current + keyword
        searchState.value = searchState.value.copy(activeKeywords = next)
    }

    fun resetSearchFilters() {
        searchState.value = SearchFilterState()
    }

    fun setReadingTheme(theme: ReadingTheme) {
        viewModelScope.launch { repository.setReadingTheme(theme) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { repository.setFontScale(scale) }
    }

    fun setScriptMode(mode: ScriptMode) {
        viewModelScope.launch { repository.setScriptMode(mode) }
    }

    fun setShowReflections(show: Boolean) {
        viewModelScope.launch { repository.setShowReflections(show) }
    }

    fun setDailyNotification(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateNotificationSettings(enabled, hour, minute)
            if (enabled) {
                DailyHadithNotifier.scheduleDailyMorning(appContext, hour, minute)
            } else {
                DailyHadithNotifier.cancelDailyMorning(appContext)
            }
        }
    }

    fun sendPreviewNotificationNow(): Boolean {
        val featured = KunuzBookCatalog.hadithById(uiState.value.featuredHadithId)
            ?: DailyHadithNotifier.featuredHadithForToday()
        return DailyHadithNotifier.showHadithNotification(appContext, featured)
    }

    fun toggleBookmark(hadithId: String) {
        viewModelScope.launch { repository.toggleBookmark(hadithId) }
    }

    fun createCollection(
        name: String,
        description: String,
        accent: CollectionAccent,
        initialHadithId: String? = null
    ) {
        viewModelScope.launch {
            repository.createCollection(name, description, accent, initialHadithId)
        }
    }

    fun updateCollection(
        collectionId: String,
        name: String,
        description: String,
        accent: CollectionAccent
    ) {
        viewModelScope.launch {
            repository.updateCollection(collectionId, name, description, accent)
        }
    }

    fun deleteCollection(collectionId: String) {
        viewModelScope.launch { repository.deleteCollection(collectionId) }
    }

    fun toggleHadithInCollection(hadithId: String, collectionId: String) {
        viewModelScope.launch { repository.toggleHadithInCollection(hadithId, collectionId) }
    }

    fun toggleRead(hadithId: String) {
        viewModelScope.launch { repository.toggleRead(hadithId) }
    }

    fun recordChapterOpened(chapterId: String, hadithId: String? = null) {
        viewModelScope.launch { repository.markLastPosition(chapterId, hadithId) }
    }

    fun saveNote(hadithId: String, note: String) {
        viewModelScope.launch { repository.saveNote(hadithId, note) }
    }

    fun incrementDhikr(hadithId: String, target: Int) {
        viewModelScope.launch { repository.incrementDhikr(hadithId, target) }
    }

    fun resetDhikr(hadithId: String) {
        viewModelScope.launch { repository.resetDhikr(hadithId) }
    }

    fun filterHadiths(state: KunuzUiState): List<HadithTreasure> {
        val byChapter = if (state.selectedChapterFilter == KunuzUiState.FILTER_ALL_CHAPTERS) {
            state.hadiths
        } else {
            state.hadiths.filter { it.chapterId == state.selectedChapterFilter }
        }

        val bySource = when (state.selectedSourceFilter) {
            SearchSourceFilter.ALL -> byChapter
            SearchSourceFilter.BUKHARI -> byChapter.filter { it.source.contains("Bukhari", ignoreCase = true) }
            SearchSourceFilter.MUSLIM -> byChapter.filter { it.source.contains("Muslim", ignoreCase = true) }
            SearchSourceFilter.TIRMIDHI -> byChapter.filter { it.source.contains("Tirmidhi", ignoreCase = true) }
            SearchSourceFilter.ABU_DAWUD -> byChapter.filter { it.source.contains("Dawud", ignoreCase = true) }
            SearchSourceFilter.DHIKR_ONLY -> byChapter.filter { it.dhikrTargetCount != null }
        }

        val queryTokens = state.searchQuery
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        val allTokens = queryTokens + state.activeKeywords.toList()
        if (allTokens.isEmpty()) return bySource

        return bySource.filter { item ->
            val searchableLatin = buildString {
                append(item.titleEn).append(' ')
                append(item.englishText).append(' ')
                append(item.narrator).append(' ')
                append(item.source).append(' ')
                append(item.grade).append(' ')
                append(item.treasureReflection).append(' ')
                append(item.dhikrPhraseTranslit.orEmpty())
            }.lowercase()

            val searchableArabic = KunuzBookCatalog.normalizeArabic(
                "${item.titleAr} ${item.arabicText} ${item.dhikrPhraseAr.orEmpty()}"
            )

            allTokens.all { token ->
                val lowerToken = token.lowercase()
                val normalizedArabicToken = KunuzBookCatalog.normalizeArabic(token)
                searchableLatin.contains(lowerToken) ||
                    (normalizedArabicToken.isNotBlank() && searchableArabic.contains(normalizedArabicToken))
            }
        }
    }
}
