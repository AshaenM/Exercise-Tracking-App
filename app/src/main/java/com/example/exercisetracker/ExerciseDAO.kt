package com.example.exercisetracker

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises")
    fun getAlphabetizedExercises(): Flow<List<Exercise>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(exercise: Exercise)

    @Query("SELECT * FROM exercises ORDER BY date ASC")
    fun getAllExercisesAsLiveData(): LiveData<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExercisesFromLastSevenDays(startDate: String, endDate: String): LiveData<List<Exercise>>

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)
}
