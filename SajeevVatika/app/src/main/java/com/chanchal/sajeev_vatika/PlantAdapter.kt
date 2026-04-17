package com.chanchal.sajeev_vatika

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PlantAdapter(private var plantList: MutableList<Plant>) : // Changed to MutableList
    RecyclerView.Adapter<PlantAdapter.PlantViewHolder>() {

    class PlantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPlantImage: ImageView = view.findViewById(R.id.ivPlantImage)
        val tvCommonName: TextView = view.findViewById(R.id.tvCommonName)
        val tvScientificName: TextView = view.findViewById(R.id.tvScientificName)
        val tvPlantCategory: TextView = view.findViewById(R.id.tvPlantCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plant, parent, false)
        return PlantViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        val currentPlant = plantList[position]

        holder.tvCommonName.text = currentPlant.CommonName ?: "Unknown Plant"
        holder.tvScientificName.text = currentPlant.ScientificName ?: "N/A"
        holder.tvPlantCategory.text = "🏷️ ${currentPlant.Category ?: "Plant"}"

        // --- GLIDE PERFORMANCE FIX ---
        // .override(300, 300) prevents RAM from crashing on API 36
        Glide.with(holder.itemView.context)
            .load(currentPlant.imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .override(300, 300)
            .thumbnail(0.1f)
            .into(holder.ivPlantImage)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, PlantDetailsActivity::class.java)
            intent.putExtra("EXTRA_PLANT", currentPlant)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = plantList.size

    // --- HIGH-PERFORMANCE METHODS ---

    // 1. Use this for the FIRST LOAD or a NEW FILTER
    fun updateList(newList: List<Plant>) {
        this.plantList = newList.toMutableList()
        notifyDataSetChanged()
    }

    // 2. Use this for SCROLLING DOWN (Infinite Scroll)
    // This stops the "lag" when loading page 2, 3, etc.
    fun addItems(newItems: List<Plant>) {
        val startPosition = plantList.size
        plantList.addAll(newItems)
        notifyItemRangeInserted(startPosition, newItems.size)
    }
}