package com.example.snapquest

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore

class UserProfileActivity : AppCompatActivity() {

    private lateinit var ivProfile: ImageView
    private lateinit var tvUsername: TextView
    private lateinit var recyclerPosts: RecyclerView
    private val postList = ArrayList<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        ivProfile = findViewById(R.id.ivProfile)
        tvUsername = findViewById(R.id.tvUsername)
        recyclerPosts = findViewById(R.id.recyclerPosts)

        recyclerPosts.layoutManager = LinearLayoutManager(this)

        val userId = intent.getStringExtra("userId") ?: return

        // Load User
        FirebaseFirestore.getInstance()
            .collection("users")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { docs ->

                if (!docs.isEmpty) {

                    val doc = docs.documents[0]

                    val username = doc.getString("username") ?: "User"
                    val profileImage = doc.getString("profileImage") ?: ""

                    tvUsername.text = username

                    Glide.with(this)
                        .load(profileImage)
                        .into(ivProfile)
                }
            }

        // Load Posts
        FirebaseFirestore.getInstance()
            .collection("posts")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->

                postList.clear()

                for (doc in documents) {

                    val post = doc.toObject(Post::class.java)

                    post.id = doc.id

                    postList.add(post)
                }

                recyclerPosts.adapter = PostAdapter(postList)
            }
    }
}