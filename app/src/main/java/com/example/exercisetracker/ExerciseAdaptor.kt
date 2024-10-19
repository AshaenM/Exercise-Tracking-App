package com.example.exercisetracker

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExerciseAdapter(
    private val exerciseList: List<Exercise>,
    private val onViewClicked: (Exercise) -> Unit,
    private val onEditClicked: (Exercise) -> Unit,
    private val onDeleteClicked: (Exercise) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.exercise_item, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = exerciseList[position]
        holder.bind(exercise, position + 1, onViewClicked, onEditClicked, onDeleteClicked)

        // Click listeners
        holder.viewLink.setOnClickListener {
            navigateToDetailsActivity(holder, exercise, position)
        }

        holder.editLink.setOnClickListener {
            navigateToUpdateActivity(holder, exercise, position)
        }
    }

    override fun getItemCount(): Int = exerciseList.size

    class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val exerciseNumber: TextView = itemView.findViewById(R.id.exercise_id)
        private val exerciseType: TextView = itemView.findViewById(R.id.exercise_type)
        private val exerciseDate: TextView = itemView.findViewById(R.id.exercise_date)
        private val exerciseIcon: ImageView = itemView.findViewById(R.id.exercise_icon)
        val viewLink: TextView = itemView.findViewById(R.id.view_link)
        val editLink: TextView = itemView.findViewById(R.id.edit_link)
        val deleteLink: ImageView = itemView.findViewById(R.id.delete_link)

        fun bind(
            exercise: Exercise,
            count: Int,
            onViewClicked: (Exercise) -> Unit,
            onEditClicked: (Exercise) -> Unit,
            onDeleteClicked: (Exercise) -> Unit
        ) {
            exerciseNumber.text = count.toString()
            exerciseType.text = exercise.name
            exerciseDate.text = exercise.date

            exerciseIcon.setImageResource(selectImage(exercise.name))

            viewLink.setOnClickListener { onViewClicked(exercise) }
            editLink.setOnClickListener { onEditClicked(exercise) }
            deleteLink.setOnClickListener { onDeleteClicked(exercise) }
        }

        // Returns the relevant image based on the exercise type
        private fun selectImage(exerciseType: String): Int {
            return when (exerciseType) {
                "Run" -> R.drawable.baseline_directions_run_24
                "Cycling" -> R.drawable.cycling
                else -> R.drawable.weighlifting
            }
        }
    }

    // Intent with relevant details to the next activity to view details
    private fun navigateToDetailsActivity(holder: ExerciseViewHolder, exercise: Exercise, position: Int) {
        val context = holder.itemView.context
        val intent = Intent(context, ExerciseDetailsActivity::class.java).apply {
            putExtra("Exercise Number", position + 1)
            putExtra("Exercise Type", exercise.name)
            putExtra("Exercise Duration", exercise.duration)
            putExtra("Exercise Date", exercise.date)
            putExtra("Exercise Location", exercise.location)
            putExtra("Exercise Notes", exercise.notes)
        }
        context.startActivity(intent)
    }

    // Intent with relevant details to the next activity to update details
    private fun navigateToUpdateActivity(holder: ExerciseViewHolder, exercise: Exercise, position: Int) {
        val context = holder.itemView.context
        val intent = Intent(context, UpdateExerciseDetailsActivity::class.java).apply {
            putExtra("Exercise ID", exercise.id)
            putExtra("Exercise Number", position + 1)
            putExtra("Exercise Type", exercise.name)
            putExtra("Exercise Duration", exercise.duration)
            putExtra("Exercise Date", exercise.date)
            putExtra("Exercise Location", exercise.location)
            putExtra("Exercise Notes", exercise.notes)
        }
        context.startActivity(intent)
    }
}

