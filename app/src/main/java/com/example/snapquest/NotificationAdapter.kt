package com.example.snapquest

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class NotificationAdapter(
    private val list: List<Notification>
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivProfile: ImageView =
            itemView.findViewById(R.id.ivProfile)

        val tvUsername: TextView =
            itemView.findViewById(R.id.tvUsername)

        val tvMessage: TextView =
            itemView.findViewById(R.id.tvMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val notification = list[position]

        holder.tvUsername.text = notification.username
        holder.tvMessage.text = notification.message

        Glide.with(holder.itemView.context)
            .load(notification.profileImage)
            .into(holder.ivProfile)
    }

    override fun getItemCount(): Int = list.size
}
