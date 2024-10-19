package com.example.exercisetracker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.viewModels
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class StatisticsFragment : Fragment() {

    private lateinit var dateRange: TextView
    private lateinit var totalRuns: TextView
    private lateinit var totalRunDuration: TextView
    private lateinit var totalCyclingSessions: TextView
    private lateinit var totalCyclingDuration: TextView
    private lateinit var totalWeightliftingSessions: TextView
    private lateinit var totalWeightliftingDuration: TextView
    private val exerciseViewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory((requireActivity().application as ExerciseTrackerApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_statistics, container, false)
        dateRange = view.findViewById(R.id.date_range_value)
        totalRuns = view.findViewById(R.id.total_runs_value)
        totalRunDuration = view.findViewById(R.id.total_run_duration_value)
        totalCyclingSessions = view.findViewById(R.id.total_cycling_sessions_value)
        totalCyclingDuration = view.findViewById(R.id.total_cycling_duration_value)
        totalWeightliftingSessions = view.findViewById(R.id.total_weightlifting_sessions_value)
        totalWeightliftingDuration = view.findViewById(R.id.total_weightlifting_duration_value)

        exerciseViewModel.allExercises.observe(viewLifecycleOwner) { exercises ->
            // Get start and end dates (last 7 days)
            val dateRangeValue = getLastSevenDaysRange()

            // Display the date range in the UI
            dateRange.text = "${dateRangeValue.first} - ${dateRangeValue.second}"

            // Filter exercises from the last 7 days
            val filteredExercises = filterExercisesFromLastSevenDays(exercises, dateRangeValue.first, dateRangeValue.second)

            // Update UI with the filtered exercises
            updateStatistics(filteredExercises)
        }
        return view
    }

    // Get the last seven days inclusive of today
    private fun getLastSevenDaysRange(): Pair<String, String> {
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val today = LocalDate.now()
        val sevenDaysAgo = today.minusDays(7)

        val startDate = sevenDaysAgo.format(dateFormatter)
        val endDate = today.format(dateFormatter)

        return Pair(startDate, endDate)
    }

    // Filter exercise data for the range specified
    private fun filterExercisesFromLastSevenDays(exercises: List<Exercise>, startDate: String, endDate: String): List<Exercise> {
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val start = LocalDate.parse(startDate, dateFormatter)
        val end = LocalDate.parse(endDate, dateFormatter)

        return exercises.filter { exercise ->
            val exerciseDate = LocalDate.parse(exercise.date, dateFormatter)
            exerciseDate.isAfter(start.minusDays(1)) && exerciseDate.isBefore(end.plusDays(1)) // Include both start and end dates
        }
    }

    // Update statistics fields in the UI
    private fun updateStatistics(exercises: List<Exercise>) {
        val totalRunsCount = exercises.count { it.name == "Run" }
        val totalRunDurationSum = exercises.filter { it.name == "Run" }.sumOf { it.duration.toInt() }
        val totalCyclingCount = exercises.count { it.name == "Cycling" }
        val totalCyclingDurationSum = exercises.filter { it.name == "Cycling" }.sumOf { it.duration.toInt() }
        val totalWeightliftingCount = exercises.count { it.name == "Weightlifting" }
        val totalWeightliftingDurationSum = exercises.filter { it.name == "Weightlifting" }.sumOf { it.duration.toInt() }

        // Set values to UI elements
        totalRuns.text = totalRunsCount.toString()
        totalRunDuration.text = "$totalRunDurationSum minutes"
        totalCyclingSessions.text = totalCyclingCount.toString()
        totalCyclingDuration.text = "$totalCyclingDurationSum minutes"
        totalWeightliftingSessions.text = totalWeightliftingCount.toString()
        totalWeightliftingDuration.text = "$totalWeightliftingDurationSum minutes"
    }
}