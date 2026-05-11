package android.cs.stir.ac.uk.diaryapp.data

import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for DiaryRepository against a fake in-memory DAO.
 *
 * No Room, no Android — pure JVM. These run in milliseconds and verify the
 * business contract: save round-trips, toggleFavorite flips the flag, and the
 * Flow re-emits whenever underlying data changes.
 */
class DiaryRepositoryTest {

    private lateinit var dao: FakeDiaryEntryDao
    private lateinit var repository: DiaryRepository

    @Before
    fun setUp() {
        dao = FakeDiaryEntryDao()
        repository = DiaryRepository(dao)
    }

    @Test
    fun `save inserts entry and entries flow emits it`() = runTest {
        repository.entries.test {
            assertEquals(emptyList<DiaryEntry>(), awaitItem())

            repository.save(DiaryEntry(date = "01 Jan 2026", content = "hello"))

            val emitted = awaitItem()
            assertEquals(1, emitted.size)
            assertEquals("hello", emitted.first().content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `saveAll inserts every entry`() = runTest {
        val entries = listOf(
            DiaryEntry(date = "01 Jan 2026", content = "one"),
            DiaryEntry(date = "02 Jan 2026", content = "two"),
            DiaryEntry(date = "03 Jan 2026", content = "three")
        )
        repository.saveAll(entries)

        assertEquals(3, repository.count())
    }

    @Test
    fun `toggleFavorite flips the isFavorite flag`() = runTest {
        repository.save(DiaryEntry(date = "01 Jan 2026", content = "x"))
        val saved = firstEntry()

        repository.toggleFavorite(saved)

        repository.entries.test {
            assertTrue(awaitItem().first().isFavorite)
            cancelAndIgnoreRemainingEvents()
        }

        // Toggle back
        repository.toggleFavorite(firstEntry())

        repository.entries.test {
            assertEquals(false, awaitItem().first().isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `delete removes the entry`() = runTest {
        repository.save(DiaryEntry(date = "01 Jan 2026", content = "x"))
        repository.delete(firstEntry())
        assertEquals(0, repository.count())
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

    @Test
    fun `entries are sorted pinned-first then newest-first`() = runTest {
        repository.save(DiaryEntry(date = "1", content = "old", timestamp = 100))
        repository.save(DiaryEntry(date = "2", content = "newer", timestamp = 200))
        repository.save(DiaryEntry(date = "3", content = "pinned-old", timestamp = 50, isFavorite = true))

        repository.entries.test {
            val list = awaitItem()
            assertEquals("pinned-old", list[0].content)  // pinned wins regardless of timestamp
            assertEquals("newer", list[1].content)
            assertEquals("old", list[2].content)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
