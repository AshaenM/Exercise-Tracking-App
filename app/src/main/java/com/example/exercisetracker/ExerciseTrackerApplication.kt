package com.example.exercisetracker

import android.app.Application

class ExerciseTrackerApplication : Application() {
    private val database by lazy { ExerciseRoomDB.getDatabase(this) }
    val repository by lazy { ExerciseRepo(database.exerciseDao()) }
}
