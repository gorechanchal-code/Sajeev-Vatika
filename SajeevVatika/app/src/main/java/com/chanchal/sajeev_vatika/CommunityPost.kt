package com.chanchal.sajeev_vatika

import com.google.gson.annotations.SerializedName

data class CommunityPost(
    val id: Int,
    @SerializedName("author") val author: String,
    @SerializedName("plant_name") val plant_name: String,
    @SerializedName("description") val description: String,
    @SerializedName("image") val image_url: String?, // This will be the URL from Django
    @SerializedName("created_at") val created_at: String
)

data class CommunityPaginatedResponse(
    val count: Int,
    val results: List<CommunityPost>
)
