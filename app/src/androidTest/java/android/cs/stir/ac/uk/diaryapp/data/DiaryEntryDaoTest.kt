package android.cs.stir.ac.uk.diaryapp.data

import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test for the Room DAO against a real (in-memory) SQLite db.
 *
 * Why instrumented? Room's generated impl uses Android's SQLite, which doesn't
 * exist on the JVM. We use `inMemoryDatabaseBuilder` so the DB lives in RAM
 * and disappears after the test — no leftover files, no flake from prior runs.
 */
@RunWith(AndroidJUnit4::class)
class DiaryEntryDaoTest {

    private lateinit var db: DiaryDatabase
    private lateinit var dao: DiaryEntryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, DiaryDatabase::class.java)
            .allowMainThreadQueries()  // ok in tests; convenience
            .build()
        dao = db.diaryEntryDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insert_assigns_id_and_increments() = runTest {
        val id1 = dao.insert(DiaryEntry(date = "01 Jan 2026", content = "one"))
        val id2 = dao.insert(DiaryEntry(date = "02 Jan 2026", content = "two"))
        assertTrue(id1 > 0)
        assertTrue(id2 > id1)
    }

    @Test
    fun observeAll_orders_pinned_first_then_newest() = runTest {
        dao.insert(DiaryEntry(date = "1", content = "old", timestamp = 100))
        dao.insert(DiaryEntry(date = "2", content = "new", timestamp = 300))
        dao.insert(DiaryEntry(date = "3", content = "pinned-old", timestamp = 50, isFavorite = true))

        val list = dao.observeAll().first()
        assertEquals("pinned-old", list[0].content)
        assertEquals("new", list[1].content)
        assertEquals("old", list[2].content)
    }

    @Test
    fun update_changes_content_and_keeps_id() = runTest {
        val id = dao.insert(DiaryEntry(date = "01 Jan 2026", content = "before"))
        val original = dao.getById(id)!!

        dao.update(original.copy(content = "after"))

        val updated = dao.getById(id)!!
        assertEquals(id, updated.id)
        assertEquals("after", updated.content)
    }

    @Test
    fun delete_removes_row() = runTest {
        val id = dao.insert(DiaryEntry(date = "01 Jan 2026", content = "doomed"))
        val entry = dao.getById(id)!!

        dao.delete(entry)

        assertNull(dao.getById(id))
        assertEquals(0, dao.count())
    }

    @Test
    fun insertAll_persists_every_entry() = runTest {
        dao.insertAll(
            listOf(
                DiaryEntry(date = "1", content = "a"),
                DiaryEntry(date = "2", content = "b"),
                DiaryEntry(date = "3", content = "c")
            )
        )
        assertEquals(3, dao.count())
    }
}
