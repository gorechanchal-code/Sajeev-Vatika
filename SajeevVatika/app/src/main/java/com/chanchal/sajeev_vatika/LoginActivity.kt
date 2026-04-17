package com.chanchal.sajeev_vatika

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.etLoginUsername)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvSignUp = findViewById<TextView>(R.id.tvOpenSignUp)

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        btnLogin.setOnClickListener {
            val user = etUsername.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.login(LoginRequest(user, pass))

                    if (response.isSuccessful) {
                        // --- CRITICAL FIX: Match the Key and File used in Dashboard ---
                        val sharedPref = getSharedPreferences("SajeevPref", Context.MODE_PRIVATE)
                        sharedPref.edit().putString("USERNAME_KEY", user).apply()

                        Toast.makeText(this@LoginActivity, "Welcome, $user!", Toast.LENGTH_SHORT).show()

                        // Move to Dashboard explicitly
                        val intent = Intent(this@LoginActivity, DashboardActivity::class.java)
                        intent.putExtra("USER_NAME", user)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("SajeevVatika", "Error: ${e.message}")
                    Toast.makeText(this@LoginActivity, "Server Error", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}