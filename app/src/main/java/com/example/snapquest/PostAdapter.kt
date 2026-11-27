package com.example.snapquest

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PostAdapter(private val postList: MutableList<Post>) :
    RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        val ivPostImage: ImageView = itemView.findViewById(R.id.ivPostImage)
        val tvCaption: TextView = itemView.findViewById(R.id.tvCaption)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)

        val btnLike: ImageView = itemView.findViewById(R.id.btnLike)
        val tvLikes: TextView = itemView.findViewById(R.id.tvLikes)

        val etComment: EditText = itemView.findViewById(R.id.etComment)
        val btnComment: Button = itemView.findViewById(R.id.btnComment)
        val tvComments: TextView = itemView.findViewById(R.id.tvComments)
        val btnMenu: ImageView = itemView.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {

        val post = postList[position]
        val context = holder.itemView.context
        val currentUser = FirebaseAuth.getInstance().currentUser

        holder.tvUsername.text = post.username
        holder.tvCaption.text = post.caption
        holder.tvDate.text = post.date
        holder.tvLikes.text = "${post.likesCount} Likes"

        Glide.with(context)
            .load(post.imageUrl)
            .into(holder.ivPostImage)

        // Like
        holder.btnLike.setOnClickListener {
            likePost(post, holder)
        }

        // Comment
        holder.btnComment.setOnClickListener {
            val commentText = holder.etComment.text.toString().trim()

            if (commentText.isNotEmpty()) {
                addComment(post, commentText, holder)
            } else {
                Toast.makeText(context, "Write comment first", Toast.LENGTH_SHORT).show()
            }
        }

        loadComments(post, holder)

        // Trending
        val tvTrending = holder.itemView.findViewById<TextView>(R.id.tvTrending)
        tvTrending.visibility = if (position < 3) View.VISIBLE else View.GONE

        // Show menu button only own profile
        if (post.userId == currentUser?.uid) {
            holder.btnMenu.visibility = View.VISIBLE
        } else {
            holder.btnMenu.visibility = View.GONE
        }

        holder.btnMenu.setOnClickListener {

            val popup = PopupMenu(context, holder.btnMenu)
            popup.menu.add("Edit")
            popup.menu.add("Delete")

            popup.setOnMenuItemClickListener {

                when (it.title) {

                    "Edit" -> {
                        showEditDialog(post, holder)
                        true
                    }

                    "Delete" -> {
                        showDeleteDialog(post, holder.adapterPosition, holder)
                        true
                    }

                    else -> false
                }
            }

            popup.show()
        }
    }

    override fun getItemCount(): Int = postList.size

    // Like

    private fun likePost(post: Post, holder: PostViewHolder) {

        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()

        val userEmail = user.email ?: "Someone"

        db.collection("likes")
            .whereEqualTo("postId", post.id)
            .whereEqualTo("userId", user.uid)
            .get()
            .addOnSuccessListener { docs ->

                if (docs.isEmpty) {

                    db.collection("likes").add(
                        hashMapOf("postId" to post.id, "userId" to user.uid)
                    )

                    val newCount = post.likesCount + 1
                    db.collection("posts").document(post.id)
                        .update("likesCount", newCount)

                    post.likesCount = newCount
                    holder.tvLikes.text = "$newCount Likes"

                    // Like Notification
                    if (post.userId != user.uid) {

                        val username = user.displayName ?: "User"

                        val notification = hashMapOf(

                            "userId" to post.userId,
                            "username" to username,
                            "profileImage" to (user.photoUrl?.toString() ?: ""),
                            "message" to "$username liked your photo",
                            "profileImage" to user.photoUrl.toString(),
                            "receiverId" to post.userId
                        )

                        db.collection("notifications").add(notification)
                    }

                } else {

                    for (doc in docs) {
                        db.collection("likes").document(doc.id).delete()
                    }

                    val newCount = if (post.likesCount > 0) post.likesCount - 1 else 0
                    db.collection("posts").document(post.id)
                        .update("likesCount", newCount)

                    post.likesCount = newCount
                    holder.tvLikes.text = "$newCount Likes"
                }

            }
    }

    // Comment
    private fun addComment(post: Post, text: String, holder: PostViewHolder) {

        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()

        val username = user.displayName ?: "User"

        db.collection("comments").add(
            hashMapOf(
                "postId" to post.id,
                "userId" to user.uid,
                "username" to username,
                "comment" to text
            )
        ).addOnSuccessListener {
            holder.etComment.text.clear()
            loadComments(post, holder)

            // Comment Notification
            if (post.userId != user.uid) {

                val notification = hashMapOf(

                    "userId" to post.userId,
                    "username" to username,
                    "profileImage" to (user.photoUrl?.toString() ?: ""),
                    "message" to "commented: $text",
                    "profileImage" to user.photoUrl.toString(),
                    "receiverId" to post.userId
                )

                db.collection("notifications").add(notification)
            }
        }
    }

    // Load Comments
    private fun loadComments(post: Post, holder: PostViewHolder) {

        FirebaseFirestore.getInstance()
            .collection("comments")
            .whereEqualTo("postId", post.id)
            .get()
            .addOnSuccessListener { docs ->

                var all = ""

                for (doc in docs) {
                    val u = doc.getString("username") ?: ""
                    val c = doc.getString("comment") ?: ""
                    all += "$u: $c\n"
                }

                holder.tvComments.text =
                    all.ifEmpty { "No comments yet" }
            }
    }
    
    //  Edit
    private fun showEditDialog(post: Post, holder: PostViewHolder) {

        val context = holder.itemView.context
        val editText = EditText(context)
        editText.setText(post.caption)

        AlertDialog.Builder(context)
            .setTitle("Edit Caption")
            .setView(editText)
            .setPositiveButton("Update") { _, _ ->

                val newCaption = editText.text.toString()

                FirebaseFirestore.getInstance()
                    .collection("posts")
                    .document(post.id)
                    .update("caption", newCaption)
                    .addOnSuccessListener {

                        post.caption = newCaption
                        holder.tvCaption.text = newCaption

                        Toast.makeText(context, "Updated", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Delete
    private fun showDeleteDialog(post: Post, position: Int, holder: PostViewHolder) {

        val context = holder.itemView.context

        AlertDialog.Builder(context)
            .setTitle("Delete Post")
            .setMessage("Are you sure?")
            .setPositiveButton("Yes") { _, _ ->

                FirebaseFirestore.getInstance()
                    .collection("posts")
                    .document(post.id)
                    .delete()
                    .addOnSuccessListener {

                        postList.removeAt(position)
                        notifyItemRemoved(position)

                        Toast.makeText(context, "Post Deleted", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Delete Failed", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}