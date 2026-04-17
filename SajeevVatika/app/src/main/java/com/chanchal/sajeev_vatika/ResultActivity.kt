package com.chanchal.sajeev_vatika

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This will link to the XML file we create next
        setContentView(R.layout.activity_result)

        val sunScore = intent.getIntExtra("SUN_SCORE", 3)
        val waterScore = intent.getIntExtra("WATER_SCORE", 3)

        Toast.makeText(this, "AI Searching for: Sun $sunScore, Water $waterScore", Toast.LENGTH_LONG).show()
    }
}