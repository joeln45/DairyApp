package android.cs.stir.ac.uk.diaryapp.viewmodels

import android.cs.stir.ac.uk.diaryapp.data.DiaryRepository
import android.cs.stir.ac.uk.diaryapp.data.FakeDiaryEntryDao
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.cs.stir.ac.uk.diaryapp.testutil.MainDispatcherRule
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewEntriesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dao: FakeDiaryEntryDao
    private lateinit var repository: DiaryRepository
    private lateinit var viewModel: ViewEntriesViewModel

    @Before
    fun setUp() {
        dao = FakeDiaryEntryDao()
        repository = DiaryRepository(dao)
        viewModel = ViewEntriesViewModel(repository)
    }

    private suspend fun seed(vararg entries: DiaryEntry) {
        repository.saveAll(entries.toList())
    }

    @Test
    fun `entries flow emits all entries when search is blank`() = runTest {
        seed(
            DiaryEntry(date = "01 Jan 2026", content = "first", timestamp = 100),
            DiaryEntry(date = "02 Jan 2026", content = "second", timestamp = 200)
        )

        viewModel.entries.test {
            // initial empty value from stateIn
            awaitItem()
            advanceUntilIdle()
            val list = expectMostRecentItem()
            assertEquals(2, list.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search filters by content case-insensitively`() = runTest {
        seed(
            DiaryEntry(date = "01 Jan 2026", content = "Bought groceries", timestamp = 100),
            DiaryEntry(date = "02 Jan 2026", content = "Went hiking", timestamp = 200),
            DiaryEntry(date = "03 Jan 2026", content = "Read a book", timestamp = 300)
        )

        viewModel.entries.test {
            awaitItem()
            advanceUntilIdle()
            expectMostRecentItem()

            viewModel.onSearchChanged("HIKING")
            advanceUntilIdle()
            val filtered = expectMostRecentItem()
            assertEquals(1, filtered.size)
            assertEquals("Went hiking", filtered.first().content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search matches against date too`() = runTest {
        seed(
            DiaryEntry(date = "01 Jan 2026", content = "a", timestamp = 100),
            DiaryEntry(date = "15 Feb 2026", content = "b", timestamp = 200)
        )

        viewModel.entries.test {
            awaitItem()
            advanceUntilIdle()
            expectMostRecentItem()

            viewModel.onSearchChanged("Feb")
            advanceUntilIdle()
            val filtered = expectMostRecentItem()
            assertEquals(1, filtered.size)
            assertEquals("15 Feb 2026", filtered.first().date)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearing search restores full list`() = runTest {
        seed(
            DiaryEntry(date = "01 Jan 2026", content = "alpha", timestamp = 100),
            DiaryEntry(date = "02 Jan 2026", content = "beta", timestamp = 200)
        )

        viewModel.entries.test {
            awaitItem()
            advanceUntilIdle()
            expectMostRecentItem()

            viewModel.onSearchChanged("alpha")
            advanceUntilIdle()
            assertEquals(1, expectMostRecentItem().size)

            viewModel.onSearchChanged("")
            advanceUntilIdle()
            assertEquals(2, expectMostRecentItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `togglePin updates the entrys favorite state`() = runTest {
        seed(DiaryEntry(date = "01 Jan 2026", content = "x", timestamp = 100))
        advanceUntilIdle()

        val saved = firstEntry()
        assertFalse(saved.isFavorite)

        viewModel.togglePin(saved)
        advanceUntilIdle()

        repository.entries.test {
            assertTrue(awaitItem().first().isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `delete removes the entry`() = runTest {
        seed(DiaryEntry(date = "01 Jan 2026", content = "doomed", timestamp = 100))
        advanceUntilIdle()

        viewModel.delete(firstEntry())
        advanceUntilIdle()

        assertEquals(0, repository.count())
    }

    @Test
    fun `updateContent changes content but keeps id`() = runTest {
        seed(DiaryEntry(date = "01 Jan 2026", content = "old", timestamp = 100))
        advanceUntilIdle()
        val saved = firstEntry()
        val originalId = saved.id

        viewModel.updateContent(saved, "new content")
        advanceUntilIdle()

        repository.entries.test {
            val updated = awaitItem().first()
            assertEquals(originalId, updated.id)
            assertEquals("new content", updated.content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    /** Helper: capture the first entry from the current emission. */
    private suspend fun firstEntry(): DiaryEntry {
        var captured: DiaryEntry? = null
        repository.entries.test {
            captured = awaitItem().first()
            cancelAndIgnoreRemainingEvents()
        }
        return captured!!
    }
}
