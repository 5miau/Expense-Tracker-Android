package com.example.myapp22

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper

class SplashActivity : Activity() { // تم التغيير لـ Activity العادية

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // الانتقال التلقائي بعد 2000 مللي ثانية (ثانيتين)
        Handler(Looper.getMainLooper()).postDelayed({
            // تأكدي أن GetStartedActivity أيضاً تستخدم Activity العادية
            val intent = Intent(this, GetStartedActivity::class.java)
            startActivity(intent)
            finish()
        }, 2000)
    }
}