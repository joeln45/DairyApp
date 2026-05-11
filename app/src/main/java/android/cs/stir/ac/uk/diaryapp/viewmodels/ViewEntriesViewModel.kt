package android.cs.stir.ac.uk.diaryapp.viewmodels

import android.cs.stir.ac.uk.diaryapp.data.DiaryRepository
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.cs.stir.ac.uk.diaryapp.models.Mood
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ViewEntriesViewModel(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _moodFilter = MutableStateFlow<Mood?>(null)
    val moodFilter: StateFlow<Mood?> = _moodFilter.asStateFlow()

    private val _tagFilter = MutableStateFlow<String?>(null)
    val tagFilter: StateFlow<String?> = _tagFilter.asStateFlow()

    /**
     * Filtered list — re-derived whenever entries OR any of the three filter
     * inputs change. `combine` only takes 5 sources max in the basic overload;
     * we have 4 here so it's fine.
     */
    val entries: StateFlow<List<DiaryEntry>> = combine(
        repository.entries, _searchQuery, _moodFilter, _tagFilter
    ) { all, query, mood, tag ->
        all
            .filter { mood == null || it.mood == mood }
            .filter { tag == null || it.tags.any { t -> t.equals(tag, ignoreCase = true) } }
            .filter { entry ->
                query.isBlank() ||
                    entry.date.lowercase().contains(query.lowercase()) ||
                    entry.content.lowercase().contains(query.lowercase())
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    /** All distinct tags across every entry, sorted — fuels the filter chip row. */
    val allTags: StateFlow<List<String>> = repository.entries
        .map { entries ->
            entries.flatMap { it.tags }.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onSearchChanged(query: String) { _searchQuery.value = query }
    fun onMoodFilterChanged(mood: Mood?) { _moodFilter.value = mood }
    fun onTagFilterChanged(tag: String?) { _tagFilter.value = tag }

    fun togglePin(entry: DiaryEntry) = viewModelScope.launch { repository.toggleFavorite(entry) }
    fun delete(entry: DiaryEntry) = viewModelScope.launch { repository.delete(entry) }
    fun updateContent(entry: DiaryEntry, newContent: String) = viewModelScope.launch {
        repository.update(entry.copy(content = newContent))
    }
}
