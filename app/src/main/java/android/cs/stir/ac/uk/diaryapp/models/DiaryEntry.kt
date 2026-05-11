package android.cs.stir.ac.uk.diaryapp.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single diary entry — both the Room @Entity and the domain model.
 */
@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val photoUri: String? = null,
    val isFavorite: Boolean = false,
    val mood: Mood? = null,
    val tags: List<String> = emptyList()
)
