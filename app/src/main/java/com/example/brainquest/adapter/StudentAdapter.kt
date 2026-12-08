package com.example.brainquest.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.ProgressManager
import com.example.brainquest.data.User
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator

// Student adapter
class StudentAdapter(
    private val dataList: ArrayList<User>,
    private val onStudentClick: (User) -> Unit
) : RecyclerView.Adapter<StudentAdapter.ViewHolderClass>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        // Student's saved progress
        val progress = ProgressManager(holder.itemView.context, currentItem.email)
        val average = if (progress.quizzesTaken == 0) "no quizzes yet" else "average ${progress.averageScore}%"

        holder.rvInitial.text = currentItem.name.trim().take(1).uppercase()
        holder.rvName.text = currentItem.name
        holder.rvStats.text = "Level ${progress.level} • ${progress.totalPoints} pts • $average"
        holder.rvProgress.max = progress.totalLessons.coerceAtLeast(1)
        holder.rvProgress.progress = progress.totalCompletedLessons
        holder.rvLessons.text = "${progress.totalCompletedLessons} / ${progress.totalLessons} lessons"
        holder.rvCard.setOnClickListener { onStudentClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardStudent)
        val rvInitial: TextView = itemView.findViewById(R.id.textInitial)
        val rvName: TextView = itemView.findViewById(R.id.textName)
        val rvStats: TextView = itemView.findViewById(R.id.textStats)
        val rvProgress: LinearProgressIndicator = itemView.findViewById(R.id.progressLessons)
        val rvLessons: TextView = itemView.findViewById(R.id.textLessons)
    }
}
