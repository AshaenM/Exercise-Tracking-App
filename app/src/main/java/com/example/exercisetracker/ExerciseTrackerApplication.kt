package com.example.exercisetracker

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class ExerciseTrackerApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { ExerciseRoomDB.getDatabase(this) }
    val repository by lazy { ExerciseRepo(database.exerciseDao()) }
}
