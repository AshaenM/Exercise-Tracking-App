package com.example.exercisetracker

import Exercise
import ExerciseRoomDB
import android.Manifest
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
import android.widget.Button
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date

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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_exercise, container, false)

        exerciseTypesDropdown = view.findViewById(R.id.exercise_types_dropdown)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        durationInput = view.findViewById(R.id.duration_input)
        dateInput = view.findViewById(R.id.date_input)
        notesInput = view.findViewById(R.id.notes_input)
        locationInput = view.findViewById(R.id.location_input)
        saveButton = view.findViewById(R.id.save_button)
        resetButton = view.findViewById(R.id.reset_button)
        try {
            database = ExerciseRoomDB.getDatabase(requireContext())
        } catch (e: Exception) {
            e.printStackTrace() // Log the error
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

        if (!isValidDate(dateInput.text.toString())){
            Toast.makeText(requireContext(), "Please enter a valid date in DD/MM/YYYY format and before today", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun isValidDate(date: String): Boolean {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy")
        dateFormat.isLenient = false

        return try {
            val enteredDate: Date = dateFormat.parse(date) ?: return false
            val today = Date()

            enteredDate.before(today)
        } catch (e: Exception) {
            false
        }
    }

    private fun saveData() {
        try {
            val exercise = Exercise(
                name = exerciseTypesDropdown.selectedItem.toString(),
                duration = durationInput.text.toString(),
                date = dateInput.text.toString(),
                location = locationInput.text.toString(),
                notes = notesInput.text.toString()
            )
            lifecycleScope.launch {
                database.exerciseDao().insert(exercise)
            }
        } catch (e: Exception) {
            e.printStackTrace() // Log the exception
            Toast.makeText(requireContext(), "Failed to save exercise: ${e.message}", Toast.LENGTH_SHORT).show()
        }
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
}
