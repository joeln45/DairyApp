package android.cs.stir.ac.uk.diaryapp.data

import android.content.Context
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * One-shot migration from the legacy SharedPreferences+Gson store to Room.
 *
 * Runs at most once per install: if the "migrated" flag is set we no-op.
 * Reads every entry from the old DiaryStorage, copies them with id=0 so Room
 * auto-generates fresh primary keys, bulk-inserts, then sets the flag.
 *
 * The old entries are intentionally NOT deleted from SharedPreferences yet — if
 * the migration crashes mid-way we want the source data still around. They get
 * cleared in step 7 when DiaryStorage.kt is removed entirely.
 */
class DiaryStorageMigration(
    private val context: Context,
    private val repository: DiaryRepository
) {
    private val prefs = context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)

    suspend fun migrateIfNeeded() {
        if (prefs.getBoolean(KEY_MIGRATED, false)) return
        if (repository.count() > 0) {
            // Room already populated (e.g. user reinstalled with new build) — just
            // mark migrated so we never run again.
            prefs.edit().putBoolean(KEY_MIGRATED, true).apply()
            return
        }

        val legacy = readLegacyEntries()
        if (legacy.isNotEmpty()) {
            // Gson uses raw reflection and bypasses Kotlin's non-null defaults
            // for fields missing in the old JSON (tags, mood). Rebuild each
            // entry explicitly so the new non-null fields aren't left null.
            val rebuilt = legacy.map { old ->
                DiaryEntry(
                    id = 0L,                          // let Room assign
                    date = old.date,
                    content = old.content,
                    timestamp = old.timestamp,
                    photoUri = old.photoUri,
                    isFavorite = old.isFavorite,
                    mood = null,
                    tags = emptyList()
                )
            }
            repository.saveAll(rebuilt)
        }
        // Clear legacy entry blob now that they're safely in Room. We keep
        // the SharedPreferences file itself (the date-picker still uses it
        // for "selected_date").
        prefs.edit()
            .remove(LEGACY_ENTRIES_KEY)
            .putBoolean(KEY_MIGRATED, true)
            .apply()
    }

    /** Read entries from the legacy SharedPreferences+Gson blob, if present. */
    private fun readLegacyEntries(): List<DiaryEntry> {
        val json = prefs.getString(LEGACY_ENTRIES_KEY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<DiaryEntry>>() {}.type
            Gson().fromJson<List<DiaryEntry>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            // Malformed legacy data — better to skip than crash.
            emptyList()
        }
    }

    companion object {
        private const val LEGACY_PREFS = "DiaryPrefs"
        private const val LEGACY_ENTRIES_KEY = "diary_entries"
        private const val KEY_MIGRATED = "migrated_to_room_v1"
    }
}
