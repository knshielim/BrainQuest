package com.example.brainquest.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.Message
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Message adapter
class MessageAdapter(
    private val dataList: ArrayList<Message>,
    private val onMessageClick: (Message) -> Unit
) : RecyclerView.Adapter<MessageAdapter.ViewHolderClass>() {

    private val dateFormat = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        val context = holder.itemView.context
        holder.rvSender.text = currentItem.senderName
        holder.rvLesson.text = currentItem.lessonTitle?.let { "About: $it" } ?: context.getString(R.string.general_feedback)
        holder.rvBody.text = currentItem.body
        holder.rvDate.text = dateFormat.format(Date(currentItem.createdAt))
        // Unread dot
        holder.rvUnread.visibility = if (currentItem.isRead) View.INVISIBLE else View.VISIBLE
        holder.rvCard.setOnClickListener { onMessageClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardMessage)
        val rvUnread: View = itemView.findViewById(R.id.viewUnread)
        val rvSender: TextView = itemView.findViewById(R.id.textSender)
        val rvLesson: TextView = itemView.findViewById(R.id.textLesson)
        val rvBody: TextView = itemView.findViewById(R.id.textBody)
        val rvDate: TextView = itemView.findViewById(R.id.textDate)
    }
}
