package com.chanchal.sajeev_vatika

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class CommunityActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PostAdapter
    private var postList = mutableListOf<CommunityPost>()
    private var loggedInUser: String = ""
    private var selectedImageUri: Uri? = null
    private var ivDialogPreview: ImageView? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            ivDialogPreview?.setPadding(0, 0, 0, 0)
            ivDialogPreview?.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_community)

        recyclerView = findViewById(R.id.rvCommunity)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        val sharedPref = getSharedPreferences("SajeevPref", Context.MODE_PRIVATE)
        loggedInUser = sharedPref.getString("USERNAME_KEY", "Guest") ?: "Guest"

        // FIXED: Now handles both EDIT and DELETE actions
        adapter = PostAdapter(postList, loggedInUser) { post, action ->
            when (action) {
                "DELETE" -> confirmDelete(post)
                "EDIT" -> showEditDialog(post)
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fabAdd.setOnClickListener { showPostDialog() }
        loadAllPosts()
    }

    private fun loadAllPosts() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getAllPosts()
                if (response.isSuccessful) {
                    val posts = response.body()?.results ?: emptyList()
                    postList.clear()
                    postList.addAll(posts)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Log.e("Community", "Load Error: ${e.message}")
            }
        }
    }

    private fun showPostDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_post_plant, null)
        val etName = dialogView.findViewById<EditText>(R.id.etDialogPlantName)
        val etDesc = dialogView.findViewById<EditText>(R.id.etDialogDescription)
        val btnPick = dialogView.findViewById<Button>(R.id.btnPickImage)
        ivDialogPreview = dialogView.findViewById(R.id.ivDialogPreview)
        val btnSubmit = dialogView.findViewById<Button>(R.id.btnPostSubmit)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnPostCancel)

        selectedImageUri = null
        btnPick.setOnClickListener { pickImageLauncher.launch("image/*") }

        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSubmit.setOnClickListener {
            val name = etName.text.toString()
            if (name.isNotEmpty()) {
                submitPost(name, etDesc.text.toString())
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Plant name is required", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    private fun submitPost(name: String, desc: String) {
        lifecycleScope.launch {
            try {
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val descPart = desc.toRequestBody("text/plain".toMediaTypeOrNull())
                val authorPart = loggedInUser.toRequestBody("text/plain".toMediaTypeOrNull())

                val imagePart = selectedImageUri?.let { uri ->
                    val bytes = contentResolver.openInputStream(uri)?.readBytes()
                    val body = bytes?.toRequestBody("image/*".toMediaTypeOrNull())
                    body?.let { MultipartBody.Part.createFormData("image", "post.jpg", it) }
                }

                val response = RetrofitClient.instance.createPost(namePart, descPart, authorPart, imagePart)
                if (response.isSuccessful) {
                    Toast.makeText(this@CommunityActivity, "Post shared!", Toast.LENGTH_SHORT).show()
                    delay(500)
                    loadAllPosts()
                }
            } catch (e: Exception) {
                Log.e("Community", "Submit Error: ${e.message}")
            }
        }
    }

    // --- NEW: EDIT LOGIC ---
    private fun showEditDialog(post: CommunityPost) {
        val etDescription = EditText(this).apply {
            setText(post.description)
            setPadding(50, 40, 50, 40)
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Description")
            .setView(etDescription)
            .setPositiveButton("Update") { _, _ ->
                val newDesc = etDescription.text.toString()
                if (newDesc.isNotEmpty()) {
                    updatePost(post.id, newDesc)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updatePost(postId: Int, newDescription: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.editPost(postId, newDescription)
                if (response.isSuccessful) {
                    Toast.makeText(this@CommunityActivity, "Post updated!", Toast.LENGTH_SHORT).show()
                    loadAllPosts()
                } else {
                    Toast.makeText(this@CommunityActivity, "Update failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("Community", "Update Error: ${e.message}")
            }
        }
    }

    private fun confirmDelete(post: CommunityPost) {
        AlertDialog.Builder(this)
            .setTitle("Delete Post")
            .setMessage("Are you sure you want to delete this spotting?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.deletePost(post.id)
                        if (response.isSuccessful) {
                            Toast.makeText(this@CommunityActivity, "Post deleted", Toast.LENGTH_SHORT).show()
                            loadAllPosts()
                        }
                    } catch (e: Exception) {
                        Log.e("Community", "Delete Error: ${e.message}")
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}