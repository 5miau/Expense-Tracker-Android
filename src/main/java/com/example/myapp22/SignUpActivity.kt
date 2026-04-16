package com.example.myapp22

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class SignUpActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val db = DatabaseHelper(this)
        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)

        btnSignUp?.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            // التحقق من البيانات (Validation)
            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Invalid email format"
            } else if (pass.length < 6) {
                etPassword.error = "Password must be at least 6 characters"
            } else {
                val success = db.addUser(name, email, pass)
                if (success) {
                    // حفظ إيميل المستخدم الحالي عشان الـ Home يعرف من هو
                    val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.putString("current_user_email", email)
                    editor.apply()

                    Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Registration failed (Email might exist)", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvGoToLogin?.setOnClickListener {
            // تأكدي أن اسم الأكتيفيتي SignInActivity صحيح عندك
            startActivity(Intent(this, SignInActivity::class.java))
        }
    }
}