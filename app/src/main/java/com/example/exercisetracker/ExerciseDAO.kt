package com.example.exercisetracker

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises")
    fun getAlphabetizedWords(): Flow<List<Exercise>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(exercise: Exercise)

    @Query("SELECT * FROM exercises ORDER BY date ASC")
    suspend fun getAllExercises(): List<Exercise>

    @Delete
    suspend fun deleteExercise(exercise: Exercise)
}
