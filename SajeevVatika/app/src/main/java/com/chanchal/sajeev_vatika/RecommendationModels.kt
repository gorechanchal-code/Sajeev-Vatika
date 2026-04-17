package com.chanchal.sajeev_vatika

// This must match exactly what your Django view expects
data class PlantRequest(

    val water: Float,
    val sun: Float,
    val drought: Float,
    val hardiness: Float,
    val ph: Float,
    val state: String
)

// This matches the JSON returned by your recommendation endpoint
data class RecommendationResponse(
    val recommendations: List<Plant> // This uses the same Plant model we fixed earlier
)
