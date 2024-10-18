package com.example.exercisetracker

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ExerciseViewModel(private val repository: ExerciseRepo) : ViewModel() {
    val allExercises: LiveData<List<Exercise>> = repository.getAllExercisesAsLiveData()

    fun insert(exercise: Exercise) = viewModelScope.launch {
        repository.insert(exercise)
    }

    fun update(exercise: Exercise) = viewModelScope.launch {
        viewModelScope.launch {
            repository.update(exercise)
        }
    }

    fun delete(exercise: Exercise) = viewModelScope.launch {
        viewModelScope.launch {
            repository.delete(exercise)
        }
    }

    fun getExercisesFromLastSevenDays(startDate: String, endDate: String): LiveData<List<Exercise>> {
        return repository.getExercisesFromLastSevenDays(startDate, endDate)
    }
}

class ExerciseViewModelFactory(private val repository: ExerciseRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExerciseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExerciseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}