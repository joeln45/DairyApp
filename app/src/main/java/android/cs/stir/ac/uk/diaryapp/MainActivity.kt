package android.cs.stir.ac.uk.diaryapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import android.cs.stir.ac.uk.diaryapp.data.AppPreferences
import android.cs.stir.ac.uk.diaryapp.databinding.ActivityMainBinding
import android.cs.stir.ac.uk.diaryapp.fragments.EntryInputFragment
import android.cs.stir.ac.uk.diaryapp.fragments.HeatmapFragment
import android.cs.stir.ac.uk.diaryapp.fragments.ViewEntriesFragment
import android.cs.stir.ac.uk.diaryapp.security.BiometricGate
import android.cs.stir.ac.uk.diaryapp.workers.DailyReminderWorker
import com.google.android.material.navigation.NavigationBarView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: AppPreferences

    private var unlocked = false

    // ViewBinding falls back to the View type when the same ID maps to
    // different view classes across configurations (BottomNavigationView on
    // phones, NavigationRailView on tablets). Both extend NavigationBarView,
    // so we cast once and use the common API everywhere.
    private val navBar: NavigationBarView
        get() = binding.bottomNav as NavigationBarView

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        prefs = AppPreferences(this)

        // Edge-to-edge: content paints behind system bars; we add per-edge
        // insets to the AppBar (top) and BottomNav (bottom).
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(binding.appBar) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = sys.top)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(bottom = sys.bottom)
            insets
        }

        if (savedInstanceState == null) {
            switchTo(NAV_WRITE)
        }
        navBar.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_write -> { switchTo(NAV_WRITE); true }
                R.id.nav_browse -> { switchTo(NAV_BROWSE); true }
                R.id.nav_heatmap -> { switchTo(NAV_HEATMAP); true }
                else -> false
            }
        }

        if (prefs.biometricEnabled && BiometricGate.canAuthenticate(this) && !unlocked) {
            binding.fragmentContainer.visibility = View.INVISIBLE
        }

        if (prefs.reminderEnabled) DailyReminderWorker.schedule(this)
    }

    /** Public so fragments (e.g. the FAB on Browse) can request a tab switch. */
    fun selectTab(itemId: Int) {
        navBar.selectedItemId = itemId
    }

    private fun switchTo(tag: String) {
        val fm = supportFragmentManager
        val tx = fm.beginTransaction()

        // Hide whichever is currently showing.
        fm.fragments.forEach { if (it.isVisible) tx.hide(it) }

        // Find or create the target.
        val target = fm.findFragmentByTag(tag) ?: createFragment(tag).also {
            tx.add(R.id.fragmentContainer, it, tag)
        }
        tx.show(target).commit()

        binding.toolbar.title = when (tag) {
            NAV_WRITE -> getString(R.string.nav_write)
            NAV_BROWSE -> getString(R.string.app_name)
            NAV_HEATMAP -> getString(R.string.heatmap_title)
            else -> getString(R.string.app_name)
        }
    }

    private fun createFragment(tag: String): Fragment = when (tag) {
        NAV_WRITE -> EntryInputFragment()
        NAV_BROWSE -> ViewEntriesFragment()
        NAV_HEATMAP -> HeatmapFragment()
        else -> EntryInputFragment()
    }

    override fun onResume() {
        super.onResume()
        if (prefs.biometricEnabled && !unlocked && BiometricGate.canAuthenticate(this)) {
            BiometricGate.prompt(
                activity = this,
                onSuccess = {
                    unlocked = true
                    binding.fragmentContainer.visibility = View.VISIBLE
                },
                onCancel = { finish() }
            )
        } else {
            binding.fragmentContainer.visibility = View.VISIBLE
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_toggle_reminder).isChecked = prefs.reminderEnabled
        menu.findItem(R.id.action_toggle_biometric).isChecked = prefs.biometricEnabled
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_toggle_reminder -> {
                val newValue = !prefs.reminderEnabled
                prefs.reminderEnabled = newValue
                if (newValue) DailyReminderWorker.schedule(this) else DailyReminderWorker.cancel(this)
                Toast.makeText(this, if (newValue) R.string.reminder_enabled else R.string.reminder_disabled, Toast.LENGTH_SHORT).show()
                invalidateOptionsMenu()
                true
            }
            R.id.action_toggle_biometric -> {
                if (!BiometricGate.canAuthenticate(this)) {
                    Toast.makeText(this, R.string.biometric_unavailable, Toast.LENGTH_LONG).show()
                    return true
                }
                val newValue = !prefs.biometricEnabled
                prefs.biometricEnabled = newValue
                Toast.makeText(this, if (newValue) R.string.biometric_enabled else R.string.biometric_disabled, Toast.LENGTH_SHORT).show()
                invalidateOptionsMenu()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        const val NAV_WRITE = "nav_write"
        const val NAV_BROWSE = "nav_browse"
        const val NAV_HEATMAP = "nav_heatmap"
    }
}
