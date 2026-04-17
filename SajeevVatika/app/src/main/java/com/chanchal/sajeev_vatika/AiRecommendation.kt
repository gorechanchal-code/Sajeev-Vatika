package com.chanchal.sajeev_vatika

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// In SajeevVatikaApi.kt or a new file
@Parcelize
data class AiRecommendationResponse(
    val recommendations: List<Plant> // Reuse your existing Plant model
) : Parcelable

// Make sure your existing Plant model is Parcelable for the Intent to work