package com.example.exercisetracker

import androidx.annotation.WorkerThread
import kotlinx.coroutines.flow.Flow


class ExerciseRepo(private val exerciseDao: ExerciseDao) {

    val allWords: Flow<List<Exercise>> = exerciseDao.getAlphabetizedWords()

    @Suppress("RedundantSuspendModifier")
    @WorkerThread
    suspend fun insert(exercise: Exercise) {
        exerciseDao.insert(exercise)
    }
}