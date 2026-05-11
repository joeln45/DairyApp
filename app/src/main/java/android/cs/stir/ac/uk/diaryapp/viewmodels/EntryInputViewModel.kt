package android.cs.stir.ac.uk.diaryapp.viewmodels

import android.cs.stir.ac.uk.diaryapp.data.DiaryRepository
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.cs.stir.ac.uk.diaryapp.models.Mood
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EntryInputViewModel(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _draftContent = MutableStateFlow("")
    val draftContent: StateFlow<String> = _draftContent.asStateFlow()

    private val _draftPhotoUri = MutableStateFlow<String?>(null)
    val draftPhotoUri: StateFlow<String?> = _draftPhotoUri.asStateFlow()

    private val _draftMood = MutableStateFlow<Mood?>(null)
    val draftMood: StateFlow<Mood?> = _draftMood.asStateFlow()

    private val _draftTags = MutableStateFlow<List<String>>(emptyList())
    val draftTags: StateFlow<List<String>> = _draftTags.asStateFlow()

    private val _saveEvent = MutableStateFlow<SaveResult?>(null)
    val saveEvent: StateFlow<SaveResult?> = _saveEvent.asStateFlow()

    fun onContentChanged(text: String) { _draftContent.value = text }
    fun onPhotoSelected(uri: String?) { _draftPhotoUri.value = uri }
    fun onMoodSelected(mood: Mood?) { _draftMood.value = mood }

    /** Comma-separated tag input — split, trim, drop blanks, dedupe (case-insensitive). */
    fun onTagsChanged(raw: String) {
        _draftTags.value = raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    fun clear() {
        _draftContent.value = ""
        _draftPhotoUri.value = null
        _draftMood.value = null
        _draftTags.value = emptyList()
    }

    fun save(date: String) {
        val content = _draftContent.value.trim()
        if (content.isEmpty()) {
            _saveEvent.value = SaveResult.Empty
            return
        }
        val entry = DiaryEntry(
            date = date,
            content = content,
            photoUri = _draftPhotoUri.value,
            mood = _draftMood.value,
            tags = _draftTags.value
        )
        viewModelScope.launch {
            repository.save(entry)
            clear()
            _saveEvent.value = SaveResult.Success
        }
    }

    fun consumeSaveEvent() { _saveEvent.value = null }

    sealed interface SaveResult {
        data object Success : SaveResult
        data object Empty : SaveResult
    }
}
