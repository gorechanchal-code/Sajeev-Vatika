package com.chanchal.sajeev_vatika

import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class PlantDetailsActivity : AppCompatActivity() { // <--- Class Starts Here

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_details)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val plant: Plant? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("EXTRA_PLANT", Plant::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Plant>("EXTRA_PLANT")
        }

        plant?.let { data ->
            // --- HEADER SECTION ---
            findViewById<TextView>(R.id.tvPlantName).text = data.CommonName
            findViewById<TextView>(R.id.tvScientific).text = "🔬 Scientific: ${data.ScientificName ?: "N/A"}"
            findViewById<TextView>(R.id.tvLocalName).text = "📍 Local: ${data.LocalName ?: "N/A"}"
            findViewById<TextView>(R.id.tvFlowering).text = "🌸 Flowering: ${data.Flowering ?: "N/A"}"

            // --- CARE SECTION ---
            val pruningDisplay = calculateDayInterval(data.Pruning?.toString() ?: "0")
            val fertilizerDisplay = calculateDayInterval(data.Fertilizer?.toString() ?: "0")

            findViewById<TextView>(R.id.tvClimate).text = "☁️ Climate: ${data.Climate ?: "N/A"}"
            findViewById<TextView>(R.id.tvHeight).text = "📏 Max Height: ${data.Height?.toString() ?: "0"}m"
            findViewById<TextView>(R.id.tvPruning).text = "✂️ Pruning: $pruningDisplay"
            findViewById<TextView>(R.id.tvFertilizer).text = "🧪 Fertilizer: $fertilizerDisplay"

            // --- SOIL TYPE SECTION ---
            findViewById<TextView>(R.id.tvSoilType).text = "🪨 Soil: ${data.SoilTypePreference ?: "N/A"}"

            // --- ECOLOGICAL SECTION ---
            findViewById<TextView>(R.id.tvCategory).text = "🏷️ Category: ${data.Category ?: "N/A"}"
            findViewById<TextView>(R.id.tvRegion).text = "🗺️ State: ${data.Region ?: "N/A"}"
            findViewById<TextView>(R.id.tvPlantType).text = "🌳 Type: ${data.PlantType ?: "N/A"}"
            findViewById<TextView>(R.id.tvRole).text = "🌿 Role: ${data.Role ?: "N/A"}"
            findViewById<TextView>(R.id.tvCarbon).text = "🌍 CO2 Absorption: ${data.Carbon?.toString() ?: "N/A"} kg/yr"

            // --- IMAGE SECTION ---
            Glide.with(this)
                .load(data.imageUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(android.R.drawable.ic_menu_report_image)
                .into(findViewById<ImageView>(R.id.ivPlantLargeImage))
        }
    }

    // This MUST stay inside the class braces
    private fun calculateDayInterval(frequency: String?): String {
        if (frequency.isNullOrBlank() || frequency == "0" || frequency == "0.0") return "as needed"

        return try {
            val freqNum = frequency.toDouble()
            if (freqNum > 0) {
                val days = (30 / freqNum).toInt()
                if (days >= 30) "every ${days / 30} month(s)" else "every $days days"
            } else "as needed"
        } catch (e: Exception) {
            frequency
        }
    }

    // This MUST stay inside the class braces
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

} // <--- Class Ends Here (Make sure there is no code after this)