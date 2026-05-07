package android.cs.stir.ac.uk.diaryapp.models

/**
 * Data class to represent a single diary entry
 * This is like a blueprint for what information i used for each diary entry
 */
data class DiaryEntry(
    val date: String,      // date of entry
    val content: String,   // text content
    val timestamp: Long = System.currentTimeMillis(),  // When it was created (for sorting)
    val photoUri: String? = null,  // URI path to attached photo
    val isFavorite: Boolean = false  // Whether entry is pinned/favorited
)