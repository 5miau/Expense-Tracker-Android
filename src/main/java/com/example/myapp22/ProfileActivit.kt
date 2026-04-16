package com.example.myapp22

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val etName = findViewById<EditText>(R.id.etProfileName)
        val etEmail = findViewById<EditText>(R.id.etProfileEmail)
        val btnSave = findViewById<Button>(R.id.btnSaveChanges)
        val btnLogout = findViewById<LinearLayout>(R.id.btnLogout)
        val tvDeleteAccount = findViewById<TextView>(R.id.tvDeleteAccount) // تعريف الزر الجديد

        val dbHelper = DatabaseHelper(this)
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        // 1. تحميل البيانات الحالية (جلب الاسم الحقيقي المخزن)
        val oldEmail = sharedPref.getString("current_user_email", "") ?: ""
        val savedName = sharedPref.getString("current_user_name", "")
        etName.setText(savedName)
        etEmail.setText(oldEmail)

        // 2. زر حفظ التعديلات
        btnSave.setOnClickListener {
            val newName = etName.text.toString()
            val newEmail = etEmail.text.toString()

            if (newName.isNotEmpty() && newEmail.isNotEmpty()) {
                val isUpdated = dbHelper.updateUserName(oldEmail, newName)
                if (isUpdated) {
                    with(sharedPref.edit()) {
                        putString("current_user_name", newName)
                        putString("current_user_email", newEmail)
                        apply()
                    }
                    Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. زر تسجيل الخروج
        btnLogout.setOnClickListener {
            sharedPref.edit().clear().apply()
            val intent = Intent(this, SignInActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // 4. زر حذف الحساب (الجديد)
        tvDeleteAccount.setOnClickListener {
            val userEmail = sharedPref.getString("current_user_email", "") ?: ""

            if (userEmail.isNotEmpty()) {
                // استدعاء دالة الحذف من الـ DatabaseHelper
                val isDeleted = dbHelper.deleteUser(userEmail)

                if (isDeleted) {
                    sharedPref.edit().clear().apply() // مسح الجلسة
                    Toast.makeText(this, "Account Deleted", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, SignInActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Error deleting account", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}