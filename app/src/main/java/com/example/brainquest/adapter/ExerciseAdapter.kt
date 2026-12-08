package com.example.brainquest.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.Exercise
import com.google.android.material.card.MaterialCardView

// Exercise adapter
class ExerciseAdapter(
    private val dataList: ArrayList<Exercise>,
    private val onExerciseClick: (Exercise) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ViewHolderClass>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_exercise, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        holder.rvNumber.text = "${position + 1}"
        holder.rvQuestion.text = currentItem.question
        holder.rvAnswer.text = "Answer: ${'A' + currentItem.answerIndex}. ${currentItem.options[currentItem.answerIndex]}"
        holder.rvCard.setOnClickListener { onExerciseClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardExercise)
        val rvNumber: TextView = itemView.findViewById(R.id.textNumber)
        val rvQuestion: TextView = itemView.findViewById(R.id.textQuestion)
        val rvAnswer: TextView = itemView.findViewById(R.id.textAnswer)
    }
}
