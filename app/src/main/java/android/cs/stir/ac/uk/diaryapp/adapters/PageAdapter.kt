package android.cs.stir.ac.uk.diaryapp.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import android.cs.stir.ac.uk.diaryapp.fragments.DatePickerFragment
import android.cs.stir.ac.uk.diaryapp.fragments.EntryInputFragment
import android.cs.stir.ac.uk.diaryapp.fragments.ViewEntriesFragment

// Adapter  manages the 3 fragments in our ViewPager2
class PageAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) { //it extends FragmentStateAdapter

    //Tell ViewPager2 how many fragments we have
    override fun getItemCount(): Int = 3  // We have 3 fragments

    //Create and return the fragment for a given position
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DatePickerFragment()      // First tab: Date selection
            1 -> EntryInputFragment()      // Second tab: Write entry
            2 -> ViewEntriesFragment()     // Third tab: View all entries
            else -> DatePickerFragment()
        }
    }
}