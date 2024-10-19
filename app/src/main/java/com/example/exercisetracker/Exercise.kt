package com.example.exercisetracker

import androidx.room.Entity
import androidx.room.PrimaryKey

// Table name with its fields
@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val duration: String,
    val date: String,
    val location: String,
    val notes: String
)
