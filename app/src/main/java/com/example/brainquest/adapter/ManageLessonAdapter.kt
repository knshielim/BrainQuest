package com.example.brainquest.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.LearningRepository
import com.example.brainquest.data.Lesson
import com.example.brainquest.ui.showLessonImage
import com.google.android.material.card.MaterialCardView

// Lesson adapter
class ManageLessonAdapter(
    private val dataList: ArrayList<Lesson>,
    private val canEdit: (Lesson) -> Boolean,
    private val onLessonClick: (Lesson) -> Unit
) : RecyclerView.Adapter<ManageLessonAdapter.ViewHolderClass>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_manage_lesson, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        val exercises = if (currentItem.exerciseCount == 1) "1 exercise" else "${currentItem.exerciseCount} exercises"

        holder.rvImage.showLessonImage(currentItem)
        holder.rvSubject.text = LearningRepository.subject(currentItem.subjectId).name.uppercase()
        holder.rvTitle.text = currentItem.title
        holder.rvInfo.text = "by ${currentItem.authorName} • $exercises"
        // Edit icon
        holder.rvAction.setImageResource(
            when {
                canEdit(currentItem) -> R.drawable.ic_edit
                currentItem.locked -> R.drawable.ic_lock
                else -> R.drawable.ic_chevron_right
            }
        )
        // Locked lesson
        holder.rvCard.alpha = if (currentItem.locked) 0.55f else 1f
        holder.rvCard.setOnClickListener { onLessonClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardManageLesson)
        val rvImage: ImageView = itemView.findViewById(R.id.imageThumb)
        val rvSubject: TextView = itemView.findViewById(R.id.textSubject)
        val rvTitle: TextView = itemView.findViewById(R.id.textTitle)
        val rvInfo: TextView = itemView.findViewById(R.id.textInfo)
        val rvAction: ImageView = itemView.findViewById(R.id.imageAction)
    }
}
