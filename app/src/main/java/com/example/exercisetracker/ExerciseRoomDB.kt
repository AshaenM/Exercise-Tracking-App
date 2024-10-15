package com.example.exercisetracker

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context

@Database(entities = [Exercise::class], version = 1, exportSchema = false)
abstract class ExerciseRoomDB : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao

    companion object {
        @Volatile
        private var INSTANCE: ExerciseRoomDB? = null

        fun getDatabase(context: Context): ExerciseRoomDB {
            val tempInstance = INSTANCE
            if (tempInstance !=null) {
                return tempInstance
            }
            synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExerciseRoomDB::class.java,
                    "exercise_database"
                ).build()
                INSTANCE = instance
                return instance
            }
        }
    }
}
