package com.example.exercisetracker

import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.rule.GrantPermissionRule
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.anything
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class GeneralUI {

    @Rule
    @JvmField
    var mActivityScenarioRule = ActivityScenarioRule(MainActivity::class.java)

    @Rule
    @JvmField
    var mGrantPermissionRule = GrantPermissionRule.grant("android.permission.ACCESS_FINE_LOCATION")

    @Test
    fun testBottomNavigationBar() {
        // Click "Add an exercise" button and verify navigation item is highlighted
        onView(allOf(withId(R.id.add_exercise_button), withText("Add an exercise"))).perform(click())
        onView(allOf(withId(R.id.add_exercise_nav), isSelected())).check(matches(isDisplayed()))

        // Navigate to "View Exercises" and check if it's highlighted
        onView(allOf(withId(R.id.view_exercises_nav))).perform(click())
        onView(allOf(withId(R.id.view_exercises_nav), isSelected())).check(matches(isDisplayed()))

        // Navigate to "Statistics" and check if it's highlighted
        onView(allOf(withId(R.id.stats_nav))).perform(click())
        onView(allOf(withId(R.id.stats_nav), isSelected())).check(matches(isDisplayed()))

        // Navigate back to "Add Exercise" and check if it's highlighted
        onView(allOf(withId(R.id.add_exercise_nav))).perform(click())
        onView(allOf(withId(R.id.add_exercise_nav), isSelected())).check(matches(isDisplayed()))
    }

    @Test
    fun testWeeklyStats() {
        // Add an exercise
        onView(withId(R.id.add_exercise_button)).perform(click())

        // Select exercise type
        onView(withId(R.id.exercise_types_dropdown)).perform(click())
        onData(anything()).atPosition(2).perform(click())

        // Enter exercise details
        onView(withId(R.id.exercise_duration_to_update)).perform(replaceText("30"), closeSoftKeyboard())
        onView(withId(R.id.date_to_update)).perform(replaceText("19/10/2024"), closeSoftKeyboard())
        onView(withId(R.id.notes_to_update)).perform(replaceText("No Breaks"), closeSoftKeyboard())

        // Save the exercise
        onView(withId(R.id.update_button)).perform(click())

        // Add another exercise
        onView(withId(R.id.exercise_types_dropdown)).perform(click())
        onData(anything()).atPosition(2).perform(click())
        onView(withId(R.id.exercise_duration_to_update)).perform(replaceText("60"), closeSoftKeyboard())
        onView(withId(R.id.location_to_update)).perform(replaceText("Home"), closeSoftKeyboard())
        onView(withId(R.id.date_to_update)).perform(replaceText("19/10/2024"), closeSoftKeyboard())

        // Save the exercise
        onView(withId(R.id.update_button)).perform(click())

        // Go to the stats section
        onView(allOf(withId(R.id.stats_nav))).perform(click())

        // Check if stats are shown correctly
        onView(allOf(withId(R.id.total_cycling_sessions_value), withText("2"))).check(matches(isDisplayed()))
        onView(allOf(withId(R.id.total_cycling_duration_value), withText("90 minutes"))).check(matches(isDisplayed()))
    }

}
