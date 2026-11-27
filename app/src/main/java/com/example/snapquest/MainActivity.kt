package com.example.snapquest

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*


class MainActivity : AppCompatActivity() {

    private lateinit var btnUploadPhoto: Button
    private lateinit var recyclerViewPosts: RecyclerView
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private val postList = ArrayList<Post>()
    private lateinit var adapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        btnUploadPhoto = findViewById(R.id.btnUploadPhoto)
        recyclerViewPosts = findViewById(R.id.recyclerViewPosts)

        adapter = PostAdapter(postList)
        recyclerViewPosts.layoutManager = LinearLayoutManager(this)
        recyclerViewPosts.adapter = adapter

        // Trending Post Load
        loadPosts()

        // Reminder
        scheduleDailyReminder()

        // Profile Button
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Upload Button
        btnUploadPhoto.setOnClickListener {
            startActivity(Intent(this, UploadActivity::class.java))
        }

        // Notification Button
        findViewById<Button>(R.id.btnNotifications).setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }

        // Search Button
        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        // Logout Button
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    //  Trending Logic
    private fun loadPosts() {

        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date())

        firestore.collection("posts")
            .whereEqualTo("date", todayDate) // ONLY TODAY POSTS
            .orderBy("likesCount", Query.Direction.DESCENDING) // TRENDING
            .get()
            .addOnSuccessListener { documents ->

                postList.clear()

                for (doc in documents) {
                    val post = doc.toObject(Post::class.java)
                    post.id = doc.id
                    postList.add(post)
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load trending posts", Toast.LENGTH_SHORT).show()
            }
    }

    //  Daily Reminder
    private fun scheduleDailyReminder() {

        val intent = Intent(this, ReminderReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        val calendar = Calendar.getInstance().apply {

            // Test in 1 minute
            add(Calendar.MINUTE, 1)

            // For Real Use
            // set(Calendar.HOUR_OF_DAY, 20)
            // set(Calendar.MINUTE, 0)
            // set(Calendar.SECOND, 0)

            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    override fun onStart() {
        super.onStart()

        if (auth.currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}