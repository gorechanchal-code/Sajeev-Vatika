package com.chanchal.sajeev_vatika

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*


class MyGardenAdapter(
    private val plants: List<MyGardenPlant>,
    private val onWaterClick: (Int) -> Unit,
    private val onPruneClick: (Int) -> Unit,
    private val onFertilizeClick: (Int) -> Unit,
    private val onEditClick: (MyGardenPlant) -> Unit,
    private val onDeleteClick: (MyGardenPlant) -> Unit
) : RecyclerView.Adapter<MyGardenAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPlantImage: ImageView = view.findViewById(R.id.ivPlantImage)
        val tvPlantName: TextView = view.findViewById(R.id.tvPlantName)
        val tvPlantLocation: TextView = view.findViewById(R.id.tvPlantLocation) // Added
        val chipHealthStatus: Chip = view.findViewById(R.id.chipHealthStatus)
        val pbWaterLevel: ProgressBar = view.findViewById(R.id.pbWaterLevel)
        val chipWaterTask: Chip = view.findViewById(R.id.chipWaterTask)
        val chipPruneTask: Chip = view.findViewById(R.id.chipPruneTask)
        val chipFertilizeTask: Chip = view.findViewById(R.id.chipFertilizeTask)
        val btnWater: Button = view.findViewById(R.id.btnWater)
        val btnEditPlant: ImageButton = view.findViewById(R.id.btnEditPlant)
        val btnDeletePlant: ImageButton = view.findViewById(R.id.btnDeletePlant)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_my_garden, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = plants[position]

        // 1. Basic Data & Location
        holder.tvPlantName.text = item.custom_name
        holder.tvPlantLocation.text = "Location: ${item.location}"

        // 2. Tracking Logic
        val waterDays = getDaysDiff(item.last_watered)
        val progress = (100 - (waterDays * 25)).toInt().coerceIn(0, 100)
        holder.pbWaterLevel.progress = progress

        // 3. HEALTH LABEL LOGIC (Upper Right)
        if (waterDays >= 2) {
            holder.chipHealthStatus.text = "THIRSTY"
            holder.chipHealthStatus.setChipBackgroundColorResource(android.R.color.holo_red_dark)
            holder.chipWaterTask.setChipBackgroundColorResource(android.R.color.holo_red_light)
        } else {
            holder.chipHealthStatus.text = "HEALTHY"
            holder.chipHealthStatus.setChipBackgroundColorResource(android.R.color.holo_green_dark)
            holder.chipWaterTask.setChipBackgroundColorResource(android.R.color.white)
        }

        // 4. INSTANT UI FEEDBACK ON CLICK
        holder.btnWater.setOnClickListener {
            holder.btnWater.setBackgroundColor(Color.parseColor("#4CAF50")) // Turn Green
            holder.btnWater.text = "WATERING..."
            onWaterClick(item.id)
        }

        holder.chipPruneTask.setOnClickListener {
            holder.chipPruneTask.setChipBackgroundColorResource(android.R.color.holo_blue_light) // Turn Blue
            onPruneClick(item.id)
        }

        holder.chipFertilizeTask.setOnClickListener {
            holder.chipFertilizeTask.setChipBackgroundColorResource(android.R.color.holo_purple) // Turn Purple
            onFertilizeClick(item.id)
        }

        // Standard Listeners
        holder.btnEditPlant.setOnClickListener { onEditClick(item) }
        holder.btnDeletePlant.setOnClickListener { onDeleteClick(item) }

        // Image Loading
        val baseUrl = "http://10.243.107.110:8000" // Update to your laptop IP
        val fullImageUrl = if (item.image?.startsWith("http") == true) item.image
        else "$baseUrl${item.image}"
        Glide.with(holder.itemView.context).load(fullImageUrl).centerCrop().into(holder.ivPlantImage)
    }

    private fun getDaysDiff(dateStr: String?): Long {
        if (dateStr == null) return 0
        return try {
            val cleanDate = dateStr.split(".")[0].replace("Z", "")
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(cleanDate)
            val diffMs = System.currentTimeMillis() - (date?.time ?: System.currentTimeMillis())
            diffMs / (1000 * 60 * 60 * 24)
        } catch (e: Exception) { 0 }
    }

    override fun getItemCount(): Int = plants.size
}
