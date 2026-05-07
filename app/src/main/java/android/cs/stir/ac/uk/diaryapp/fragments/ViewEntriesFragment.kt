package android.cs.stir.ac.uk.diaryapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import android.cs.stir.ac.uk.diaryapp.R
import android.cs.stir.ac.uk.diaryapp.data.DiaryStorage
import androidx.cardview.widget.CardView

import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.widget.EditText
import android.widget.Toast

import android.widget.ImageView

// Fragment 3 - displays all saved entries
class ViewEntriesFragment : Fragment() {

    private lateinit var entriesContainer: LinearLayout
    private lateinit var tvNoEntries: TextView
    private lateinit var tvNoSearchResults: TextView
    private lateinit var searchEditText: EditText
    private lateinit var btnClearSearch: TextView
    private lateinit var diaryStorage: DiaryStorage

    private var allEntries: List<DiaryEntry> = emptyList()
    private var filteredEntries: List<DiaryEntry> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_view_entries, container, false)

        // Initialize views
        entriesContainer = view.findViewById(R.id.entriesContainer)
        tvNoEntries = view.findViewById(R.id.tvNoEntries)
        tvNoSearchResults = view.findViewById(R.id.tvNoSearchResults)
        searchEditText = view.findViewById(R.id.searchEditText)
        btnClearSearch = view.findViewById(R.id.btnClearSearch)

        // Initialize storage
        diaryStorage = DiaryStorage(requireContext())

        // Set up search functionality
        setupSearch()

        // Load and display entries
        loadEntries()

        return view
    }

    /**
     * Set up the search functionality
     * Listens for text changes and filters entries in real-time
     */
    private fun setupSearch() {
        // Added a TextWatcher to listen for text changes in the search field
        searchEditText.addTextChangedListener(object : android.text.TextWatcher {


            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = s.toString()

                // Show/hide the clear button based on whether there's text
                if (query.isEmpty()) {
                    btnClearSearch.visibility = View.GONE
                } else {
                    btnClearSearch.visibility = View.VISIBLE
                }

                // Filter entries based on search query
                filterEntries(query)
            }
        })

        // Set up clear button click listener
        btnClearSearch.setOnClickListener {
            // Clear the search field
            searchEditText.setText("")
        }
    }

    //Filter entries based on search query
    private fun filterEntries(query: String) {
        if (query.isEmpty()) {
            // If search is empty, show all entries
            filteredEntries = allEntries
        } else {
            // works for lowercase or uppercase
            val lowercaseQuery = query.lowercase()

            // Filter entries that match the query
            filteredEntries = allEntries.filter { entry ->
                entry.date.lowercase().contains(lowercaseQuery) ||
                        entry.content.lowercase().contains(lowercaseQuery)
            }
        }

        // Update the displayed entries
        displayFilteredEntries()
    }

    //Display the filtered entries in the UI
    private fun displayFilteredEntries() {
        // Clear the container
        entriesContainer.removeAllViews()

        // Check if we have any entries at all
        if (allEntries.isEmpty()) {
            tvNoEntries.visibility = View.VISIBLE
            tvNoSearchResults.visibility = View.GONE
            return
        }

        // Check if filtered list is empty
        if (filteredEntries.isEmpty()) {
            tvNoEntries.visibility = View.GONE
            tvNoSearchResults.visibility = View.VISIBLE
            return
        }

        // We have entries to display
        tvNoEntries.visibility = View.GONE
        tvNoSearchResults.visibility = View.GONE

        // Separate pinned and regular entries
        val pinnedEntries = filteredEntries.filter { it.isFavorite }
        val regularEntries = filteredEntries.filter { !it.isFavorite }

        // Display pinned entries first
        if (pinnedEntries.isNotEmpty()) {
            val pinnedHeader = createSectionHeader(getString(R.string.pinned_section))
            entriesContainer.addView(pinnedHeader)

            // Add each pinned entry
            pinnedEntries.forEach { entry ->
                val entryCard = createEntryCard(entry)
                entriesContainer.addView(entryCard)
            }

            // If there are also regular entries then add separator
            if (regularEntries.isNotEmpty()) {
                val allEntriesHeader = createSectionHeader(getString(R.string.all_entries_section))
                entriesContainer.addView(allEntriesHeader)
            }
        }

        // Display the non-pinned entries
        regularEntries.forEach { entry ->
            val entryCard = createEntryCard(entry)
            entriesContainer.addView(entryCard)
        }
    }

    //Create a section header for pinned entries and all entries
    private fun createSectionHeader(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_light, null))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(16, 24, 16, 8)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
    }

    //ensures we show updated entries when user comes from Fragment 2
    override fun onResume() {
        super.onResume()
        loadEntries()
    }

    //Load all diary entries from storage
    private fun loadEntries() {
        // Load all entries from storage and store them
        allEntries = diaryStorage.getAllEntries()
        filteredEntries = allEntries
        displayFilteredEntries() // to display
    }

    //Create a card view for displaying a single diary entry
    private fun createEntryCard(entry: DiaryEntry): CardView {
        // Create the main card container
        val cardView = CardView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 16, 16, 16)
            }
            radius = 12f
            cardElevation = 6f
            setCardBackgroundColor(resources.getColor(R.color.card_background, null))
        }

        // Create a vertical layout for the entire card
        val mainLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Create a horizontal layout for text and menu button
        val headerLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Create a vertical layout for date and content (left side)
        val textLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        // Date TextView with star icon for favorites
        val dateView = TextView(requireContext()).apply {
            text = if (entry.isFavorite) {
                "⭐ ${entry.date}"  // added emoji
            } else {
                entry.date
            }
            textSize = 16f
            setTextColor(resources.getColor(R.color.secondary_blue, null))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        // Content TextView
        val contentView = TextView(requireContext()).apply {
            text = entry.content
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_dark, null))
            setPadding(0, 12, 0, 0)
        }

        // Add date and content to text layout
        textLayout.addView(dateView)
        textLayout.addView(contentView)

        // Create the 3-dot menu button (right side)
        val menuButton = TextView(requireContext()).apply {
            text = "⋮"
            textSize = 24f
            setTextColor(resources.getColor(R.color.text_dark, null))
            setPadding(16, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            setOnClickListener {
                showOptionsMenu(it, entry)
            }
        }

        // Add text layout and menu button to header layout
        headerLayout.addView(textLayout)
        headerLayout.addView(menuButton)

        // Add header layout to main layout
        mainLayout.addView(headerLayout)

        // If entry has a photo then  ImageView is added  to display it
        if (entry.photoUri != null) {
            val photoView = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(24, 0, 24, 24)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true  //Maintains aspect ratio
                maxHeight = 600  // max height

                // Load the image from URI
                try {
                    setImageURI(android.net.Uri.parse(entry.photoUri))
                } catch (e: Exception) {
                    // If image fails to load then don't show anything
                    visibility = View.GONE
                }
            }

            mainLayout.addView(photoView)
        }

        // Add main layout to card
        cardView.addView(mainLayout)

        return cardView
    }

    // Show a popup menu with Pin, Edit, and Delete options
    private fun showOptionsMenu(view: View, entry: DiaryEntry) {
        val popupMenu = android.widget.PopupMenu(requireContext(), view)
        popupMenu.menuInflater.inflate(R.menu.entry_options_menu, popupMenu.menu)

        // Update the pin menu item text based on current favorite status
        val pinMenuItem = popupMenu.menu.findItem(R.id.menu_pin)
        if (entry.isFavorite) {
            pinMenuItem.title = getString(R.string.menu_unpin)  // Show "Unpin Entry"
        } else {
            pinMenuItem.title = getString(R.string.menu_pin)    // Show "Pin Entry"
        }

        // Handle menu item clicks
        popupMenu.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_pin -> {
                    // Toggles the favorite status
                    toggleFavorite(entry)
                    true
                }
                R.id.menu_edit -> {
                    showEditDialog(entry)
                    true
                }
                R.id.menu_delete -> {
                    showDeleteDialog(entry)
                    true
                }
                else -> false
            }
        }

        popupMenu.show()
    }

    //Toggle the favorite status of an entry
    private fun toggleFavorite(entry: DiaryEntry) {
        // Toggle in storage
        diaryStorage.toggleFavorite(entry)

        val message = if (entry.isFavorite) {
            getString(R.string.entry_unpinned)  // Was pinned, now unpinned
        } else {
            getString(R.string.entry_pinned)    // Was unpinned, now pinned
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

        // Reload entries to update display
        loadEntries()
    }

    //Show a confirmation message before deleting an entry
    private fun showDeleteDialog(entry: DiaryEntry) {
        // Create an alert dialog builder
        val builder = android.app.AlertDialog.Builder(requireContext())

        // Set the dialog title and message
        builder.setTitle("Delete Entry")
        builder.setMessage("Are you sure you want to delete this?\n\nDate: ${entry.date}\n\nThis cannot be undone.")

        // Add a "Delete" button
        builder.setPositiveButton("Delete") { dialog, _ ->
            diaryStorage.deleteEntry(entry)
            loadEntries()
            Toast.makeText(requireContext(), "Entry deleted", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        // Add a "Cancel" button
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    //Show a dialog to edit an existing diary entry
    private fun showEditDialog(entry: DiaryEntry) {

        val editText = EditText(requireContext()).apply {
            setText(entry.content)  // shows the current text
            hint = "Edit your entry..."
            minLines = 5
            maxLines = 10
            setPadding(32, 32, 32, 32)

            // Make text white for better contrast on dark background
            setTextColor(resources.getColor(android.R.color.white, null))
            setHintTextColor(resources.getColor(android.R.color.darker_gray, null))
            setSelection(text.length) // the cursor is the end of the message
        }


        // Create the dialog
        val builder = android.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Edit Entry")
        builder.setMessage("Date: ${entry.date}\n")  // Show the date
        builder.setView(editText)

        // Add Save button
        builder.setPositiveButton("Save") { dialog, _ ->
            // Get the text the user entered
            val newContent = editText.text.toString().trim()

            if (newContent.isNotEmpty()) {
                // Update the entry in storage
                diaryStorage.updateEntry(entry, newContent)
                loadEntries()

                // Show success message
                Toast.makeText(requireContext(), "Entry updated", Toast.LENGTH_SHORT).show()
            } else {
                // Show error if user tried to save empty entry
                Toast.makeText(requireContext(), "Entry cannot be empty", Toast.LENGTH_SHORT).show()
            }

            dialog.dismiss()
        }

        // Add Cancel button
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        // Create and show the dialog
        builder.create().show()
    }
}