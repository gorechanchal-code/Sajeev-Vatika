package com.chanchal.sajeev_vatika

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MyGardenPlant(
    val id: Int,
    val user: Int,
    val plant: Int?,
    val plant_details: Plant?,
    val custom_name: String?,
    val location: String,
    val image: String?,
    val health_status: String,

    // --- UPDATED TRACKING FIELDS ---
    val last_watered: String?,    // Existing
    val last_pruned: String?,     // NEW: For Pruning Chip
    val last_fertilized: String?, // NEW: For Fertilizer Chip
    val created_at: String        // Matches the 'created_at' in Django
) : Parcelable