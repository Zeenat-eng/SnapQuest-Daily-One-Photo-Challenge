package com.example.snapquest

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class UploadActivity : AppCompatActivity() {

    private lateinit var imagePreview: ImageView
    private lateinit var btnSelectImage: Button
    private lateinit var btnUpload: Button
    private lateinit var etCaption: EditText
    private lateinit var progressBar: ProgressBar

    private var imageUri: Uri? = null

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    companion object {
        private const val PICK_IMAGE_REQUEST = 1001
    }

    private val SUPABASE_URL = "https://sfhwqsbgpukthpqhwtmd.supabase.co"
    private val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InNmaHdxc2JncHVrdGhwcWh3dG1kIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY5NDQ0OTUsImV4cCI6MjA5MjUyMDQ5NX0.b3MWmaubBdYqbzCEWbH3E3lSQpGCr3grHzapR_EwkGI"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        imagePreview = findViewById(R.id.imagePreview)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnUpload = findViewById(R.id.btnUpload)
        etCaption = findViewById(R.id.etCaption)
        progressBar = findViewById(R.id.progressBar)

        progressBar.visibility = View.GONE

        btnSelectImage.setOnClickListener {
            openImagePicker()
        }

        btnUpload.setOnClickListener {
            checkAndUploadPhoto()
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null &&
            data.data != null
        ) {
            imageUri = data.data
            imagePreview.setImageURI(imageUri)

        }
    }

    private fun checkAndUploadPhoto() {
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        if (imageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = user.uid
        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        progressBar.visibility = View.VISIBLE

        firestore.collection("posts")
            .whereEqualTo("userId", userId)
            .whereEqualTo("date", todayDate)
            .get()
            .addOnSuccessListener { documents ->

                if (!documents.isEmpty) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this,
                        "You already uploaded today!",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    uploadImageToSupabase(userId, todayDate)
                }

            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Supabase Upload Function
    private fun uploadImageToSupabase(userId: String, date: String) {

        val fileName = "${UUID.randomUUID()}.jpg"

        Thread {
            try {
                val inputStream: InputStream? = contentResolver.openInputStream(imageUri!!)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes == null) {
                    runOnUiThread {
                        progressBar.visibility = View.GONE
                        Toast.makeText(this, "Image error", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                val url = URL("$SUPABASE_URL/storage/v1/object/images/$fileName")
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.setRequestProperty("Authorization", "Bearer $SUPABASE_KEY")
                connection.setRequestProperty("apikey", SUPABASE_KEY)
                connection.setRequestProperty("Content-Type", "image/jpeg")
                connection.setRequestProperty("x-upsert", "true")
                connection.doOutput = true

                val outputStream = connection.outputStream
                outputStream.write(bytes)
                outputStream.flush()
                outputStream.close()

                val responseCode = connection.responseCode

                if (responseCode == 200 || responseCode == 201) {

                    val imageUrl =
                        "$SUPABASE_URL/storage/v1/object/public/images/$fileName"

                    runOnUiThread {
                        savePostToFirestore(userId, date, imageUrl)
                    }

                } else {

                    val errorMsg = connection.errorStream?.bufferedReader()?.readText()

                    runOnUiThread {
                        progressBar.visibility = View.GONE
                        Toast.makeText(
                            this,
                            "Upload failed: $responseCode\n$errorMsg",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                connection.disconnect()

            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun savePostToFirestore(userId: String, date: String, imageUrl: String) {

        val user = auth.currentUser
        val caption = etCaption.text.toString().trim()
        val username = user?.displayName ?: user?.email ?: "User"

        val post = hashMapOf(
            "userId" to userId,
            "username" to username,
            "imageUrl" to imageUrl,
            "caption" to caption,
            "date" to date,
            "timestamp" to System.currentTimeMillis(),
            "likesCount" to 0
        )

        firestore.collection("posts")
            .add(post)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Uploaded successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}