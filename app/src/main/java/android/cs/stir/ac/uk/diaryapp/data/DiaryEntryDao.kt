package android.cs.stir.ac.uk.diaryapp.data

import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for diary entries.
 *
 * Room generates the implementation at compile time from these annotations.
 * - suspend functions = one-shot calls (insert/update/delete) that block a coroutine, not the UI thread
 * - Flow<List<...>> = a hot stream the UI subscribes to; emits a fresh list whenever the table changes
 */
@Dao
interface DiaryEntryDao {

    @Query("SELECT * FROM diary_entries ORDER BY isFavorite DESC, timestamp DESC")
    fun observeAll(): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE id = :id")
    suspend fun getById(id: Long): DiaryEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DiaryEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<DiaryEntry>)

    @Update
    suspend fun update(entry: DiaryEntry)

    @Delete
    suspend fun delete(entry: DiaryEntry)

    @Query("SELECT COUNT(*) FROM diary_entries")
    suspend fun count(): Int

    /** All entries with their timestamp — used by the heatmap to bucket per day. */
    @Query("SELECT timestamp FROM diary_entries")
    fun observeAllTimestamps(): Flow<List<Long>>
}
