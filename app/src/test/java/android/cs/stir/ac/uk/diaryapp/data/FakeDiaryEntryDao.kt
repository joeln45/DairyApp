package android.cs.stir.ac.uk.diaryapp.data

import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory fake DAO for unit-testing repository + ViewModels on the JVM.
 *
 * Behaves like Room: emits via Flow on every mutation, sorts pinned-first
 * then newest-first. No coroutines / threading nuances — direct list ops.
 */
class FakeDiaryEntryDao : DiaryEntryDao {

    private val state = MutableStateFlow<List<DiaryEntry>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<DiaryEntry>> =
        state.map { list -> list.sortedWith(compareByDescending<DiaryEntry> { it.isFavorite }.thenByDescending { it.timestamp }) }

    override suspend fun getById(id: Long): DiaryEntry? = state.value.firstOrNull { it.id == id }

    override suspend fun insert(entry: DiaryEntry): Long {
        val assigned = if (entry.id == 0L) nextId++ else entry.id
        val toAdd = entry.copy(id = assigned)
        state.value = state.value.filterNot { it.id == assigned } + toAdd
        return assigned
    }

    override suspend fun insertAll(entries: List<DiaryEntry>) {
        entries.forEach { insert(it) }
    }

    override suspend fun update(entry: DiaryEntry) {
        state.value = state.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun delete(entry: DiaryEntry) {
        state.value = state.value.filterNot { it.id == entry.id }
    }

    override suspend fun count(): Int = state.value.size

    override fun observeAllTimestamps(): Flow<List<Long>> =
        state.map { list -> list.map { it.timestamp } }
}
