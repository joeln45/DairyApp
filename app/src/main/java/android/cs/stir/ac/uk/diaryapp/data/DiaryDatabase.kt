package android.cs.stir.ac.uk.diaryapp.data

import android.content.Context
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * The Room database — the single point of access to the on-device SQLite file.
 *
 * - @Database lists every entity (table) and the schema version. Bumping `version`
 *   without providing a Migration crashes; for now we use destructive migrations
 *   in dev so schema changes don't brick old test installs.
 * - The companion object enforces a single shared instance (classic singleton),
 *   because constructing a new Room instance per call leaks resources and
 *   breaks the Flow observation model.
 */
@Database(
    entities = [DiaryEntry::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DiaryDatabase : RoomDatabase() {

    abstract fun diaryEntryDao(): DiaryEntryDao

    companion object {
        @Volatile private var INSTANCE: DiaryDatabase? = null

        fun getInstance(context: Context): DiaryDatabase {
            // Double-checked locking: cheap read, lock only on first init.
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DiaryDatabase::class.java,
                    "diary.db"
                )
                    .fallbackToDestructiveMigration() // dev-friendly; revisit before shipping
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
