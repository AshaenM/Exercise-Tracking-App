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

class ViewExerciseFragment : Fragment() {

    private lateinit var exerciseAdapter: ExerciseAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var exerciseList: List<Exercise>
    private lateinit var exerciseDao: ExerciseDao

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_view_exercise, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        exerciseList = loadExercisesFromDatabase()

        exerciseAdapter = ExerciseAdapter(
            listOf(),
            onViewClicked = { exercise -> showExerciseDetails(exercise) },
            onEditClicked = { exercise -> editExercise(exercise) },
        )

        recyclerView.adapter = exerciseAdapter

        loadExercisesFromDatabase()

        return view
    }


    private fun loadExercisesFromDatabase(): List<Exercise> {
        lifecycleScope.launch {
            exerciseList = withContext(Dispatchers.IO) {
                val database = ExerciseRoomDB.getDatabase(requireContext())
                exerciseDao = database.exerciseDao()
                exerciseDao.getAllExercises()
            }

            exerciseAdapter = ExerciseAdapter(
                exerciseList,
                onViewClicked = { exercise -> showExerciseDetails(exercise) },
                onEditClicked = { exercise -> editExercise(exercise) },
            )
            recyclerView.adapter = exerciseAdapter
        }
        return listOf()
    }

    private fun showExerciseDetails(exercise: Exercise) {
    }

    private fun editExercise(exercise: Exercise) {
    }

}