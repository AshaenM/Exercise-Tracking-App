package com.example.exercisetracker

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ExerciseDetailsActivity : AppCompatActivity() {

    private lateinit var exerciseDetailsHeading: TextView
    private lateinit var exerciseType: TextView
    private lateinit var exerciseDuration: TextView
    private lateinit var exerciseDate: TextView
    private lateinit var exerciseLocation: TextView
    private lateinit var exerciseNotes: TextView
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise_details)

        // Initialize UI elements
        exerciseDetailsHeading = findViewById(R.id.exercise_details_heading)
        exerciseType = findViewById(R.id.exercise_type_passed)
        exerciseDuration = findViewById(R.id.exercise_duration_passed)
        exerciseDate = findViewById(R.id.exercise_date_passed)
        exerciseLocation = findViewById(R.id.exercise_location_passed)
        exerciseNotes = findViewById(R.id.exercise_notes_passed)
        backButton = findViewById(R.id.back_button)

        val exerciseNumberPassed = intent.getIntExtra(("Exercise Number"),-1).toString()
        val exerciseTypePassed = intent.getStringExtra("Exercise Type")
        val exerciseDurationPassed = intent.getStringExtra("Exercise Duration")
        val exerciseDatePassed = intent.getStringExtra("Exercise Date")
        val exerciseLocationPassed = intent.getStringExtra("Exercise Location")
        val exerciseNotesPassed = intent.getStringExtra("Exercise Notes")

        // Set values based on the details passed from the previous activity
        exerciseDetailsHeading.text = "View Exercise $exerciseNumberPassed"
        exerciseType.text = "Exercise Type: $exerciseTypePassed"
        exerciseDuration.text = "Duration: $exerciseDurationPassed minutes"
        exerciseDate.text = "Date: $exerciseDatePassed"
        exerciseLocation.text = "Location: $exerciseLocationPassed"
        exerciseNotes.text = "Notes: $exerciseNotesPassed"

        backButton.setOnClickListener{
            finish()
        }
    }

}
