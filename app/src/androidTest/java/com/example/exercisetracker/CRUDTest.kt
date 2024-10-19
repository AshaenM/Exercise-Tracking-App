package com.example.exercisetracker

import androidx.test.filters.LargeTest
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.anything
import org.junit.FixMethodOrder
import org.junit.runners.MethodSorters

@LargeTest
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class CRUDTest {

    @Rule
    @JvmField
    var mActivityScenarioRule = ActivityScenarioRule(MainActivity::class.java)

    @Rule
    @JvmField
    var mGrantPermissionRule = GrantPermissionRule.grant("android.permission.ACCESS_FINE_LOCATION")

    @Test
    fun test1CreateExercise() {
        // Add an exercise
        onView(withId(R.id.add_exercise_button)).perform(click())

        // Select exercise type
        onView(withId(R.id.exercise_types_dropdown)).perform(click())
        onData(anything()).atPosition(1).perform(click())

        // Enter exercise details
        onView(withId(R.id.exercise_duration_to_update)).perform(replaceText("30"), closeSoftKeyboard())
        onView(withId(R.id.date_to_update)).perform(replaceText("21/02/2024"), closeSoftKeyboard())
        onView(withId(R.id.notes_to_update)).perform(replaceText("No Breaks"), closeSoftKeyboard())

        // Save the exercise
        onView(withId(R.id.update_button)).perform(click())

        // View exercises
        onView(withId(R.id.view_exercises_nav)).perform(click())

        // Verify the saved exercise details
        onView(allOf(withId(R.id.exercise_date), withText("21/02/2024"))).check(matches(isDisplayed()))
    }

    @Test
    fun test2ReadExercise() {
        // Navigate to the full view of an exercise
        onView(withId(R.id.view_exercises_button)).perform(click())
        onView(withId(R.id.view_exercises_nav)).perform(click())
        onView(withId(R.id.view_link)).perform((click()))

        // Validate all details are displayed as per the previous addition of an exercise
        onView(allOf(withId(R.id.exercise_details_heading), withText("View Exercise 1"))).check(matches(isDisplayed()))
        onView(allOf(withId(R.id.exercise_type_passed), withText("Exercise Type: Run"))).check(matches(isDisplayed()))
        onView(allOf(withId(R.id.exercise_duration_passed), withText("Duration: 30 minutes"))).check(matches(isDisplayed()))
        onView(allOf(withId(R.id.exercise_date_passed), withText("Date: 21/02/2024"))).check(matches(isDisplayed()))
        onView(allOf(withId(R.id.exercise_location_passed), withText("Location: Mountain View"))).check(matches(isDisplayed()))
        onView(allOf(withId(R.id.exercise_notes_passed), withText("Notes: No Breaks"))).check(matches(isDisplayed()))
    }

    @Test
    fun test3UpdateExercise() {
        // Navigate to the view where we can update an exercise's details
        onView(withId(R.id.view_exercises_button)).perform(click())
        onView(withId(R.id.view_exercises_nav)).perform(click())
        onView(withId(R.id.edit_link)).perform((click()))

        // Update the date
        onView(withId(R.id.date_to_update)).perform(replaceText("22/02/2024"), closeSoftKeyboard())

        // Click the update button
        onView(withId(R.id.update_button)).perform((click()))

        // Verify that the date has been updated
        onView(allOf(withId(R.id.exercise_date), withText("22/02/2024"))).check(matches(isDisplayed()))
    }

    @Test
    fun test4DeleteExercise() {
        // Navigate the recycler view of exercises
        onView(withId(R.id.view_exercises_button)).perform(click())

        // Click the delete icon next to the exercise
        onView(withId(R.id.delete_link)).perform((click()))

        // Click the confirm button on the confirm deletion snackbar
        onView(withText("Confirm")).perform(click())

        // Check if no exercises are shown now on the recycler view
        onView(allOf(withId(R.id.empty_message), withText("To get started, add your first exercise!"))).check(matches(isDisplayed()))
    }
}
