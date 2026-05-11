package android.cs.stir.ac.uk.diaryapp.data

import android.content.Context

/**
 * Manual DI container — one place that knows how to build the dependency graph.
 *
 * Replaces what Hilt/Koin would do at this scale. If the graph grows past a
 * handful of objects, switch to a real DI framework.
 */
object AppContainer {

    @Volatile private var cachedRepo: DiaryRepository? = null

    fun repository(context: Context): DiaryRepository {
        return cachedRepo ?: synchronized(this) {
            cachedRepo ?: DiaryRepository(
                DiaryDatabase.getInstance(context).diaryEntryDao()
            ).also { cachedRepo = it }
        }
    }
}
