package com.example.brainquest.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.brainquest.R
import com.example.brainquest.data.Roles
import com.example.brainquest.data.User
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// User adapter
class UserAdapter(
    private val dataList: ArrayList<User>,
    private val onUserClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.ViewHolderClass>() {

    private val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = dataList[position]
        val context = holder.itemView.context
        // Role colour
        val colorRes = when (currentItem.role) {
            Roles.ADMIN -> R.color.wrong
            Roles.TEACHER -> R.color.accent
            else -> R.color.primary
        }
        val color = ContextCompat.getColor(context, colorRes)

        holder.rvInitial.text = currentItem.name.trim().take(1).uppercase()
        holder.rvInitial.backgroundTintList = ColorStateList.valueOf(color)
        holder.rvName.text = currentItem.name
        holder.rvEmail.text = currentItem.email
        holder.rvJoined.text = "Joined ${dateFormat.format(Date(currentItem.createdAt))}"
        holder.rvRole.text = currentItem.role
        holder.rvRole.setTextColor(color)
        holder.rvCard.setOnClickListener { onUserClick(currentItem) }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rvCard: MaterialCardView = itemView.findViewById(R.id.cardUser)
        val rvInitial: TextView = itemView.findViewById(R.id.textInitial)
        val rvName: TextView = itemView.findViewById(R.id.textName)
        val rvEmail: TextView = itemView.findViewById(R.id.textEmail)
        val rvJoined: TextView = itemView.findViewById(R.id.textJoined)
        val rvRole: TextView = itemView.findViewById(R.id.textRole)
    }
}
