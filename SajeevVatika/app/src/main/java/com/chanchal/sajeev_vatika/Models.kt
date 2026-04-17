package com.chanchal.sajeev_vatika
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue
import com.google.gson.annotations.SerializedName


// --- 1. AUTH MODELS ---
data class LoginRequest(
    val username: String,
    val password: String  // Changed from 'pass' to 'password'
)

data class SignUpRequest(
    val username: String,
    val email: String,
    val password: String, // Changed from 'pass' to 'password'
    @SerializedName("confirm_password") val confirmPassword: String
)

data class AuthResponse(
    val status: String,
    val message: String
)

// --- 3. THE PLANT DATA OBJECT (Final Version) ---
@Parcelize
data class Plant(
    val id: Int,
    @SerializedName("name", alternate = ["CommonName"]) val CommonName: String? = null,
    @SerializedName("scientific_name", alternate = ["ScientificName"]) val ScientificName: String? = null,
    @SerializedName("category", alternate = ["Category"]) val Category: String? = null,
    @SerializedName("image_url", alternate = ["imageUrl"]) val imageUrl: String? = null,
    @SerializedName("local_name", alternate = ["LocalName"]) val LocalName: String? = null,
    @SerializedName("pruning_frequency", alternate = ["Pruning"]) val Pruning: @RawValue Any? = null,
    @SerializedName("fertilizer_need", alternate = ["Fertilizer"]) val Fertilizer: @RawValue Any? = null,
    @SerializedName("max_height", alternate = ["Height"]) val Height: @RawValue Any? = null,
    @SerializedName("carbon_sequestration_potential", alternate = ["Carbon"]) val Carbon: @RawValue Any? = null,
    @SerializedName("flowering_season", alternate = ["Flowering"]) val Flowering: String? = null,
    @SerializedName("soil_type", alternate = ["SoilTypePreference"]) val SoilTypePreference: String? = null,
    @SerializedName("region_state_in_india", alternate = ["Region"]) val Region: String? = null,
    @SerializedName("use_ecological_role", alternate = ["Role"]) val Role: String? = null,
    @SerializedName("plant_type", alternate = ["PlantType"]) val PlantType: String? = null,
    @SerializedName("climate_suitability", alternate = ["Climate"]) val Climate: String? = null
) : Parcelable
