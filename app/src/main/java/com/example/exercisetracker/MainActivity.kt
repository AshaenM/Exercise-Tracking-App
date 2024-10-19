package com.example.exercisetracker

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.exercisetracker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.addExerciseButton.setOnClickListener {
            startBottomNavigationActivity("AddExercise")
        }

        binding.viewExercisesButton.setOnClickListener {
            startBottomNavigationActivity("ViewExercises")
        }

        binding.weeklyStatisticsButton.setOnClickListener {
            startBottomNavigationActivity("Statistics")
        }
    }

    private fun startBottomNavigationActivity(fragmentName: String) {
        val intent = Intent(this, bottomNavigationActivity::class.java).apply {
            putExtra("fragmentName", fragmentName)
        }
        startActivity(intent)
    }
}
