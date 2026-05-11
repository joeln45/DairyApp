package android.cs.stir.ac.uk.diaryapp.viewmodels

import android.cs.stir.ac.uk.diaryapp.data.DiaryRepository
import android.cs.stir.ac.uk.diaryapp.data.FakeDiaryEntryDao
import android.cs.stir.ac.uk.diaryapp.testutil.MainDispatcherRule
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EntryInputViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dao: FakeDiaryEntryDao
    private lateinit var repository: DiaryRepository
    private lateinit var viewModel: EntryInputViewModel

    @Before
    fun setUp() {
        dao = FakeDiaryEntryDao()
        repository = DiaryRepository(dao)
        viewModel = EntryInputViewModel(repository)
    }

    @Test
    fun `initial state is empty draft and no save event`() = runTest {
        assertEquals("", viewModel.draftContent.value)
        assertNull(viewModel.draftPhotoUri.value)
        assertNull(viewModel.saveEvent.value)
    }

    @Test
    fun `onContentChanged updates draftContent`() = runTest {
        viewModel.onContentChanged("Today I learned about ViewModels")
        assertEquals("Today I learned about ViewModels", viewModel.draftContent.value)
    }

    @Test
    fun `save with empty content emits Empty result and does not insert`() = runTest {
        viewModel.save(date = "01 Jan 2026")
        advanceUntilIdle()

        assertEquals(EntryInputViewModel.SaveResult.Empty, viewModel.saveEvent.value)
        assertEquals(0, repository.count())
    }

    @Test
    fun `save with whitespace-only content emits Empty result`() = runTest {
        viewModel.onContentChanged("   \n  ")
        viewModel.save(date = "01 Jan 2026")
        advanceUntilIdle()

        assertEquals(EntryInputViewModel.SaveResult.Empty, viewModel.saveEvent.value)
        assertEquals(0, repository.count())
    }

    @Test
    fun `save with valid content inserts entry and emits Success`() = runTest {
        viewModel.onContentChanged("A real entry")
        viewModel.onPhotoSelected("content://photo/1")
        viewModel.save(date = "01 Jan 2026")
        advanceUntilIdle()

        assertEquals(EntryInputViewModel.SaveResult.Success, viewModel.saveEvent.value)

        repository.entries.test {
            val list = awaitItem()
            assertEquals(1, list.size)
            val saved = list.first()
            assertEquals("A real entry", saved.content)
            assertEquals("01 Jan 2026", saved.date)
            assertEquals("content://photo/1", saved.photoUri)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `save trims surrounding whitespace from content`() = runTest {
        viewModel.onContentChanged("  hello  ")
        viewModel.save(date = "01 Jan 2026")
        advanceUntilIdle()

        repository.entries.test {
            assertEquals("hello", awaitItem().first().content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `successful save clears the draft`() = runTest {
        viewModel.onContentChanged("text")
        viewModel.onPhotoSelected("content://x")
        viewModel.save(date = "01 Jan 2026")
        advanceUntilIdle()

        assertEquals("", viewModel.draftContent.value)
        assertNull(viewModel.draftPhotoUri.value)
    }

    @Test
    fun `clear resets both content and photo`() = runTest {
        viewModel.onContentChanged("text")
        viewModel.onPhotoSelected("content://x")

        viewModel.clear()

        assertEquals("", viewModel.draftContent.value)
        assertNull(viewModel.draftPhotoUri.value)
    }

    @Test
    fun `consumeSaveEvent resets event to null so UI doesnt reshow it`() = runTest {
        viewModel.save(date = "01 Jan 2026") // empty -> Empty event
        advanceUntilIdle()
        assertTrue(viewModel.saveEvent.value is EntryInputViewModel.SaveResult.Empty)

        viewModel.consumeSaveEvent()

        assertNull(viewModel.saveEvent.value)
    }
}
