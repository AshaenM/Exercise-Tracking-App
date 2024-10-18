package com.example.exercisetracker

import androidx.annotation.WorkerThread
import androidx.lifecycle.LiveData
import kotlinx.coroutines.flow.Flow


class ExerciseRepo(private val exerciseDao: ExerciseDao) {

    fun getAllExercisesAsLiveData(): LiveData<List<Exercise>> {
        return exerciseDao.getAllExercisesAsLiveData()
    }

    fun getExercisesFromLastSevenDays(startDate: String, endDate: String): LiveData<List<Exercise>> {
        return exerciseDao.getExercisesFromLastSevenDays(startDate, endDate)
    }

    @Suppress("RedundantSuspendModifier")
    @WorkerThread
    suspend fun insert(exercise: Exercise) {
        exerciseDao.insert(exercise)
    }

    suspend fun update(exercise: Exercise) {
        exerciseDao.updateExercise(exercise)
    }

    suspend fun delete(exercise: Exercise) {
        exerciseDao.deleteExercise(exercise)
    }
}