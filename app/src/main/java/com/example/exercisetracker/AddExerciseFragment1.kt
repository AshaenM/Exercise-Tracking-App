package com.example.exercisetracker

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import java.util.Locale
import android.view.MotionEvent
import android.widget.Button
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import androidx.fragment.app.viewModels
import android.view.inputmethod.InputMethodManager

class AddExerciseFragment1 : Fragment() {

    // UI Components
    private lateinit var exerciseTypesDropdown: Spinner
    private lateinit var durationInput: EditText
    private lateinit var dateInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var notesInput: EditText
    private lateinit var saveButton: Button
    private lateinit var resetButton: Button

    // ViewModel for managing exercise data
    private val exerciseViewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory((requireActivity().application as ExerciseTrackerApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_exercise, container, false)

        // Initialize UI components
        initializeUIComponents(view)

        // Set touch listener to hide keyboard when touching outside input fields
        view.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                hideKeyboardIfFocused(v)
            }
            false
        }

        // Setup buttons
        setupButtonListeners()

        // Populate the exercise types dropdown
        setupExerciseTypesDropdown()

        return view
    }

    // Initialize UI components
    private fun initializeUIComponents(view: View) {
        exerciseTypesDropdown = view.findViewById(R.id.exercise_types_dropdown)
        durationInput = view.findViewById(R.id.exercise_duration_to_update)
        dateInput = view.findViewById(R.id.date_to_update)
        notesInput = view.findViewById(R.id.notes_to_update)
        locationInput = view.findViewById(R.id.location_to_update)
        saveButton = view.findViewById(R.id.update_button)
        resetButton = view.findViewById(R.id.reset_button)
    }

    // Set up button listeners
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

    // Hide keyboard if any of the input fields are focused
    private fun hideKeyboardIfFocused(view: View) {
        if (durationInput.isFocused) {
            durationInput.clearFocus()
        }
        if (dateInput.isFocused) {
            dateInput.clearFocus()
        }
        if (locationInput.isFocused) {
            locationInput.clearFocus()
        }
        if (notesInput.isFocused) {
            notesInput.clearFocus()
        }
        hideKeyboard(view)
    }

    // Reset the form fields
    private fun resetForm() {
        exerciseTypesDropdown.setSelection(0)
        durationInput.text.clear()
        dateInput.text.clear()
        locationInput.text.clear()
        notesInput.text.clear()
    }

    // Validate input data
    private fun validateData(): Boolean {
        val selectedItem = exerciseTypesDropdown.selectedItem.toString()
        if (selectedItem == "Select Exercise") {
            showToast("Please select an exercise type")
            return false
        }

        if (durationInput.text.isNullOrEmpty()) {
            showToast("Please ensure to include the duration")
            return false
        }

        if (dateInput.text.isNullOrEmpty()) {
            showToast("Please ensure to include the date")
            return false
        }

        if (!isValidDate(dateInput.text.toString())) {
            showToast("Please enter a valid date in DD/MM/YYYY format and before today")
            return false
        }

        if (locationInput.text.isNullOrEmpty()) {
            showToast("Please ensure to include the location")
            return false
        }

        return true
    }

    // Check if the date is valid
    private fun isValidDate(date: String): Boolean {
        if (date.length != 10) {
            return false
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        dateFormat.isLenient = false

        return try {
            val enteredDate: Date = dateFormat.parse(date) ?: return false
            val today = Date()
            enteredDate.before(today)
        } catch (e: Exception) {
            false
        }
    }

    // Save exercise data to the ViewModel
    private fun saveData() {
        val exercise = Exercise(
            name = exerciseTypesDropdown.selectedItem.toString(),
            duration = durationInput.text.toString(),
            date = dateInput.text.toString(),
            location = locationInput.text.toString(),
            notes = notesInput.text.toString()
        )
        exerciseViewModel.insert(exercise)
        showToast("Your Exercise has successfully been recorded!")
        resetForm()
    }

    // Set up exercise types dropdown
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

    // Show a toast message
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    // Hide the keyboard
    private fun hideKeyboard(view: View) {
        val inputMethodManager = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
