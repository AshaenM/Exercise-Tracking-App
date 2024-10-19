package com.example.exercisetracker

import android.icu.util.Currency
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.exercisetracker.databinding.ActivityMainBinding
import com.example.exercisetracker.databinding.BottomNavigationActivityBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class bottomNavigationActivity : AppCompatActivity() {

    private lateinit var binding : BottomNavigationActivityBinding
    private var firstFragmentCall: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = BottomNavigationActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve the fragment name from the intent
        val fragmentName = intent.getStringExtra("fragmentName")

        // Get the current fragment
        val currentFragment = supportFragmentManager.findFragmentById(R.id.frameLayout)

        // Update the fragment displayed
        displayFragment(fragmentName, currentFragment)

        // Set up the bottom navigation item selected listener
        setupBottomNavigation()
    }

    // Display the appropriate fragment based on the intent or default to AddExercise
    private fun displayFragment(fragmentName : String?, currentFragment: Fragment?) {
        when (fragmentName) {
            "AddExercise" -> {
                if (currentFragment !is AddExerciseFragment) {
                    replaceFragment(AddExerciseFragment(), R.id.add_exercise_nav)
                }
            }
            "ViewExercises" -> {
                if (currentFragment !is ViewExerciseFragment) {
                    replaceFragment(ViewExerciseFragment(), R.id.view_exercises_nav)
                }
            }
            "Statistics" -> {
                if (currentFragment !is StatisticsFragment) {
                    replaceFragment(StatisticsFragment(), R.id.stats_nav)
                }
            }
            else -> {
                if (currentFragment !is AddExerciseFragment) {
                    replaceFragment(AddExerciseFragment(), R.id.add_exercise_nav)
                }
            }
        }
    }

    // Set up bottom navigation item selection
    private fun setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.add_exercise_nav -> replaceFragment(AddExerciseFragment(), R.id.add_exercise_nav)
                R.id.view_exercises_nav -> replaceFragment(ViewExerciseFragment(), R.id.view_exercises_nav)
                R.id.stats_nav -> replaceFragment(StatisticsFragment(), R.id.stats_nav)
                else -> false
            }
            true
        }
    }

    // Replace the current fragment with the selected fragment
    private fun replaceFragment(fragment: Fragment, id: Int){
        if (firstFragmentCall){
            binding.bottomNavigationView.selectedItemId = id
            firstFragmentCall = false
        }
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frameLayout, fragment)
        fragmentTransaction.commit()
    }
}