package com.example.snapquest

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NotificationActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    private val list = ArrayList<Notification>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        recyclerView = findViewById(R.id.recyclerNotifications)

        recyclerView.layoutManager = LinearLayoutManager(this)

        recyclerView.adapter = NotificationAdapter(list)

        loadNotifications()
    }

    private fun loadNotifications() {

        val userId =
            FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("notifications")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { docs ->

                list.clear()

                for (doc in docs) {

                    val notification = Notification(

                        username =
                            doc.getString("username") ?: "",

                        profileImage =
                            doc.getString("profileImage") ?: "",

                        message =
                            doc.getString("message") ?: ""
                    )

                    list.add(notification)
                }

                recyclerView.adapter?.notifyDataSetChanged()
            }
    }
}