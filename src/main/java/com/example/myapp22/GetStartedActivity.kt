package com.example.myapp22

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button

class GetStartedActivity : Activity() { // استخدام Activity العادية لضمان عدم وجود أخطاء

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_get_started) // تأكدي أن هذا هو اسم ملف الـ XML الذي أرسلتيه

        val btnGetStarted = findViewById<Button>(R.id.btnGetStarted)
        btnGetStarted?.setOnClickListener {
            // عند الضغط على الزر ننتقل لصفحة تسجيل الدخول
            val intent = Intent(this, SignInActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}