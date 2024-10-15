package com.example.exercisetracker

import android.text.Html
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExerciseAdapter(
    private val exerciseList: List<Exercise>,
    private val onViewClicked: (Exercise) -> Unit,
    private val onEditClicked: (Exercise) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.exercise_item, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = exerciseList[position]
        holder.bind(exercise, onViewClicked, onEditClicked)
    }

    override fun getItemCount(): Int = exerciseList.size

    class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val exerciseNumber: TextView = itemView.findViewById(R.id.exercise_id)
        private val exerciseType: TextView = itemView.findViewById(R.id.exercise_type)
        private val exerciseDate: TextView = itemView.findViewById(R.id.exercise_date)
        private val exerciseIcon: ImageView = itemView.findViewById(R.id.exercise_icon)
        private val viewLink: TextView = itemView.findViewById(R.id.view_link)
        private val editLink: TextView = itemView.findViewById(R.id.edit_link)

        fun bind(
            exercise: Exercise,
            onViewClicked: (Exercise) -> Unit,
            onEditClicked: (Exercise) -> Unit
        ) {
            exerciseNumber.text = exercise.id.toString()
            exerciseType.text = exercise.name
            exerciseDate.text = exercise.date

            exerciseIcon.setImageResource(selectImage(exercise.name))

            viewLink.setOnClickListener { onViewClicked(exercise) }
            editLink.setOnClickListener { onEditClicked(exercise) }
        }

        private fun selectImage(exerciseType: String): Int {
            return when (exerciseType) {
                "Run" -> R.drawable.baseline_directions_run_24
                "Cycling" -> R.drawable.cycling
                else -> R.drawable.weighlifting
            }
        }
    }
}
