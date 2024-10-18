package com.example.exercisetracker

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class UpdateExerciseDetailsActivity : AppCompatActivity() {

    private var exerciseID: Int = 0
    private lateinit var exerciseDetailsHeading: TextView
    private lateinit var exerciseType: Spinner
    private lateinit var exerciseDuration: EditText
    private lateinit var exerciseDate: EditText
    private lateinit var exerciseLocation: EditText
    private lateinit var exerciseNotes: EditText
    private lateinit var updateButton: Button
    private lateinit var resetButton: Button
    private lateinit var backButton: Button
    private val exerciseViewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory((application as ExerciseTrackerApplication).repository)
    }

    private var originalValues: HashMap<String, String> = HashMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_exercise_details)

        // Define your root view
        val rootView = findViewById<View>(R.id.root_layout)
        rootView.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                hideKeyboard(v)
                clearFocus()
            }
            false
        }

        // Initialize UI components
        exerciseDetailsHeading = findViewById(R.id.exercise_details_heading)
        exerciseType = findViewById(R.id.exercise_type_to_update)
        exerciseDuration = findViewById(R.id.exercise_duration_to_update)
        exerciseDate = findViewById(R.id.date_to_update)
        exerciseLocation = findViewById(R.id.location_to_update)
        exerciseNotes = findViewById(R.id.notes_to_update)

        // Load exercise types
        val exerciseTypes = resources.getStringArray(R.array.exercise_types_update)
        val adapter = ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, exerciseTypes).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        exerciseType.adapter = adapter

        // Retrieve passed values
        exerciseID = intent.getIntExtra("Exercise ID", -1)
        val exerciseNumberPassed = intent.getIntExtra("Exercise Number", -1).toString()
        val exerciseTypePassed = intent.getStringExtra("Exercise Type")
        val exerciseDurationPassed = intent.getStringExtra("Exercise Duration")
        val exerciseDatePassed = intent.getStringExtra("Exercise Date")
        val exerciseLocationPassed = intent.getStringExtra("Exercise Location")
        val exerciseNotesPassed = intent.getStringExtra("Exercise Notes")

        // Store original values
        originalValues["duration"] = exerciseDurationPassed ?: ""
        originalValues["date"] = exerciseDatePassed ?: ""
        originalValues["location"] = exerciseLocationPassed ?: ""
        originalValues["notes"] = exerciseNotesPassed ?: ""
        originalValues["type"] = exerciseTypePassed ?: ""

        // Set values to views
        exerciseDetailsHeading.text = "Edit Exercise $exerciseNumberPassed"
        exerciseDuration.setText(exerciseDurationPassed)
        exerciseDate.setText(exerciseDatePassed)
        exerciseLocation.setText(exerciseLocationPassed)
        exerciseNotes.setText(exerciseNotesPassed)
        exerciseTypePassed?.let { setSpinnerSelection(it) }

        updateButton = findViewById(R.id.update_button)
        resetButton = findViewById(R.id.reset_button)
        backButton = findViewById(R.id.back_button)

        // Initially disable buttons
        updateButton.isEnabled = false
        updateButton.setTextColor(ContextCompat.getColor(this, R.color.disabled))
        resetButton.isEnabled = false
        resetButton.setTextColor(ContextCompat.getColor(this, R.color.disabled))


        // Add TextWatchers to EditTexts
        addTextWatchers()

        // Add OnItemSelectedListener to the Spinner
        exerciseType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                checkIfChanged()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }

        setupExerciseTypesDropdown(exerciseTypePassed ?: "")

        // Button click listeners
        updateButton.setOnClickListener {
            if (validateData()){
                updateData()
            }
        }

        resetButton.setOnClickListener {
            resetFields()
        }

        backButton.setOnClickListener {
            finish()
        }
    }


    // Function to add TextWatchers to EditTexts
    private fun addTextWatchers() {
        val editTexts = listOf(exerciseDuration, exerciseDate, exerciseLocation, exerciseNotes)

        for (editText in editTexts) {
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    checkIfChanged()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
    }

    // Function to check if the user has made changes
    private fun checkIfChanged() {
        val currentValues = mapOf(
            "duration" to exerciseDuration.text.toString(),
            "date" to exerciseDate.text.toString(),
            "location" to exerciseLocation.text.toString(),
            "notes" to exerciseNotes.text.toString(),
            "type" to exerciseType.selectedItem.toString()
        )

        // Compare current values with original values
        val hasChanged = originalValues.any { it.value != currentValues[it.key] }
        updateButton.isEnabled = hasChanged
        resetButton.isEnabled = hasChanged
        if (hasChanged){
            updateButton.setTextColor(ContextCompat.getColor(this, R.color.white))
            resetButton.setTextColor(ContextCompat.getColor(this, R.color.white))
        }
        else{
            updateButton.setTextColor(ContextCompat.getColor(this, R.color.disabled))
            resetButton.setTextColor(ContextCompat.getColor(this, R.color.disabled))
        }
    }

    // Function to reset fields
    private fun resetFields() {
        exerciseDuration.setText(originalValues["duration"])
        exerciseDate.setText(originalValues["date"])
        exerciseLocation.setText(originalValues["location"])
        exerciseNotes.setText(originalValues["notes"])
        setSpinnerSelection(originalValues["type"] ?: "")
        updateButton.isEnabled = false
        updateButton.setTextColor(ContextCompat.getColor(this, R.color.disabled))
        resetButton.isEnabled = false
        resetButton.setTextColor(ContextCompat.getColor(this, R.color.disabled))

    }

    // Function to set the spinner selection
    private fun setSpinnerSelection(selectedType: String) {
        val adapter = exerciseType.adapter as ArrayAdapter<*>
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i).toString() == selectedType) {
                exerciseType.setSelection(i)
                break
            }
        }
    }

    private fun setupExerciseTypesDropdown(selectedExerciseType: String) {
        val exerciseTypesArray = resources.getStringArray(R.array.exercise_types_update)

        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, exerciseTypesArray) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.textSize = 24f
                view.setTextColor(ContextCompat.getColor(this@UpdateExerciseDetailsActivity, R.color.white))
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.textSize = 24f
                return view
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        exerciseType.adapter = adapter

        // Set the selection based on the value retrieved from the database
        val selectedPosition = exerciseTypesArray.indexOf(selectedExerciseType)
        if (selectedPosition >= 0) {
            exerciseType.setSelection(selectedPosition)
        }
    }


    // Function to hide the keyboard
    private fun hideKeyboard(view: View) {
        val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    // Function to clear focus
    private fun clearFocus() {
        exerciseDuration.clearFocus()
        exerciseDate.clearFocus()
        exerciseLocation.clearFocus()
        exerciseNotes.clearFocus()
    }

    private fun validateData(): Boolean{
        if (exerciseDuration.getText().toString().isNotEmpty() || exerciseDate.getText().toString().isNotEmpty() || exerciseLocation.getText().toString().isNotEmpty()){
            return true
        }
        return false
    }

    private fun updateData() {
        val updatedExercise = Exercise(
            id = exerciseID,
            name = exerciseType.selectedItem.toString(),
            duration = exerciseDuration.text.toString(),
            date = exerciseDate.text.toString(),
            location = exerciseLocation.text.toString(),
            notes = exerciseNotes.text.toString()
        )
        lifecycleScope.launch {
            exerciseViewModel.update(updatedExercise) // Update the exercise in the ViewModel
            Toast.makeText(this@UpdateExerciseDetailsActivity, "Exercise updated successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
