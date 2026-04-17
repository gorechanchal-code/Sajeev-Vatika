package com.chanchal.sajeev_vatika

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private var posts: MutableList<CommunityPost>,
    private val loggedInUser: String,
    private val onActionClick: (CommunityPost, String) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPlantName: TextView = view.findViewById(R.id.tvPostPlantName)
        val tvDescription: TextView = view.findViewById(R.id.tvPostDescription)
        val tvAuthor: TextView = view.findViewById(R.id.tvPostAuthor)
        val ivPostImage: ImageView = view.findViewById(R.id.ivPostImage)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditPost)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeletePost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_community_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.tvPlantName.text = post.plant_name
        holder.tvDescription.text = post.description
        holder.tvAuthor.text = "Spotted by: ${post.author}"

        // 1. Define your Base URL (MUST match your RetrofitClient IP)
        val baseUrl = "http://192.168.29.31:8000" // Replace x.x with your real IP

        // 2. Combine the base with the image path
        val fullImageUrl = if (post.image_url?.startsWith("http") == true) {
            post.image_url
        } else {
            baseUrl + post.image_url
        }

        // 3. Load with Glide
        Glide.with(holder.itemView.context)
            .load(fullImageUrl)
            .placeholder(R.drawable.ic_plant_placeholder)
            .error(R.drawable.ic_plant_placeholder) // Show placeholder if image fails
            .into(holder.ivPostImage)

        // Logic: Show Edit/Delete ONLY if user owns the post and isn't a Guest
        if (loggedInUser != "Guest" && post.author == loggedInUser) {
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnDelete.visibility = View.VISIBLE
        } else {
            holder.btnEdit.visibility = View.GONE
            holder.btnDelete.visibility = View.GONE
        }

        holder.btnEdit.setOnClickListener { onActionClick(post, "EDIT") }
        holder.btnDelete.setOnClickListener { onActionClick(post, "DELETE") }
    }

    override fun getItemCount() = posts.size
}