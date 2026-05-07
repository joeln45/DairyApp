package android.cs.stir.ac.uk.diaryapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import android.cs.stir.ac.uk.diaryapp.R
import java.text.SimpleDateFormat
import java.util.*

// Fragment 1 - user picks a date here
class DatePickerFragment : Fragment() {

    private lateinit var datePicker: DatePicker // this component is used for this class
    private lateinit var btnProceed: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_date_picker, container, false)

        // Find views by their IDs from XML
        datePicker = view.findViewById(R.id.datePicker)
        btnProceed = view.findViewById(R.id.btnProceed)

        // Set up button click listener
        btnProceed.setOnClickListener {
            onProceedClicked()
        }

        return view
    }

    //Called when the proceed button is clicked
    // then  it formats the date using SimpleDateFormat, saves it to SharedPreferences
    private fun onProceedClicked() {
        // Get the selected date from DatePicker
        val day = datePicker.dayOfMonth
        val month = datePicker.month
        val year = datePicker.year

        // Created a calendar object with the selected date
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)

        // Format the date as a string
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val selectedDate = dateFormat.format(calendar.time)

        // Store the date so Fragment 2 can access it
        saveSelectedDate(selectedDate)

        // Switch to the next tab (Entry Input Fragment)
        val viewPager = activity?.findViewById<ViewPager2>(R.id.viewPager)
        viewPager?.currentItem = 1
    }

    //Save the selected date using SharedPreferences. This allows Fragment 2 to read it later
    private fun saveSelectedDate(date: String) {
        val sharedPref = requireActivity().getSharedPreferences("DiaryPrefs", android.content.Context.MODE_PRIVATE)
        sharedPref.edit().putString("selected_date", date).apply()
    }
}