package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BookmarkCollection
import com.example.model.CollectionAccent
import com.example.model.NotificationSettings
import com.example.model.PersistedBookState
import com.example.model.ReaderPreferences
import com.example.model.ScriptMode
import com.example.ui.theme.ReadingTheme
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.kunuzDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kunuz_sunnah_prefs"
)

class ReaderPreferencesRepository(private val context: Context) {

    private object Keys {
        val READING_THEME = stringPreferencesKey("reading_theme")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SCRIPT_MODE = stringPreferencesKey("script_mode")
        val SHOW_REFLECTIONS = booleanPreferencesKey("show_reflections")
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_ids")
        val COLLECTIONS_JSON = stringPreferencesKey("collections_json")
        val READ_IDS = stringSetPreferencesKey("read_ids")
        val LAST_CHAPTER_ID = stringPreferencesKey("last_chapter_id")
        val LAST_HADITH_ID = stringPreferencesKey("last_hadith_id")
        val NOTES_JSON = stringPreferencesKey("notes_json")
        val DHIKR_COUNTS_JSON = stringPreferencesKey("dhikr_counts_json")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
    }

    val persistedState: Flow<PersistedBookState> = context.kunuzDataStore.data.map { prefs ->
        val rawCollections = prefs[Keys.COLLECTIONS_JSON]
        val collections = if (rawCollections == null) {
            defaultStarterCollections()
        } else {
            decodeCollections(rawCollections)
        }
        PersistedBookState(
            preferences = ReaderPreferences(
                readingTheme = ReadingTheme.fromKey(prefs[Keys.READING_THEME]),
                fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
                scriptMode = ScriptMode.fromKey(prefs[Keys.SCRIPT_MODE]),
                showReflections = prefs[Keys.SHOW_REFLECTIONS] ?: true
            ),
            notificationSettings = NotificationSettings(
                enabled = prefs[Keys.NOTIF_ENABLED] ?: false,
                hour = (prefs[Keys.NOTIF_HOUR] ?: 7).coerceIn(0, 23),
                minute = (prefs[Keys.NOTIF_MINUTE] ?: 0).coerceIn(0, 59)
            ),
            bookmarkedIds = prefs[Keys.BOOKMARKED_IDS] ?: emptySet(),
            collections = collections,
            readIds = prefs[Keys.READ_IDS] ?: emptySet(),
            lastChapterId = prefs[Keys.LAST_CHAPTER_ID],
            lastHadithId = prefs[Keys.LAST_HADITH_ID],
            notes = decodeStringMap(prefs[Keys.NOTES_JSON]),
            dhikrCounts = decodeIntMap(prefs[Keys.DHIKR_COUNTS_JSON])
        )
    }

    suspend fun getNotificationSettingsSnapshot(): NotificationSettings =
        persistedState.first().notificationSettings

    suspend fun setReadingTheme(theme: ReadingTheme) {
        context.kunuzDataStore.edit { it[Keys.READING_THEME] = theme.key }
    }

