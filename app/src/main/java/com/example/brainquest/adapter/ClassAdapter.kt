package com.example.brainquest.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.SchoolClass
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Class adapter
class ClassAdapter(
    private val dataList: ArrayList<SchoolClass>,
    private val onClassClick: (SchoolClass) -> Unit
) : RecyclerView.Adapter<ClassAdapter.ViewHolderClass>() {

    private val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_class, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        val students = if (currentItem.studentCount == 1) "1 student" else "${currentItem.studentCount} students"
        holder.rvName.text = currentItem.name
        holder.rvInfo.text = "$students • created ${dateFormat.format(Date(currentItem.createdAt))}"
        holder.rvCard.setOnClickListener { onClassClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardClass)
        val rvName: TextView = itemView.findViewById(R.id.textClassName)
        val rvInfo: TextView = itemView.findViewById(R.id.textClassInfo)
    }
}
