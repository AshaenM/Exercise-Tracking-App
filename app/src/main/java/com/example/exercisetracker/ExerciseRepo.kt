package com.example.exercisetracker

import androidx.annotation.WorkerThread
import kotlinx.coroutines.flow.Flow


class ExerciseRepo(private val exerciseDao: ExerciseDao) {

    val allExercises: Flow<List<Exercise>> = exerciseDao.getAlphabetizedExercises()

    @Suppress("RedundantSuspendModifier")
    @WorkerThread
    suspend fun insert(exercise: Exercise) {
        exerciseDao.insert(exercise)
    }

    suspend fun update(exercise: Exercise) {
        exerciseDao.updateExercise(exercise)
    }
}