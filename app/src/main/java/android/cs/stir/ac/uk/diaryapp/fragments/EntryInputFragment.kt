package android.cs.stir.ac.uk.diaryapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import android.cs.stir.ac.uk.diaryapp.R
import android.cs.stir.ac.uk.diaryapp.data.DiaryStorage
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.widget.ImageView

// Fragment 2 - writing entries
class EntryInputFragment : Fragment() {

    private lateinit var tvSelectedDate: TextView
    private lateinit var etEntryContent: EditText
    private lateinit var btnClear: Button
    private lateinit var btnSave: Button
    private lateinit var btnAddPhoto: Button
    private lateinit var btnRemovePhoto: Button
    private lateinit var ivSelectedPhoto: ImageView
    private lateinit var diaryStorage: DiaryStorage

    // AI helped me figure out how to add photos into the dairy entry app
    // Store the selected photo URI
    private var selectedPhotoUri: String? = null
    private lateinit var imagePickerLauncher: androidx.activity.result.ActivityResultLauncher<String>
    // Launcher for requesting permissions
    private lateinit var requestPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_entry_input, container, false)

        // find all the views
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate)
        etEntryContent = view.findViewById(R.id.etEntryContent)
        btnClear = view.findViewById(R.id.btnClear)
        btnSave = view.findViewById(R.id.btnSave)
        btnAddPhoto = view.findViewById(R.id.btnAddPhoto)
        btnRemovePhoto = view.findViewById(R.id.btnRemovePhoto)
        ivSelectedPhoto = view.findViewById(R.id.ivSelectedPhoto)

        // Initialize storage
        diaryStorage = DiaryStorage(requireContext())

        // Set up image picker launcher
        setupImagePicker()
        setupPermissionRequest()

        // Load and display date
        loadSelectedDate()

        btnClear.setOnClickListener {
            clearEntry()
        }

        btnSave.setOnClickListener {
            saveEntry()
        }

        btnAddPhoto.setOnClickListener {
            pickImage()
        }

        btnRemovePhoto.setOnClickListener {
            removePhoto()
        }

        return view
    }

    // Used AI help for adding images
    /**
     * Set up the image picker launcher
     * This registers a contract that will be called when user picks an image
     */
    private fun setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.GetContent()
        ) { uri: android.net.Uri? ->
            // This part runs when user picks an image
            if (uri != null) {
                // User selected an image
                selectedPhotoUri = uri.toString()
                displaySelectedPhoto(uri)
                Toast.makeText(requireContext(), getString(R.string.photo_added), Toast.LENGTH_SHORT).show()
            }
        }
    }

    //This handles the result when user grants or denies permission for opening image picker
    private fun setupPermissionRequest() {
        requestPermissionLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted then now open image picker
                imagePickerLauncher.launch("image/*")
            } else {
                // Permission denied
                Toast.makeText(
                    requireContext(),
                    getString(R.string.permission_denied),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    //Launch the image picker to select a photo from gallery. first check for permission in android 13
    private fun pickImage() {
        // Check if we need to request permission
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // for android 13 and above it check for READ_MEDIA_IMAGES permission
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.READ_MEDIA_IMAGES
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already granted can open picker
                imagePickerLauncher.launch("image/*")
            } else {
                // Need to request permission
                requestPermissionLauncher.launch(android.Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            // for ndroid 12 and below it check for READ_EXTERNAL_STORAGE permission
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already grante can open picker
                imagePickerLauncher.launch("image/*")
            } else {
                // Need to request permission
                requestPermissionLauncher.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    //Displays the selected photo in the ImageView
    private fun displaySelectedPhoto(uri: android.net.Uri) {
        // Load the image into the ImageView
        ivSelectedPhoto.setImageURI(uri)

        // Show the photo card
        view?.findViewById<androidx.cardview.widget.CardView>(R.id.photoCard)?.visibility = View.VISIBLE
        btnRemovePhoto.visibility = View.VISIBLE //remove it
    }

    //Remove the selected photo
    private fun removePhoto(showToast: Boolean = true) {
        // Clear the selected photo URI
        selectedPhotoUri = null
        ivSelectedPhoto.setImageURI(null)

        // Hide the photo card
        view?.findViewById<androidx.cardview.widget.CardView>(R.id.photoCard)?.visibility = View.GONE

        // Hide the remove button
        btnRemovePhoto.visibility = View.GONE

        // Only show toast if requested
        if (showToast) {
            Toast.makeText(requireContext(), "Photo removed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadSelectedDate()  // Reload the date every time we switch to this tab
    }

    // Load the date that was selected in Fragment 1
    private fun loadSelectedDate() {
        val sharedPref = requireActivity().getSharedPreferences("DiaryPrefs", android.content.Context.MODE_PRIVATE)
        val selectedDate = sharedPref.getString("selected_date", "No date selected")
        tvSelectedDate.text = "Date: $selectedDate"
    }

    private fun clearEntry() {
        etEntryContent.setText("")

        // Also clear any selected photo
        if (selectedPhotoUri != null) {
            removePhoto()
        }
        Toast.makeText(requireContext(), "Entry cleared", Toast.LENGTH_SHORT).show()
    }

    //Save the diary entry to storage
    private fun saveEntry() {
        val content = etEntryContent.text.toString().trim()

        // Check if content is not empty
        if (content.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.toast_entry_empty), Toast.LENGTH_SHORT).show()
            return
        }

        // Get the selected date
        val sharedPref = requireActivity().getSharedPreferences("DiaryPrefs", android.content.Context.MODE_PRIVATE)
        val selectedDate = sharedPref.getString("selected_date", "No date")

        // Create a DiaryEntry object with photo URI
        val entry = DiaryEntry(
            date = selectedDate ?: "Unknown date",
            content = content,
            photoUri = selectedPhotoUri  // Include the photo URI (can be null)
        )

        // Save to storage
        diaryStorage.saveEntry(entry)

        // Show success message
        Toast.makeText(requireContext(), getString(R.string.toast_entry_saved), Toast.LENGTH_SHORT).show()

        // Clear the input field and photo
        etEntryContent.setText("")
        if (selectedPhotoUri != null) {
            removePhoto(showToast = false)
        }

        // Switch to View Entries tab to show the saved entry
        val viewPager = activity?.findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewPager)
        viewPager?.currentItem = 2
    }
}