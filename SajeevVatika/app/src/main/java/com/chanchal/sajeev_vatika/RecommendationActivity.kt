package com.chanchal.sajeev_vatika

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecommendationActivity : AppCompatActivity() {

    private lateinit var etAiPrompt: TextInputEditText
    private lateinit var btnAiRecommend: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recommendation)

        // Initialize new AI views
        etAiPrompt = findViewById(R.id.etAiPrompt)
        btnAiRecommend = findViewById(R.id.btnAiRecommend)

        btnAiRecommend.setOnClickListener {
            val userDescription = etAiPrompt.text.toString().trim()

            if (userDescription.length < 10) {
                Toast.makeText(this, "Please describe your space in more detail (min 10 chars)", Toast.LENGTH_SHORT).show()
            } else {
                fetchAiRecommendations(userDescription)
            }
        }
    }

    private fun fetchAiRecommendations(query: String) {
        val requestBody = mapOf("prompt" to query)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance.getAiRecommendation(requestBody)

                if (response.isSuccessful) {
                    val recommendations = response.body()?.recommendations
                    if (!recommendations.isNullOrEmpty()) {

                        // We take the first AI suggestion
                        val topMatch = recommendations[0]

                        lifecycleScope.launch(Dispatchers.IO) {
                            // Now 'topMatch.id' will NOT show an error!
                            val detailResponse = RetrofitClient.instance.getPlantById(topMatch.id)

                            withContext(Dispatchers.Main) {
                                if (detailResponse.isSuccessful) {
                                    val fullPlant = detailResponse.body()
                                    val intent = Intent(this@RecommendationActivity, PlantDetailsActivity::class.java)
                                    intent.putExtra("EXTRA_PLANT", fullPlant)
                                    startActivity(intent)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("SajeevVatika", "Error: ${e.message}")
            }
        }
    }
}