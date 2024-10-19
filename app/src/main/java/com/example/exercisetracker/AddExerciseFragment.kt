package com.example.exercisetracker

import android.Manifest
import android.content.Context
import android.location.Location
import android.location.Geocoder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.util.Locale
import android.content.pm.PackageManager
import android.view.MotionEvent
import android.widget.Button
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import androidx.fragment.app.viewModels
import android.view.inputmethod.InputMethodManager

class AddExerciseFragment : Fragment() {

    private lateinit var exerciseTypesDropdown: Spinner
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private lateinit var durationInput : EditText
    private lateinit var dateInput : EditText
    private lateinit var locationInput: EditText
    private lateinit var notesInput : EditText
    private lateinit var saveButton : Button
    private lateinit var resetButton : Button
    private lateinit var database: ExerciseRoomDB
    private val exerciseViewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory((requireActivity().application as ExerciseTrackerApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_exercise, container, false)
        view.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                if (durationInput.isFocused) {
                    durationInput.clearFocus()
                    hideKeyboard(v)
                }
                if (dateInput.isFocused) {
                    dateInput.clearFocus()
                    hideKeyboard(v)
                }
                if (locationInput.isFocused) {
                    locationInput.clearFocus()
                    hideKeyboard(v)
                }
                if (notesInput.isFocused) {
                    notesInput.clearFocus()
                    hideKeyboard(v)
                }
            }
            false
        }
        exerciseTypesDropdown = view.findViewById(R.id.exercise_types_dropdown)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        durationInput = view.findViewById(R.id.exercise_duration_to_update)
        dateInput = view.findViewById(R.id.date_to_update)
        notesInput = view.findViewById(R.id.notes_to_update)
        locationInput = view.findViewById(R.id.location_to_update)
        saveButton = view.findViewById(R.id.update_button)
        resetButton = view.findViewById(R.id.reset_button)
        try {
            database = ExerciseRoomDB.getDatabase(requireContext())
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Failed to initialize DB: ${e.message}", Toast.LENGTH_SHORT).show()
        }

        saveButton.setOnClickListener{
            if (validateData()){
                saveData()
            }
        }

        resetButton.setOnClickListener{
            resetForm()
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getCurrentLocation()
        }

        setupExerciseTypesDropdown()
        return view
    }

    private fun resetForm() {
        exerciseTypesDropdown.setSelection(0)
        durationInput.text.clear()
        dateInput.text.clear()
        locationInput.text.clear()
        notesInput.text.clear()
    }

    private fun validateData(): Boolean {
        val selectedItem = exerciseTypesDropdown.selectedItem.toString()
        if (selectedItem == "Select Exercise"){
            Toast.makeText(requireContext(), "Please select an exercise type", Toast.LENGTH_SHORT).show()
            return false
        }

        if (durationInput.text.isNullOrEmpty()){
            Toast.makeText(requireContext(), "Please ensure to include the duration", Toast.LENGTH_SHORT).show()
            return false
        }

        if (dateInput.text.isNullOrEmpty()){
            Toast.makeText(requireContext(), "Please ensure to include the date", Toast.LENGTH_SHORT).show()
            return false
        }

        if (!isValidDate(dateInput.text.toString())){
            Toast.makeText(requireContext(), "Please enter a valid date in DD/MM/YYYY format and before today", Toast.LENGTH_SHORT).show()
            return false
        }

        if (locationInput.text.isNullOrEmpty()){
            Toast.makeText(requireContext(), "Please ensure to include the location", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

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

    private fun setupExerciseTypesDropdown() {
        val adapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, resources.getStringArray(R.array.exercise_types)) {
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
                        if (addresses != null) {
                            if (addresses.isNotEmpty()) {
                                val locationName = addresses[0].locality ?: "Location Name Not Found"
                                locationInput.setText(locationName)
                            } else {
                                locationInput.setText(getString(R.string.no_address_found))
                            }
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

    private fun hideKeyboard(view: View) {
        val inputMethodManager = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

}
