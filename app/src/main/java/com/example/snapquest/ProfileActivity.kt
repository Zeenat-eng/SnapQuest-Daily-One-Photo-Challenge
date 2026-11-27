package com.example.snapquest

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.bumptech.glide.Glide
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.UserProfileChangeRequest
import java.net.HttpURLConnection
import java.net.URL

class ProfileActivity : AppCompatActivity() {

    private lateinit var ivProfile: ImageView
    private lateinit var tvProfileName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnLogout: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private val postList = ArrayList<Post>()
    private lateinit var adapter: PostAdapter
    private val pickImage = 100
    private var imageUri: Uri? = null


    private val supabaseUri = "https://sfhwqsbgpukthpqhwtmd.supabase.co"
    private val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InNmaHdxc2JncHVrdGhwcWh3dG1kIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY5NDQ0OTUsImV4cCI6MjA5MjUyMDQ5NX0.b3MWmaubBdYqbzCEWbH3E3lSQpGCr3grHzapR_EwkGI"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        ivProfile = findViewById(R.id.ivProfile)
        tvProfileName = findViewById(R.id.tvProfileName)
        tvEmail = findViewById(R.id.tvEmail)
        btnLogout = findViewById(R.id.btnLogout)
        recyclerView = findViewById(R.id.recyclerProfilePosts)

        val btnEdit: Button = findViewById(R.id.btnEditProfile)
        val user = auth.currentUser

        // User Info
        tvProfileName.text = user?.displayName ?: "User"
        tvEmail.text = user?.email ?: ""

        val photoUrl = user?.photoUrl

        if (photoUrl != null) {
            Glide.with(this)
                .load(photoUrl)
                .into(ivProfile)
        }

        // Click Profile Image
        ivProfile.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, pickImage)
        }

        // Edit Name
        btnEdit.setOnClickListener {

            val editText = EditText(this)
            editText.hint = "Enter new name"

            AlertDialog.Builder(this)
                .setTitle("Edit Name")
                .setView(editText)
                .setPositiveButton("Save") { _, _ ->

                    val newName = editText.text.toString()

                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(newName)
                        .build()

                    user?.updateProfile(profileUpdates)

                    tvProfileName.text = newName
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // RecyclerView
        adapter = PostAdapter(postList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadUserPosts()

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    // Image Result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == pickImage && resultCode == Activity.RESULT_OK && data != null) {

            imageUri = data.data
            ivProfile.setImageURI(imageUri)
            uploadToSupabase(imageUri!!)
        }
    }

    // Supabase Upload Function
    private fun uploadToSupabase(uri: Uri) {

        val user = auth.currentUser ?: return
        val fileName = "profile_${user.uid}_${System.currentTimeMillis()}.jpg"

        Thread {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()

                val url = URL("$supabaseUri/storage/v1/object/profile/$fileName")
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.setRequestProperty("Authorization", "Bearer $supabaseKey")
                connection.setRequestProperty("apikey", supabaseKey)
                connection.setRequestProperty("Content-Type", "image/jpeg")
                connection.doOutput = true

                connection.outputStream.write(bytes)
                connection.outputStream.flush()
                connection.outputStream.close()

                if (connection.responseCode == 200 || connection.responseCode == 201) {

                    val imageUrl =
                        "$supabaseUri/storage/v1/object/public/profile/$fileName"

                    runOnUiThread {

                        // Save in firebase auth
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setPhotoUri(Uri.parse(imageUrl))
                            .build()

                        user.updateProfile(profileUpdates)

                        Glide.with(this)
                            .load(imageUrl)
                            .into(ivProfile)

                        Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    runOnUiThread {
                        Toast.makeText(this, "Upload failed", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    // Load Posts

    private fun loadUserPosts() {

        val userId = auth.currentUser?.uid ?: return

        firestore.collection("posts")
            .whereEqualTo("userId", userId)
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
                Toast.makeText(this, "Failed to load profile posts", Toast.LENGTH_SHORT).show()
            }
    }
}