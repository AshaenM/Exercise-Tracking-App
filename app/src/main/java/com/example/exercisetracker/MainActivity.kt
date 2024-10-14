package com.example.exercisetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var addExercisesButton: Button
    private lateinit var viewExercisesButton: Button
    private lateinit var weeklyStatisticsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        addExercisesButton = findViewById(R.id.add_exercise_button)
        viewExercisesButton = findViewById(R.id.view_exercises_button)
        weeklyStatisticsButton = findViewById(R.id.weekly_statistics_button)

        addExercisesButton.setOnClickListener{
            val intent = Intent(this, bottomNavigationActivity::class.java)
            intent.putExtra("fragmentName", "AddExercise")
            startActivity(intent)
        }

        viewExercisesButton.setOnClickListener{
            val intent = Intent(this, bottomNavigationActivity::class.java)
            intent.putExtra("fragmentName", "ViewExercises")
            startActivity(intent)
        }

        weeklyStatisticsButton.setOnClickListener{
            val intent = Intent(this, bottomNavigationActivity::class.java)
            intent.putExtra("fragmentName", "Statistics")
            startActivity(intent)
        }
    }
}