    suspend fun setFontScale(scale: Float) {
        context.kunuzDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setScriptMode(mode: ScriptMode) {
        context.kunuzDataStore.edit { it[Keys.SCRIPT_MODE] = mode.key }
    }

    suspend fun setShowReflections(show: Boolean) {
        context.kunuzDataStore.edit { it[Keys.SHOW_REFLECTIONS] = show }
    }

    suspend fun updateNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.kunuzDataStore.edit { prefs ->
            prefs[Keys.NOTIF_ENABLED] = enabled
            prefs[Keys.NOTIF_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.NOTIF_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun toggleBookmark(hadithId: String) {
        context.kunuzDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
            if (hadithId in current) {
                prefs[Keys.BOOKMARKED_IDS] = current - hadithId
                val updatedLists = currentCollections(prefs).map { list ->
                    if (hadithId in list.hadithIds) list.copy(hadithIds = list.hadithIds - hadithId) else list
                }
                prefs[Keys.COLLECTIONS_JSON] = encodeCollections(updatedLists)
            } else {
                prefs[Keys.BOOKMARKED_IDS] = current + hadithId
            }
        }
    }

    suspend fun createCollection(
        name: String,
        description: String,
        accent: CollectionAccent,
        initialHadithId: String? = null
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        context.kunuzDataStore.edit { prefs ->
            val lists = currentCollections(prefs).toMutableList()
            val newList = BookmarkCollection(
                id = "list_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                description = description.trim(),
                accent = accent,
                hadithIds = if (initialHadithId != null) setOf(initialHadithId) else emptySet()
            )
            lists.add(newList)
            prefs[Keys.COLLECTIONS_JSON] = encodeCollections(lists)
            if (initialHadithId != null) {
                val bookmarks = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
                prefs[Keys.BOOKMARKED_IDS] = bookmarks + initialHadithId
            }
        }
    }

    suspend fun updateCollection(
        collectionId: String,
        name: String,
        description: String,
        accent: CollectionAccent
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        context.kunuzDataStore.edit { prefs ->
            val updated = currentCollections(prefs).map { col ->
                if (col.id == collectionId) {
                    col.copy(
                        name = cleanName,
                        description = description.trim(),
                        accent = accent
                    )
                } else {
                    col
                }
            }
            prefs[Keys.COLLECTIONS_JSON] = encodeCollections(updated)
        }
    }

    suspend fun deleteCollection(collectionId: String) {
        context.kunuzDataStore.edit { prefs ->
            val updated = currentCollections(prefs).filterNot { it.id == collectionId }
            prefs[Keys.COLLECTIONS_JSON] = encodeCollections(updated)
        }
    }

    suspend fun toggleHadithInCollection(hadithId: String, collectionId: String) {
        context.kunuzDataStore.edit { prefs ->
            val lists = currentCollections(prefs)
            var added = false
            val updated = lists.map { col ->
                if (col.id == collectionId) {
                    if (hadithId in col.hadithIds) {
                        col.copy(hadithIds = col.hadithIds - hadithId)
                    } else {
                        added = true
                        col.copy(hadithIds = col.hadithIds + hadithId)
                    }
                } else {
                    col
                }
            }
            prefs[Keys.COLLECTIONS_JSON] = encodeCollections(updated)
            if (added) {
                val currentBookmarks = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
                prefs[Keys.BOOKMARKED_IDS] = currentBookmarks + hadithId
            }
        }
    }

    suspend fun toggleRead(hadithId: String) {
        context.kunuzDataStore.edit { prefs ->
            val current = prefs[Keys.READ_IDS] ?: emptySet()
            prefs[Keys.READ_IDS] = if (hadithId in current) {
                current - hadithId
            } else {
                current + hadithId
            }
        }
    }

    suspend fun markLastPosition(chapterId: String, hadithId: String? = null) {
        context.kunuzDataStore.edit { prefs ->
            prefs[Keys.LAST_CHAPTER_ID] = chapterId
            if (hadithId != null) {
                prefs[Keys.LAST_HADITH_ID] = hadithId
            }
        }
    }

    suspend fun saveNote(hadithId: String, note: String) {
        context.kunuzDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[Keys.NOTES_JSON]).toMutableMap()
            val trimmed = note.trim()
            if (trimmed.isEmpty()) {
                map.remove(hadithId)
            } else {
                map[hadithId] = trimmed
            }
            prefs[Keys.NOTES_JSON] = encodeStringMap(map)
        }
    }

    suspend fun incrementDhikr(hadithId: String, target: Int) {
        context.kunuzDataStore.edit { prefs ->
            val map = decodeIntMap(prefs[Keys.DHIKR_COUNTS_JSON]).toMutableMap()
            val current = map[hadithId] ?: 0
            val next = if (current >= target) target else current + 1
            map[hadithId] = next
            prefs[Keys.DHIKR_COUNTS_JSON] = encodeIntMap(map)
        }
    }

    suspend fun resetDhikr(hadithId: String) {
        context.kunuzDataStore.edit { prefs ->
            val map = decodeIntMap(prefs[Keys.DHIKR_COUNTS_JSON]).toMutableMap()
            map.remove(hadithId)
            prefs[Keys.DHIKR_COUNTS_JSON] = encodeIntMap(map)
        }
    }

    private fun currentCollections(prefs: Preferences): List<BookmarkCollection> {
        val raw = prefs[Keys.COLLECTIONS_JSON]
        return if (raw == null) defaultStarterCollections() else decodeCollections(raw)
    }

    private fun defaultStarterCollections(): List<BookmarkCollection> = listOf(
        BookmarkCollection(
            id = "list_daily_adhkar",
            name = "Morning & Evening",
            description = "Daily remembrances to anchor the heart",
            accent = CollectionAccent.EMERALD,
            hadithIds = emptySet()
        ),
        BookmarkCollection(
            id = "list_heart_softeners",
            name = "Heart Softeners",
            description = "Hadiths to revisit in quiet reflection",
            accent = CollectionAccent.GOLD,
            hadithIds = emptySet()
        )
    )

    private fun decodeCollections(raw: String): List<BookmarkCollection> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val idsArr = obj.optJSONArray("hadithIds")
                    val ids = buildSet {
                        if (idsArr != null) {
                            for (j in 0 until idsArr.length()) {
                                add(idsArr.getString(j))
                            }
                        }
                    }
                    add(
                        BookmarkCollection(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            description = obj.optString("description", ""),
                            accent = CollectionAccent.fromKey(obj.optString("accent")),
                            hadithIds = ids
                        )
                    )
                }
            }
        } catch (_: Exception) {
            defaultStarterCollections()
        }
    }

    private fun encodeCollections(collections: List<BookmarkCollection>): String {
        val arr = JSONArray()
        collections.forEach { col ->
            val obj = JSONObject()
            obj.put("id", col.id)
            obj.put("name", col.name)
            obj.put("description", col.description)
            obj.put("accent", col.accent.key)
            val idsArr = JSONArray()
            col.hadithIds.forEach { idsArr.put(it) }
            obj.put("hadithIds", idsArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optString(key, ""))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optInt(key, 0))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}
