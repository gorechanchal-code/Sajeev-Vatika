package com.chanchal.sajeev_vatika

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val etName = findViewById<EditText>(R.id.etSignUpName)
        val etEmail = findViewById<EditText>(R.id.etSignUpEmail)
        val etPassword = findViewById<EditText>(R.id.etSignUpPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnSignUp = findViewById<Button>(R.id.btnDoSignUp)
        val tvLogin = findViewById<TextView>(R.id.tvOpenLogin)
        val tvHint = findViewById<TextView>(R.id.tvPasswordHint)

        tvLogin.setOnClickListener { finish() }

        // --- 1. PASSWORD STRENGTH VALIDATOR ---
        etPassword.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val pass = s.toString()
                when {
                    pass.isEmpty() -> {
                        tvHint.text = "Must be 8+ characters with a number."
                        tvHint.setTextColor(Color.GRAY)
                    }
                    pass.length < 8 -> {
                        tvHint.text = "❌ Too short (need 8 characters)"
                        tvHint.setTextColor(Color.RED)
                    }
                    !pass.any { it.isDigit() } -> {
                        tvHint.text = "❌ Add at least one number (0-9)"
                        tvHint.setTextColor(Color.RED)
                    }
                    else -> {
                        tvHint.text = "✅ Password looks strong!"
                        tvHint.setTextColor(Color.parseColor("#4CAF50"))
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
        })

        // --- 2. EYE TOGGLE FOR PASSWORD ---
        etPassword.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                // CompoundDrawables[2] is the Right (End) drawable
                if (event.rawX >= (etPassword.right - etPassword.compoundDrawables[2].bounds.width() - 50)) {
                    if (etPassword.transformationMethod == PasswordTransformationMethod.getInstance()) {
                        etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                    } else {
                        etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                    }
                    etPassword.setSelection(etPassword.text.length) // Keep cursor at the end
                    return@setOnTouchListener true
                }
            }
            false
        }

        // --- 3. EYE TOGGLE FOR CONFIRM PASSWORD ---
        etConfirmPassword.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (etConfirmPassword.right - etConfirmPassword.compoundDrawables[2].bounds.width() - 50)) {
                    if (etConfirmPassword.transformationMethod == PasswordTransformationMethod.getInstance()) {
                        etConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                    } else {
                        etConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                    }
                    etConfirmPassword.setSelection(etConfirmPassword.text.length)
                    return@setOnTouchListener true
                }
            }
            false
        }

        // --- 4. SIGN UP LOGIC ---
        btnSignUp.setOnClickListener {
            val user = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()

            if (user.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.length < 8 || !pass.any { it.isDigit() }) {
                Toast.makeText(this, "Please create a stronger password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val request = SignUpRequest(
                        username = user,
                        email = email,
                        password = pass,
                        confirmPassword = confirmPass
                    )
                    val response = RetrofitClient.instance.signup(request)
                    if (response.isSuccessful) {
                        Toast.makeText(this@SignUpActivity, "Welcome to Sajeev Vatika!", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@SignUpActivity, "User already exists or Signup failed", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@SignUpActivity, "Server Error: Check Connection", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
