package com.example.snapquest

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class SearchActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var recyclerView: RecyclerView

    private val userList = ArrayList<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        etSearch = findViewById(R.id.etSearch)
        recyclerView = findViewById(R.id.recyclerUsers)

        recyclerView.layoutManager = LinearLayoutManager(this)

        recyclerView.adapter = UserAdapter(userList)

        etSearch.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                searchUsers(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun searchUsers(query: String) {

        FirebaseFirestore.getInstance()
            .collection("users")
            .orderBy("username")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .get()
            .addOnSuccessListener { documents ->

                userList.clear()

                for (doc in documents) {

                    val user = User(
                        userId = doc.getString("userId") ?: "",
                        username = doc.getString("username") ?: "",
                        profileImage = doc.getString("profileImage") ?: ""
                    )

                    userList.add(user)
                }

                recyclerView.adapter?.notifyDataSetChanged()
            }
    }
}