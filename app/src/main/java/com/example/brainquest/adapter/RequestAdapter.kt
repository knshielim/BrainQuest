package com.example.brainquest.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.AccessRequest
import com.example.brainquest.data.RequestStatus
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Request adapter
class RequestAdapter(
    private val dataList: ArrayList<AccessRequest>,
    private val onRequestClick: (AccessRequest) -> Unit
) : RecyclerView.Adapter<RequestAdapter.ViewHolderClass>() {

    private val dateFormat = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_request, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        val context = holder.itemView.context
        holder.rvStudent.text = currentItem.studentName
        holder.rvLesson.text = "Lesson: ${currentItem.lessonTitle}"
        holder.rvDate.text = dateFormat.format(Date(currentItem.requestedAt))
        // Status colour
        val (text, fill) = when (currentItem.status) {
            RequestStatus.APPROVED -> R.color.correct to R.color.correct_light
            RequestStatus.DECLINED -> R.color.wrong to R.color.wrong_light
            else -> R.color.text_primary to R.color.accent_light
        }
        holder.rvStatus.text = currentItem.status
        holder.rvStatus.setTextColor(ContextCompat.getColor(context, text))
        holder.rvStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, fill))
        holder.rvCard.setOnClickListener { onRequestClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardRequest)
        val rvStudent: TextView = itemView.findViewById(R.id.textStudent)
        val rvLesson: TextView = itemView.findViewById(R.id.textLesson)
        val rvDate: TextView = itemView.findViewById(R.id.textDate)
        val rvStatus: TextView = itemView.findViewById(R.id.textStatus)
    }
}
