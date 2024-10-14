package com.example.exercisetracker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.exercisetracker.databinding.ActivityMainBinding
import com.example.exercisetracker.databinding.BottomNavigationActivityBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class bottomNavigationActivity : AppCompatActivity() {

    private lateinit var binding : BottomNavigationActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = BottomNavigationActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        replaceFragment(AddExerciseFragment())

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.add_exercise_nav -> replaceFragment(AddExerciseFragment())
                R.id.view_exercises_nav -> replaceFragment(ViewExerciseFragment())
                R.id.stats_nav -> replaceFragment(StatisticsFragment())
                else -> false
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment){
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frameLayout, fragment)
        fragmentTransaction.commit()
    }
}