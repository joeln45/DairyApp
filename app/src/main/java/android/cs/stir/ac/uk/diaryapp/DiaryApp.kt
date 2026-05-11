package android.cs.stir.ac.uk.diaryapp

import android.app.Application
import android.cs.stir.ac.uk.diaryapp.data.AppContainer
import android.cs.stir.ac.uk.diaryapp.data.DiaryStorageMigration
import com.google.android.material.color.DynamicColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Process-level setup. Runs once when the app starts (before MainActivity).
 *
 * Currently does one job: triggers the SharedPreferences → Room migration on
 * a background coroutine so the UI doesn't block on first launch with the new
 * code. Migration is idempotent — safe even if Application.onCreate is called
 * twice (e.g. multi-process scenarios).
 */
class DiaryApp : Application() {

    // Scope tied to the application lifetime. SupervisorJob means a child
    // failure doesn't cancel future launches from this scope.
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        // Material You — pull primary/secondary colors from the user's wallpaper
        // on Android 12+. No-op on older devices, where our static palette wins.
        DynamicColors.applyToActivitiesIfAvailable(this)

        appScope.launch {
            DiaryStorageMigration(
                context = this@DiaryApp,
                repository = AppContainer.repository(this@DiaryApp)
            ).migrateIfNeeded()
        }
    }
}
