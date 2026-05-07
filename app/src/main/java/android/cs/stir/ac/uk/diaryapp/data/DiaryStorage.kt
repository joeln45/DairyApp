package android.cs.stir.ac.uk.diaryapp.data

import android.content.Context
import android.content.SharedPreferences
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * This class handles all data storage operations using SharedPreferences
 */
class DiaryStorage(context: Context) {


    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("DiaryPrefs", Context.MODE_PRIVATE)

    // Gson's library converts objects to JSON and vice versa
    private val gson = Gson()

    // Key name for storing our entries list
    private val ENTRIES_KEY = "diary_entries"

    /**
     * Save a new diary entry to storage
     * @param entry The DiaryEntry object to save
     */
    fun saveEntry(entry: DiaryEntry) {
        // Get all existing entries first
        val entries = getAllEntries().toMutableList()

        // Add the new entry to the list
        entries.add(entry)

        // Convert the list to JSON string
        val jsonString = gson.toJson(entries)

        // Save to SharedPreferences
        sharedPreferences.edit().putString(ENTRIES_KEY, jsonString).apply()
    }

    //Retrieve all saved diary entries
    fun getAllEntries(): List<DiaryEntry> {
        // Get the JSON string from SharedPreferences
        val jsonString = sharedPreferences.getString(ENTRIES_KEY, null)

        // If nothing is saved yet, return empty list
        if (jsonString == null) {
            return emptyList()
        }

        // Convert JSON string back to List of DiaryEntry objects
        val type = object : TypeToken<List<DiaryEntry>>() {}.type
        val entries: List<DiaryEntry> = gson.fromJson(jsonString, type)

        // Sort by timestamp, newest first
        return entries.sortedByDescending { it.timestamp }
    }

    //Deletes a specific entry
    fun deleteEntry(entry: DiaryEntry) {
        val entries = getAllEntries().toMutableList()
        entries.remove(entry)
        val jsonString = gson.toJson(entries)
        sharedPreferences.edit().putString(ENTRIES_KEY, jsonString).apply()
    }


    /**
     * Update an existing entry with new content
     * Finds the entry by matching date and timestamp, then replaces it with updated content
     */
    fun updateEntry(oldEntry: DiaryEntry, newContent: String) {
        // Get all current entries from storage
        val entries = getAllEntries().toMutableList()

        // Find the position of the entry we want to update
        // We match by both date and timestamp to ensure we update the correct entry
        val index = entries.indexOfFirst {
            it.date == oldEntry.date && it.timestamp == oldEntry.timestamp
        }

        // If we found the entry (index is not -1), update it
        if (index != -1) {
            // Create a new DiaryEntry with the updated content
            // Keep the same date and timestamp so we know it's the same entry
            val updatedEntry = DiaryEntry(
                date = oldEntry.date,
                content = newContent,
                timestamp = oldEntry.timestamp
            )

            // Replace the old entry with the new one
            entries[index] = updatedEntry

            // Convert the updated list back to JSON and save it
            val jsonString = gson.toJson(entries)
            sharedPreferences.edit().putString(ENTRIES_KEY, jsonString).apply()
        }
    }

    /**
     * Toggle the favorite status of an entry
     * If pinned, unpins it. If not pinned, pins it.
     */
    fun toggleFavorite(entry: DiaryEntry) {
        // Get all current entries
        val entries = getAllEntries().toMutableList()

        // Find the entry we want to toggle
        val index = entries.indexOfFirst {
            it.date == entry.date && it.timestamp == entry.timestamp
        }

        // If we found the entry then i can toggle its favorite status
        if (index != -1) {
            // Create a new entry with toggled favorite status
            val updatedEntry = entry.copy(
                isFavorite = !entry.isFavorite
            )

            // Replace the old entry with the updated one
            entries[index] = updatedEntry

            // Save the updated list back to storage
            val jsonString = gson.toJson(entries)
            sharedPreferences.edit().putString(ENTRIES_KEY, jsonString).apply()
        }
    }
}