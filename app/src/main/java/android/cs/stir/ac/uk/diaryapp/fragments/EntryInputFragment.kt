package android.cs.stir.ac.uk.diaryapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import android.cs.stir.ac.uk.diaryapp.R
import android.cs.stir.ac.uk.diaryapp.data.AppContainer
import android.cs.stir.ac.uk.diaryapp.databinding.FragmentEntryInputBinding
import android.cs.stir.ac.uk.diaryapp.models.Mood
import android.cs.stir.ac.uk.diaryapp.viewmodels.DiaryViewModelFactory
import android.cs.stir.ac.uk.diaryapp.viewmodels.EntryInputViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class EntryInputFragment : Fragment() {

    private var _binding: FragmentEntryInputBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EntryInputViewModel by viewModels {
        DiaryViewModelFactory(AppContainer.repository(requireContext()))
    }

    private lateinit var imagePickerLauncher: androidx.activity.result.ActivityResultLauncher<String>
    private lateinit var requestPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntryInputBinding.inflate(inflater, container, false)

        setupImagePicker()
        setupPermissionRequest()
        loadSelectedDate()

        binding.btnClear.setOnClickListener { clearEntry() }
        binding.btnSave.setOnClickListener { saveEntry() }
        binding.btnAddPhoto.setOnClickListener { pickImage() }
        binding.btnRemovePhoto.setOnClickListener { viewModel.onPhotoSelected(null) }

        binding.tvSelectedDate.setOnClickListener { showDatePicker() }
        setupMoodChips()
        binding.etTags.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                viewModel.onTagsChanged(s?.toString().orEmpty())
            }
        })

        // Push user-typed text into ViewModel so it survives rotation.
        binding.etEntryContent.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val text = s?.toString().orEmpty()
                if (text != viewModel.draftContent.value) viewModel.onContentChanged(text)
            }
        })

        observeViewModel()
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupMoodChips() {
        binding.moodChipGroup.removeAllViews()
        Mood.entries.forEach { mood ->
            val chip = Chip(requireContext()).apply {
                text = "${mood.emoji} ${mood.label}"
                isCheckable = true
                id = View.generateViewId()
                setOnClickListener {
                    // Toggle off if tapped again.
                    val newSelection = if (viewModel.draftMood.value == mood) null else mood
                    viewModel.onMoodSelected(newSelection)
                    isChecked = newSelection == mood
                }
            }
            binding.moodChipGroup.addView(chip)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.draftContent.collect { text ->
                        if (binding.etEntryContent.text.toString() != text) {
                            binding.etEntryContent.setText(text)
                            binding.etEntryContent.setSelection(text.length)
                        }
                    }
                }
                launch {
                    viewModel.draftMood.collect { mood ->
                        // Reflect VM state into chip selection (e.g. on rotation).
                        for (i in 0 until binding.moodChipGroup.childCount) {
                            val chip = binding.moodChipGroup.getChildAt(i) as Chip
                            chip.isChecked = (mood != null && chip.text.toString().endsWith(mood.label))
                        }
                    }
                }
                launch {
                    viewModel.draftTags.collect { tags ->
                        val joined = tags.joinToString(", ")
                        if (binding.etTags.text.toString() != joined) {
                            binding.etTags.setText(joined)
                            binding.etTags.setSelection(joined.length)
                        }
                    }
                }
                launch {
                    viewModel.draftPhotoUri.collect { uri ->
                        if (uri != null) {
                            binding.ivSelectedPhoto.setImageURI(android.net.Uri.parse(uri))
                            binding.photoCard.visibility = View.VISIBLE
                            binding.btnRemovePhoto.visibility = View.VISIBLE
                        } else {
                            binding.ivSelectedPhoto.setImageURI(null)
                            binding.photoCard.visibility = View.GONE
                            binding.btnRemovePhoto.visibility = View.GONE
                        }
                    }
                }
                launch {
                    viewModel.saveEvent.collect { event ->
                        when (event) {
                            EntryInputViewModel.SaveResult.Success -> {
                                Toast.makeText(requireContext(), getString(R.string.toast_entry_saved), Toast.LENGTH_SHORT).show()
                                viewModel.consumeSaveEvent()
                                (activity as? android.cs.stir.ac.uk.diaryapp.MainActivity)
                                    ?.selectTab(R.id.nav_browse)
                            }
                            EntryInputViewModel.SaveResult.Empty -> {
                                Toast.makeText(requireContext(), getString(R.string.toast_entry_empty), Toast.LENGTH_SHORT).show()
                                viewModel.consumeSaveEvent()
                            }
                            null -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.GetContent()
        ) { uri: android.net.Uri? ->
            if (uri != null) {
                viewModel.onPhotoSelected(uri.toString())
                Toast.makeText(requireContext(), getString(R.string.photo_added), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupPermissionRequest() {
        requestPermissionLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) imagePickerLauncher.launch("image/*")
            else Toast.makeText(requireContext(), getString(R.string.permission_denied), Toast.LENGTH_LONG).show()
        }
    }

    private fun pickImage() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(), android.Manifest.permission.READ_MEDIA_IMAGES
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) imagePickerLauncher.launch("image/*")
            else requestPermissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(), android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) imagePickerLauncher.launch("image/*")
            else requestPermissionLauncher.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    override fun onResume() {
        super.onResume()
        loadSelectedDate()
    }

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    private fun loadSelectedDate() {
        val sharedPref = requireActivity().getSharedPreferences("DiaryPrefs", android.content.Context.MODE_PRIVATE)
        val today = dateFormat.format(Calendar.getInstance().time)
        val selectedDate = sharedPref.getString("selected_date", null) ?: today.also {
            sharedPref.edit().putString("selected_date", it).apply()
        }
        binding.tvSelectedDate.text = "📅  $selectedDate  ⌄"
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.change_date))
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        picker.addOnPositiveButtonClickListener { utcMs ->
            // MaterialDatePicker hands back UTC; convert to a calendar in the
            // user's timezone for display.
            val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
                timeInMillis = utcMs + TimeZone.getDefault().getOffset(utcMs)
            }
            val formatted = dateFormat.format(cal.time)
            requireActivity().getSharedPreferences("DiaryPrefs", android.content.Context.MODE_PRIVATE)
                .edit().putString("selected_date", formatted).apply()
            binding.tvSelectedDate.text = "📅  $formatted  ⌄"
        }
        picker.show(parentFragmentManager, "datepicker")
    }

    private fun clearEntry() {
        viewModel.clear()
        Toast.makeText(requireContext(), "Entry cleared", Toast.LENGTH_SHORT).show()
    }

    private fun saveEntry() {
        val sharedPref = requireActivity().getSharedPreferences("DiaryPrefs", android.content.Context.MODE_PRIVATE)
        val date = sharedPref.getString("selected_date", "No date") ?: "Unknown date"
        viewModel.save(date)
    }
}
