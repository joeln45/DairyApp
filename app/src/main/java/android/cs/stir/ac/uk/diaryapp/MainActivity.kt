package android.cs.stir.ac.uk.diaryapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import android.cs.stir.ac.uk.diaryapp.adapters.PageAdapter

/**
 * Main Activity that hosts the ViewPager2 and TabLayout
 */
class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var pageAdapter: PageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)

        // Set up the adapter
        pageAdapter = PageAdapter(this)
        viewPager.adapter = pageAdapter

        // Connect TabLayout with ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            // Set tab text based on position
            tab.text = when (position) {
                0 -> getString(R.string.tab_select_date)
                1 -> getString(R.string.tab_write_entry)
                2 -> getString(R.string.tab_view_entries)
                else -> "Tab ${position + 1}"
            }
        }.attach()
    }
}