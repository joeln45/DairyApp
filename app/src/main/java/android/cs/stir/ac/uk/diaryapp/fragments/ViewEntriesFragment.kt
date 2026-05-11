package android.cs.stir.ac.uk.diaryapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import android.cs.stir.ac.uk.diaryapp.R
import android.cs.stir.ac.uk.diaryapp.adapters.DiaryEntryAdapter
import android.cs.stir.ac.uk.diaryapp.adapters.DiaryListItem
import android.cs.stir.ac.uk.diaryapp.data.AppContainer
import android.cs.stir.ac.uk.diaryapp.databinding.FragmentViewEntriesBinding
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.cs.stir.ac.uk.diaryapp.models.Mood
import android.cs.stir.ac.uk.diaryapp.viewmodels.DiaryViewModelFactory
import android.cs.stir.ac.uk.diaryapp.viewmodels.ViewEntriesViewModel
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ViewEntriesFragment : Fragment() {

    private var _binding: FragmentViewEntriesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ViewEntriesViewModel by viewModels {
        DiaryViewModelFactory(AppContainer.repository(requireContext()))
    }

    private lateinit var adapter: DiaryEntryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentViewEntriesBinding.inflate(inflater, container, false)

        adapter = DiaryEntryAdapter(onMenuClick = ::showOptionsMenu)
        binding.entriesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.entriesRecyclerView.adapter = adapter

        binding.fabNewEntry.setOnClickListener {
            (activity as? android.cs.stir.ac.uk.diaryapp.MainActivity)
                ?.selectTab(R.id.nav_write)
        }
        // Shrink FAB on scroll-down, extend on scroll-up — modern FAB behaviour.
        binding.entriesRecyclerView.addOnScrollListener(
            object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                    if (dy > 4) binding.fabNewEntry.shrink()
                    else if (dy < -4) binding.fabNewEntry.extend()
                }
            }
        )

        setupSearch()
        observeState()
        observeFilterChips()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = s?.toString().orEmpty()
                binding.btnClearSearch.visibility = if (query.isEmpty()) View.GONE else View.VISIBLE
                viewModel.onSearchChanged(query)
            }
        })
        binding.btnClearSearch.setOnClickListener { binding.searchEditText.setText("") }
    }

    /**
     * One coroutine, two flows. repeatOnLifecycle stops collecting when the
     * fragment goes off-screen (saves battery) and resumes when it returns.
     */
    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.entries, viewModel.searchQuery) { entries, query ->
                    entries to query
                }.collect { (entries, query) ->
                    renderList(entries, query)
                }
            }
        }
    }

    private fun renderList(entries: List<DiaryEntry>, query: String) {
        // Empty states
        if (entries.isEmpty() && query.isBlank()) {
            binding.tvNoEntries.visibility = View.VISIBLE
            binding.tvNoSearchResults.visibility = View.GONE
            adapter.submitList(emptyList())
            return
        }
        if (entries.isEmpty()) {
            binding.tvNoEntries.visibility = View.GONE
            binding.tvNoSearchResults.visibility = View.VISIBLE
            adapter.submitList(emptyList())
            return
        }
        binding.tvNoEntries.visibility = View.GONE
        binding.tvNoSearchResults.visibility = View.GONE

        val pinned = entries.filter { it.isFavorite }
        val regular = entries.filter { !it.isFavorite }

        val items = buildList<DiaryListItem> {
            if (pinned.isNotEmpty()) {
                add(DiaryListItem.Header(getString(R.string.pinned_section)))
                pinned.forEach { add(DiaryListItem.Entry(it)) }
                if (regular.isNotEmpty()) {
                    add(DiaryListItem.Header(getString(R.string.all_entries_section)))
                }
            }
            regular.forEach { add(DiaryListItem.Entry(it)) }
        }
        adapter.submitList(items)
    }

    /** Builds the filter chip row whenever the available tags change. */
    private fun observeFilterChips() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allTags.collect { tags ->
                    rebuildFilterChips(tags)
                }
            }
        }
    }

    private fun rebuildFilterChips(tags: List<String>) {
        binding.filterChipGroup.removeAllViews()

        // Mood filter chips (each is a toggle).
        Mood.entries.forEach { mood ->
            val chip = Chip(requireContext()).apply {
                text = "${mood.emoji} ${mood.label}"
                isCheckable = true
                isChecked = viewModel.moodFilter.value == mood
                setOnClickListener {
                    val newValue = if (viewModel.moodFilter.value == mood) null else mood
                    viewModel.onMoodFilterChanged(newValue)
                    rebuildFilterChips(tags)  // refresh checked states
                }
            }
            binding.filterChipGroup.addView(chip)
        }

        // Tag filter chips.
        tags.forEach { tag ->
            val chip = Chip(requireContext()).apply {
                text = "#$tag"
                isCheckable = true
                isChecked = viewModel.tagFilter.value.equals(tag, ignoreCase = true)
                setOnClickListener {
                    val newValue = if (viewModel.tagFilter.value.equals(tag, ignoreCase = true)) null else tag
                    viewModel.onTagFilterChanged(newValue)
                    rebuildFilterChips(tags)
                }
            }
            binding.filterChipGroup.addView(chip)
        }
    }

    private fun showOptionsMenu(anchor: View, entry: DiaryEntry) {
        val popup = android.widget.PopupMenu(requireContext(), anchor)
        popup.menuInflater.inflate(R.menu.entry_options_menu, popup.menu)

        popup.menu.findItem(R.id.menu_pin).title =
            if (entry.isFavorite) getString(R.string.menu_unpin) else getString(R.string.menu_pin)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_pin -> {
                    viewModel.togglePin(entry)
                    Toast.makeText(
                        requireContext(),
                        if (entry.isFavorite) getString(R.string.entry_unpinned)
                        else getString(R.string.entry_pinned),
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
                R.id.menu_edit -> { showEditDialog(entry); true }
                R.id.menu_delete -> { showDeleteDialog(entry); true }
                else -> false
            }
        }
        popup.show()
    }

    private fun showDeleteDialog(entry: DiaryEntry) {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete entry?")
            .setMessage("This will permanently delete the entry from ${entry.date}. This cannot be undone.")
            .setPositiveButton("Delete") { d, _ ->
                viewModel.delete(entry)
                Toast.makeText(requireContext(), "Entry deleted", Toast.LENGTH_SHORT).show()
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .show()
    }

    private fun showEditDialog(entry: DiaryEntry) {
        val view = layoutInflater.inflate(R.layout.dialog_edit_entry, null, false)
        val editText = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.dialogEditText)
        editText.setText(entry.content)
        editText.setSelection(editText.text?.length ?: 0)

        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit entry")
            .setView(view)
            .setPositiveButton("Save") { d, _ ->
                val newContent = editText.text?.toString()?.trim().orEmpty()
                if (newContent.isNotEmpty()) {
                    viewModel.updateContent(entry, newContent)
                    Toast.makeText(requireContext(), "Entry updated", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Entry cannot be empty", Toast.LENGTH_SHORT).show()
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .show()
    }
}
