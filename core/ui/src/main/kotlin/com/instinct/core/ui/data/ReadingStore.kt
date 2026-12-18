package com.instinct.core.ui.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readingDataStore by preferencesDataStore(name = "rawi_reading")

/**
 * The one place progress and preferences live: DataStore on disk, read as a Flow.
 * Closing the app and opening it again reads the same values back.
 */
class ReadingStore(private val context: Context) {

    private object Keys {
        val accountName = stringPreferencesKey("account_name")
        val appearance = stringPreferencesKey("appearance")
        val language = stringPreferencesKey("language")
        val bookSettings = stringSetPreferencesKey("book_settings")
        val lastBook = stringPreferencesKey("last_book")
        val lastPage = intPreferencesKey("last_page")
        val lastPageCount = intPreferencesKey("last_page_count")
        val fontStep = intPreferencesKey("font_step")
        val lineStep = intPreferencesKey("line_step")
        val justify = booleanPreferencesKey("justify")
        val bold = booleanPreferencesKey("bold")
        val sansReading = booleanPreferencesKey("sans_reading")
        val audioButtons = booleanPreferencesKey("audio_buttons")
        val speechRate = floatPreferencesKey("speech_rate")
        val shelves = stringSetPreferencesKey("shelves")
        val added = stringSetPreferencesKey("added")
        val highlights = stringSetPreferencesKey("highlights")
        val bookmarks = stringSetPreferencesKey("bookmarks")
        val ratings = stringSetPreferencesKey("ratings")
        val notes = stringSetPreferencesKey("notes")
    }

    val state: Flow<ReadingState> = context.readingDataStore.data.map { prefs ->
        val shelves = prefs[Keys.shelves].orEmpty()
            .mapNotNull { entry -> entry.split('=').takeIf { it.size == 2 }?.let { it[0] to it[1] } }
            .toMap()
        ReadingState(
            accountName = prefs[Keys.accountName].orEmpty(),
            appearance = prefs[Keys.appearance] ?: "paper",
            language = prefs[Keys.language] ?: "ar",
            bookSettings = prefs[Keys.bookSettings].orEmpty()
                .mapNotNull { entry -> entry.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }
                .toMap(),
            lastBookId = prefs[Keys.lastBook],
            lastPage = prefs[Keys.lastPage] ?: 0,
            lastPageCount = prefs[Keys.lastPageCount] ?: 0,
            fontStep = prefs[Keys.fontStep] ?: 2,
            lineStep = prefs[Keys.lineStep] ?: 1,
            justify = prefs[Keys.justify] ?: true,
            bold = prefs[Keys.bold] ?: false,
            sansReading = prefs[Keys.sansReading] ?: false,
            audioButtons = prefs[Keys.audioButtons] ?: true,
            speechRate = prefs[Keys.speechRate] ?: 1f,
            shelves = shelves,
            addedBooks = prefs[Keys.added].orEmpty(),
            highlights = prefs[Keys.highlights].orEmpty().mapNotNull(Highlight::decode).sortedByDescending { it.savedAt },
            bookmarks = prefs[Keys.bookmarks].orEmpty().mapNotNull(Bookmark::decode).sortedByDescending { it.savedAt },
            ratings = prefs[Keys.ratings].orEmpty().mapNotNull { line ->
                line.split("=", limit = 2).takeIf { it.size == 2 }?.let { it[0] to (it[1].toIntOrNull() ?: 0) }
            }.toMap(),
            notes = prefs[Keys.notes].orEmpty().mapNotNull { line ->
                line.split("=", limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] }
            }.toMap(),
        )
    }

    suspend fun setAccountName(name: String) = edit { it[Keys.accountName] = name.trim() }

    suspend fun setAppearance(value: String) = edit { it[Keys.appearance] = value }

    suspend fun setLanguage(value: String) = edit { it[Keys.language] = value }

    suspend fun setBookSettings(bookId: String, encoded: String) = edit { prefs ->
        prefs[Keys.bookSettings] = prefs[Keys.bookSettings].orEmpty()
            .filterNot { it.startsWith("$bookId=") }.toSet() + "$bookId=$encoded"
    }

    suspend fun setLastPosition(bookId: String, page: Int, pageCount: Int) {
        context.readingDataStore.edit { prefs ->
            prefs[Keys.lastBook] = bookId
            prefs[Keys.lastPage] = page
            prefs[Keys.lastPageCount] = pageCount
        }
    }

    suspend fun setFontStep(step: Int) = edit { it[Keys.fontStep] = step.coerceIn(0, 5) }

    suspend fun setLineStep(step: Int) = edit { it[Keys.lineStep] = step.coerceIn(0, 4) }

    suspend fun setJustify(on: Boolean) = edit { it[Keys.justify] = on }

    suspend fun setBold(on: Boolean) = edit { it[Keys.bold] = on }

    suspend fun setSansReading(on: Boolean) = edit { it[Keys.sansReading] = on }

    suspend fun setAudioButtons(on: Boolean) = edit { it[Keys.audioButtons] = on }

    suspend fun setSpeechRate(rate: Float) = edit { it[Keys.speechRate] = rate.coerceIn(0.5f, 2f) }

    suspend fun setRating(bookId: String, stars: Int) = edit { prefs ->
        prefs[Keys.ratings] = prefs[Keys.ratings].orEmpty().filterNot { it.startsWith("$bookId=") }.toSet() + "$bookId=$stars"
    }

    suspend fun setNote(bookId: String, note: String) = edit { prefs ->
        prefs[Keys.notes] = prefs[Keys.notes].orEmpty().filterNot { it.startsWith("$bookId=") }.toSet() + "$bookId=$note"
    }

    suspend fun addHighlight(line: String) = edit { prefs ->
        prefs[Keys.highlights] = prefs[Keys.highlights].orEmpty() + line
    }

    suspend fun removeHighlight(line: String) = edit { prefs ->
        prefs[Keys.highlights] = prefs[Keys.highlights].orEmpty() - line
    }

    suspend fun addBookmark(line: String) = edit { prefs ->
        prefs[Keys.bookmarks] = prefs[Keys.bookmarks].orEmpty() + line
    }

    suspend fun removeBookmark(line: String) = edit { prefs ->
        prefs[Keys.bookmarks] = prefs[Keys.bookmarks].orEmpty() - line
    }

    suspend fun setShelf(bookId: String, shelf: String) = edit { prefs ->
        val current = prefs[Keys.shelves].orEmpty().filterNot { it.startsWith("$bookId=") }
        prefs[Keys.shelves] = (current + "$bookId=$shelf").toSet()
    }

    suspend fun addBook(bookId: String) = edit { prefs ->
        prefs[Keys.added] = prefs[Keys.added].orEmpty() + bookId
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.readingDataStore.edit { prefs -> block(prefs) }
    }
}
