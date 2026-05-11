package android.cs.stir.ac.uk.diaryapp.data

import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import kotlinx.coroutines.flow.Flow

/**
 * The single source of truth for diary data.
 *
 * Sits between ViewModels and the DAO. ViewModels never touch Room directly —
 * this gives us one place to add caching, multi-source merging (e.g. cloud
 * sync later), or swap the storage backend without touching the UI.
 *
 * No coroutine scope or threading concerns live here: the DAO's suspend
 * functions handle thread dispatch internally; callers (ViewModels) provide
 * the scope.
 */
class DiaryRepository(private val dao: DiaryEntryDao) {

    /** Live stream of all entries, ordered pinned-first then newest-first. */
    val entries: Flow<List<DiaryEntry>> = dao.observeAll()

    suspend fun save(entry: DiaryEntry): Long = dao.insert(entry)

    suspend fun saveAll(entries: List<DiaryEntry>) = dao.insertAll(entries)

    suspend fun update(entry: DiaryEntry) = dao.update(entry)

    suspend fun delete(entry: DiaryEntry) = dao.delete(entry)

    suspend fun toggleFavorite(entry: DiaryEntry) {
        dao.update(entry.copy(isFavorite = !entry.isFavorite))
    }

    suspend fun count(): Int = dao.count()
}
