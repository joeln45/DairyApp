package android.cs.stir.ac.uk.diaryapp.viewmodels

import android.cs.stir.ac.uk.diaryapp.data.DiaryRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Builds ViewModels with their dependencies — required because Android's default
 * factory only knows how to build ViewModels with a no-arg constructor, and
 * ours need a DiaryRepository.
 */
class DiaryViewModelFactory(
    private val repository: DiaryRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(EntryInputViewModel::class.java) ->
                EntryInputViewModel(repository) as T
            modelClass.isAssignableFrom(ViewEntriesViewModel::class.java) ->
                ViewEntriesViewModel(repository) as T
            else -> error("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
