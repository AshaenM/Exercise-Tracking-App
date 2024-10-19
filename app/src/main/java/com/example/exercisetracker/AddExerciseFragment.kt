package com.example.exercisetracker

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.MotionEvent
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.pm.PackageManager
import android.view.inputmethod.InputMethodManager

class AddExerciseFragment : Fragment() {

    private lateinit var exerciseTypesDropdown: Spinner
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val LOCATION_PERMISSION_REQUEST_CODE = 1 // Request code for location permissions

    // UI elements
    private lateinit var durationInput: EditText
    private lateinit var dateInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var notesInput: EditText
    private lateinit var saveButton: Button
    private lateinit var resetButton: Button

    // Database and ViewModel
    private lateinit var database: ExerciseRoomDB
    private val exerciseViewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory((requireActivity().application as ExerciseTrackerApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_exercise, container, false)

        // Hide keyboard when touching outside EditText fields
        view.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                hideKeyboardIfFocused(durationInput, v)
                hideKeyboardIfFocused(dateInput, v)
                hideKeyboardIfFocused(locationInput, v)
                hideKeyboardIfFocused(notesInput, v)
            }
            false
        }

        // Initialize the UI components
        exerciseTypesDropdown = view.findViewById(R.id.exercise_types_dropdown)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        durationInput = view.findViewById(R.id.exercise_duration_to_update)
        dateInput = view.findViewById(R.id.date_to_update)
        notesInput = view.findViewById(R.id.notes_to_update)
        locationInput = view.findViewById(R.id.location_to_update)
        saveButton = view.findViewById(R.id.update_button)
        resetButton = view.findViewById(R.id.reset_button)

        // Initialize database
        initializeDatabase()

        // Set up button click listeners
        setupButtonListeners()

        // Check for location permissions and get the current location
        requestLocationPermission()

        // Setup the exercise types dropdown
        setupExerciseTypesDropdown()

        return view
    }

    // Helper function to hide keyboard if a view is focused
    private fun hideKeyboardIfFocused(input: EditText, view: View) {
        if (input.isFocused) {
            input.clearFocus()
            hideKeyboard(view)
        }
    }

    // Initialize the database
    private fun initializeDatabase() {
        try {
            database = ExerciseRoomDB.getDatabase(requireContext())
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Failed to initialize DB: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Setup button click listeners
    private fun setupButtonListeners() {
        saveButton.setOnClickListener {
            if (validateData()) {
                saveData()
            }
        }

        resetButton.setOnClickListener {
            resetForm()
        }
    }

    // Request location permissions if not granted
    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getCurrentLocation()
        }
    }

    // Reset the form fields
    private fun resetForm() {
        exerciseTypesDropdown.setSelection(0)
        durationInput.text.clear()
        dateInput.text.clear()
        locationInput.text.clear()
        notesInput.text.clear()
    }

    // Validate input data before saving
    private fun validateData(): Boolean {
        // Check if exercise type is selected
        val selectedItem = exerciseTypesDropdown.selectedItem.toString()
        if (selectedItem == "Select Exercise") {
            Toast.makeText(requireContext(), "Please select an exercise type", Toast.LENGTH_SHORT).show()
            return false
        }

        // Validate other input fields
        if (durationInput.text.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Please ensure to include the duration", Toast.LENGTH_SHORT).show()
            return false
        }
        if (dateInput.text.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Please ensure to include the date", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!isValidDate(dateInput.text.toString())) {
            Toast.makeText(requireContext(), "Please enter a valid date in DD/MM/YYYY format and before today", Toast.LENGTH_SHORT).show()
            return false
        }
        if (locationInput.text.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Please ensure to include the location", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    // Validate date format and check if it is before today
    private fun isValidDate(date: String): Boolean {
        if (date.length != 10) {
            return false
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        dateFormat.isLenient = false

        return try {
            val enteredDate: Date = dateFormat.parse(date) ?: return false
            val today = Date()

            // Ensure the entered date is before today
            enteredDate.before(today)
        } catch (e: Exception) {
            false
        }
    }

    // Save exercise data to the database
    private fun saveData() {
        val exercise = Exercise(
            name = exerciseTypesDropdown.selectedItem.toString(),
            duration = durationInput.text.toString(),
            date = dateInput.text.toString(),
            location = locationInput.text.toString(),
            notes = notesInput.text.toString()
        )
        exerciseViewModel.insert(exercise)
        Toast.makeText(requireContext(), "Your Exercise has successfully been recorded!", Toast.LENGTH_SHORT).show()
        resetForm()
    }

    // Setup the dropdown for exercise types
    private fun setupExerciseTypesDropdown() {
        val adapter = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.exercise_types)
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.textSize = 24f
                view.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.textSize = 24f
                return view
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        exerciseTypesDropdown.adapter = adapter
    }

    // Handle the result of the location permission request
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                locationInput.setText(getString(R.string.permission_denied))
            }
        }
    }

    // Get the current location and display it in the location input field
    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                val latitude = location.latitude
                val longitude = location.longitude
                locationInput.setText(getString(R.string.location_text, latitude, longitude))

                // Reverse Geocoding to get the location name
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(requireContext(), Locale.getDefault())
                    try {
                        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                        if (addresses != null && addresses.isNotEmpty()) {
                            val locationName = addresses[0].locality ?: "Location Name Not Found"
                            locationInput.setText(locationName)
                        } else {
                            locationInput.setText(getString(R.string.no_address_found))
                        }
                    } catch (e: Exception) {
                        locationInput.setText(getString(R.string.geocoder_fail))
                    }
                } else {
                    locationInput.setText(getString(R.string.geocoder_fail))
                }
            } else {
                locationInput.setText(getString(R.string.location_fail))
            }
        }.addOnFailureListener {
            locationInput.setText(getString(R.string.location_fail))
        }
    }

    // Hide the keyboard
    private fun hideKeyboard(view: View) {
        val inputMethodManager = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
