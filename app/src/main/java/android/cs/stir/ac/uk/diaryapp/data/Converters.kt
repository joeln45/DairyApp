package android.cs.stir.ac.uk.diaryapp.data

import android.cs.stir.ac.uk.diaryapp.models.Mood
import androidx.room.TypeConverter

/**
 * Tells Room how to persist types it doesn't natively understand.
 *
 * - Mood   → stored as its enum NAME ("HAPPY", "SAD", ...)
 * - List<String> for tags → stored as a single -separated string. We use
 *   the unit-separator control char so user-entered commas don't break parsing.
 */
class Converters {

    @TypeConverter
    fun moodToString(mood: Mood?): String? = mood?.name

    @TypeConverter
    fun stringToMood(name: String?): Mood? = Mood.fromNameOrNull(name)

    @TypeConverter
    fun tagsToString(tags: List<String>?): String =
        tags?.joinToString(SEP).orEmpty()

    @TypeConverter
    fun stringToTags(joined: String?): List<String> =
        if (joined.isNullOrEmpty()) emptyList() else joined.split(SEP)

    companion object {
        private const val SEP = ""  // ASCII unit separator
    }
}
