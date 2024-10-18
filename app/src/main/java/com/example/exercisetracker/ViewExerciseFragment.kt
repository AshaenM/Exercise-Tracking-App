package com.example.exercisetracker

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ViewExerciseFragment : Fragment() {

    private lateinit var exerciseAdapter: ExerciseAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var exerciseList: MutableList<Exercise>
    private lateinit var emptyMessage: TextView
    private val exerciseViewModel: ExerciseViewModel by viewModels {
        ExerciseViewModelFactory((requireActivity().application as ExerciseTrackerApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_view_exercise, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Initialize exercise list and adapter with an empty list
        exerciseList = mutableListOf()
        exerciseAdapter = ExerciseAdapter(
            exerciseList,
            onViewClicked = { _ -> },
            onEditClicked = { _ -> },
            onDeleteClicked = { exercise -> deleteExercise(exercise) }
        )

        recyclerView.adapter = exerciseAdapter

        emptyMessage = view.findViewById(R.id.empty_message)

        // Load exercises from the database
        loadExercisesFromDatabase()

        return view
    }

    private fun loadExercisesFromDatabase() {
        // Observe the LiveData from the ViewModel
        exerciseViewModel.allExercises.observe(viewLifecycleOwner) { exercises ->
            // Sort the exercises list when LiveData updates
            val sortedExercises = exercises.sortedByDescending {
                LocalDate.parse(it.date, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            }

            // Update the list and notify the adapter
            exerciseList.clear()
            exerciseList.addAll(sortedExercises)
            exerciseAdapter.notifyDataSetChanged()

            // Check if the list is empty and toggle visibility of the empty message
            if (exerciseList.isEmpty()) {
                emptyMessage.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE // Hide RecyclerView
            } else {
                emptyMessage.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE // Show RecyclerView
            }
        }
    }

    private fun deleteExercise(exercise: Exercise) {
        val inflater = LayoutInflater.from(requireContext())
        val snackbarLayout = inflater.inflate(R.layout.confirmation_snackbar, null)

        val snackbarText: TextView = snackbarLayout.findViewById(R.id.snackbar_text)
        snackbarText.text = "Are you sure you want to delete this exercise?"

        val cancelButton: Button = snackbarLayout.findViewById(R.id.cancel_button)
        val confirmButton: Button = snackbarLayout.findViewById(R.id.confirm_button)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(snackbarLayout)
            .setCancelable(false)
            .create()

        dialog.show()

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        confirmButton.setOnClickListener {
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    exerciseViewModel.delete(exercise)
                }

                val position = exerciseList.indexOf(exercise)
                if (position != -1) {
                    exerciseList.removeAt(position)
                    exerciseAdapter.notifyItemRemoved(position)
                }
            }
            dialog.dismiss()
        }
    }

}
