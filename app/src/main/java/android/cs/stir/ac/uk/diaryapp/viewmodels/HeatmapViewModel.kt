package android.cs.stir.ac.uk.diaryapp.viewmodels

import android.cs.stir.ac.uk.diaryapp.data.DiaryRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Buckets entries by local-date and emits an 84-cell grid (12 weeks * 7 days)
 * representing the last 12 weeks ending today. The newest day is the last cell.
 */
class HeatmapViewModel(repository: DiaryRepository) : ViewModel() {

    private val countsByDate: StateFlow<Map<LocalDate, Int>> = repository.entries
        .map { entries ->
            entries
                .map {
                    java.time.Instant.ofEpochMilli(it.timestamp)
                        .atZone(ZoneId.systemDefault()).toLocalDate()
                }
                .groupingBy { it }
                .eachCount()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val cells: StateFlow<List<HeatmapCell>> = countsByDate
        .map { counts ->
            val today = LocalDate.now()
            val start = today.minusDays((WEEKS * 7L) - 1)
            (0 until WEEKS * 7).map { offset ->
                val date = start.plusDays(offset.toLong())
                HeatmapCell(date = date, entryCount = counts[date] ?: 0)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Consecutive days with at least one entry, ending today (or yesterday if no entry today). */
    val currentStreak: StateFlow<Int> = countsByDate
        .map { counts ->
            var d = LocalDate.now()
            // If today has no entry, start counting from yesterday so a streak isn't
            // cancelled the moment the user wakes up before writing.
            if ((counts[d] ?: 0) == 0) d = d.minusDays(1)
            var streak = 0
            while ((counts[d] ?: 0) > 0) {
                streak++
                d = d.minusDays(1)
            }
            streak
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    companion object {
        const val WEEKS = 12

        class Factory(private val repository: DiaryRepository) : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(HeatmapViewModel::class.java))
                return HeatmapViewModel(repository) as T
            }
        }
    }
}

data class HeatmapCell(val date: LocalDate, val entryCount: Int) {
    /** Bucket the count into 0..4 for color intensity. */
    fun intensity(): Int = when (entryCount) {
        0 -> 0
        1 -> 1
        2 -> 2
        3 -> 3
        else -> 4
    }
    fun daysAgo(): Long = ChronoUnit.DAYS.between(date, LocalDate.now())
}
