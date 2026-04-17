package com.chanchal.sajeev_vatika

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // 1. Initialize Views (Expert Help/Services is now gone)
        val tvWelcomeName = findViewById<TextView>(R.id.tvWelcomeName)
        val cardSmartSuggest = findViewById<CardView>(R.id.cardSmartSuggest)
        val cardCommunity = findViewById<CardView>(R.id.cardCommunity)
        val cardNurseries = findViewById<CardView>(R.id.cardNurseries)
        val cardMyGarden = findViewById<CardView>(R.id.cardMyGarden)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // 2. Get Session Data
        val sharedPref = getSharedPreferences("SajeevPref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("USERNAME_KEY", "Guest") ?: "Guest"

        // 3. Set Greeting & UI State
        tvWelcomeName.text = "Welcome, $username!"

        if (username == "Guest") {
            btnLogout.text = "Login"
            // Use hex directly for safety if color resources aren't defined
            btnLogout.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"))
        } else {
            btnLogout.text = "Logout"
            btnLogout.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F"))
        }

        // --- 4. CLICK LISTENERS ---

        // My Personal Garden (Now your Hero Feature)
        cardMyGarden.setOnClickListener {
            if (username == "Guest") {
                Toast.makeText(this, "Please Login to manage your garden!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, LoginActivity::class.java))
            } else {
                startActivity(Intent(this, MyGardenActivity::class.java))
            }
        }

        // Smart Suggestion (Plantiva AI)
        cardSmartSuggest.setOnClickListener {
            startActivity(Intent(this, RecommendationActivity::class.java))
        }

        // Community Sightings
        cardCommunity.setOnClickListener {
            try {
                startActivity(Intent(this, CommunityActivity::class.java))
            } catch (e: Exception) {
                Log.e("SajeevVatika", "Error opening Community: ${e.message}")
                Toast.makeText(this, "Module under maintenance", Toast.LENGTH_SHORT).show()
            }
        }

        // Find Near Nurseries (Google Maps Intent)
        cardNurseries.setOnClickListener {
            // Updated query to focus on nurseries in Bhilai/Durg area for your BIT project
            val gmmIntentUri = Uri.parse("geo:0,0?q=nursery+near+Bhilai+Durg")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "Google Maps not installed", Toast.LENGTH_SHORT).show()
            }
        }

        // Logout/Login Button Logic
        btnLogout.setOnClickListener {
            sharedPref.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}