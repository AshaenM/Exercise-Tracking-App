package com.example.exercisetracker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ViewExerciseFragment : Fragment() {

    private lateinit var exerciseAdapter: ExerciseAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var exerciseList: MutableList<Exercise>
    private lateinit var exerciseDao: ExerciseDao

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
            onViewClicked = { exercise -> showExerciseDetails(exercise) },
            onEditClicked = { exercise -> editExercise(exercise) },
            onDeleteClicked = { exercise -> deleteExercise(exercise) }
        )

        recyclerView.adapter = exerciseAdapter

        // Load exercises from the database
        loadExercisesFromDatabase()

        return view
    }

    private fun loadExercisesFromDatabase() {
        lifecycleScope.launch {
            val exercisesFromDb = withContext(Dispatchers.IO) {
                val database = ExerciseRoomDB.getDatabase(requireContext())
                exerciseDao = database.exerciseDao()
                exerciseDao.getAllExercises()
                exerciseDao.getAllExercises().sortedByDescending {
                    LocalDate.parse(it.date, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                }
            }

            // Update the list and notify the adapter
            exerciseList.clear()
            exerciseList.addAll(exercisesFromDb)
            exerciseAdapter.notifyDataSetChanged()
        }
    }

    private fun showExerciseDetails(exercise: Exercise) {

    }

    private fun editExercise(exercise: Exercise) {
        
    }

    private fun deleteExercise(exercise: Exercise) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                exerciseDao.deleteExercise(exercise)
            }

            val position = exerciseList.indexOf(exercise)
            if (position != -1) {
                exerciseList.removeAt(position)
                exerciseAdapter.notifyItemRemoved(position)
            }
        }
    }
}
