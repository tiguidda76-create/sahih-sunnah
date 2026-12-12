package com.example.model

import com.example.ui.theme.ReadingTheme

enum class ScriptMode(val key: String) {
    BILINGUAL("bilingual"),
    ARABIC_ONLY("arabic"),
    ENGLISH_ONLY("english");

    companion object {
        fun fromKey(key: String?): ScriptMode =
            entries.firstOrNull { it.key == key } ?: BILINGUAL
    }
}

enum class ChapterIconKey {
    DHIKR,
    SALAWAT,
    PARADISE,
    LIFESPAN,
    BLESSINGS,
    CREATION,
    MERCY,
    HEART
}

enum class SearchSourceFilter(val key: String) {
    ALL("all"),
    BUKHARI("bukhari"),
    MUSLIM("muslim"),
    TIRMIDHI("tirmidhi"),
    ABU_DAWUD("abudawud"),
    DHIKR_ONLY("dhikr");
}

enum class CollectionAccent(val key: String, val label: String) {
    EMERALD("emerald", "Emerald"),
    GOLD("gold", "Gold"),
    TERRACOTTA("terracotta", "Terracotta"),
    INDIGO("indigo", "Indigo");

    companion object {
        fun fromKey(key: String?): CollectionAccent =
            entries.firstOrNull { it.key == key } ?: EMERALD
    }
}

data class BookmarkCollection(
    val id: String,
    val name: String,
    val description: String = "",
    val accent: CollectionAccent = CollectionAccent.EMERALD,
    val hadithIds: Set<String> = emptySet()
)

data class NotificationSettings(
    val enabled: Boolean = false,
    val hour: Int = 7,
    val minute: Int = 0
)

data class BookChapter(
    val id: String,
    val number: Int,
    val titleEn: String,
    val titleAr: String,
    val subtitle: String,
    val iconKey: ChapterIconKey
)

data class HadithTreasure(
    val id: String,
    val chapterId: String,
    val numberInBook: Int,
    val titleEn: String,
    val titleAr: String,
    val arabicText: String,
    val englishText: String,
    val narrator: String,
    val source: String,
    val grade: String,
    val treasureReflection: String,
    val dhikrTargetCount: Int? = null,
    val dhikrPhraseAr: String? = null,
    val dhikrPhraseTranslit: String? = null
)

data class ReaderPreferences(
    val readingTheme: ReadingTheme = ReadingTheme.PARCHMENT,
    val fontScale: Float = 1.0f,
    val scriptMode: ScriptMode = ScriptMode.BILINGUAL,
    val showReflections: Boolean = true
)

data class PersistedBookState(
    val preferences: ReaderPreferences = ReaderPreferences(),
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val bookmarkedIds: Set<String> = emptySet(),
    val collections: List<BookmarkCollection> = emptyList(),
    val readIds: Set<String> = emptySet(),
    val lastChapterId: String? = null,
    val lastHadithId: String? = null,
    val notes: Map<String, String> = emptyMap(),
    val dhikrCounts: Map<String, Int> = emptyMap()
)

data class KunuzUiState(
    val chapters: List<BookChapter> = emptyList(),
    val hadiths: List<HadithTreasure> = emptyList(),
    val preferences: ReaderPreferences = ReaderPreferences(),
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val bookmarkedIds: Set<String> = emptySet(),
    val collections: List<BookmarkCollection> = emptyList(),
    val readIds: Set<String> = emptySet(),
    val lastChapterId: String? = null,
    val lastHadithId: String? = null,
    val notes: Map<String, String> = emptyMap(),
    val dhikrCounts: Map<String, Int> = emptyMap(),
    val featuredHadithId: String = "",
    val searchQuery: String = "",
    val selectedChapterFilter: String = FILTER_ALL_CHAPTERS,
    val selectedSourceFilter: SearchSourceFilter = SearchSourceFilter.ALL,
    val activeKeywords: Set<String> = emptySet()
) {
    val totalReadCount: Int get() = readIds.size
    val totalHadithCount: Int get() = hadiths.size

    fun listsForHadith(hadithId: String): List<BookmarkCollection> =
        collections.filter { hadithId in it.hadithIds }

    companion object {
        const val FILTER_ALL_CHAPTERS = "all"
        val SUGGESTED_KEYWORDS: List<String> = listOf(
            "Paradise",
            "Forgive",
            "Angels",
            "Blessings",
            "Prayer",
            "Charity",
            "Hardship",
            "Morning"
        )
    }
}
