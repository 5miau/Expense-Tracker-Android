package com.example.myapp22

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "UserDB", null, 3) {

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT)")

        db?.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "amount DOUBLE, " +
                "type TEXT, " +
                "category TEXT, " +
                "date TEXT, " +
                "user_email TEXT)") // أضفنا هذا العمود للربط
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS users")
        db?.execSQL("DROP TABLE IF EXISTS transactions")
        onCreate(db)
    }

    fun addUser(name: String, email: String, pass: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("email", email)
            put("password", pass)
        }
        val result = db.insert("users", null, values)
        return result != -1L
    }

    fun checkUser(email: String, pass: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM users WHERE email=? AND password=?", arrayOf(email, pass))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserName(email: String): String {
        var name = "User"
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT name FROM users WHERE email=?", arrayOf(email))
        if (cursor.moveToFirst()) name = cursor.getString(0)
        cursor.close()
        return name
    }

    fun updateUserName(oldEmail: String, newName: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply { put("name", newName) }
        val result = db.update("users", values, "email=?", arrayOf(oldEmail))
        return result > 0
    }

    // حفظ المصروف مع إيميل صاحبه
    fun addTransaction(type: String, category: String, amount: Double, date: String, email: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("title", category)
            put("amount", amount)
            put("type", type)
            put("category", category)
            put("date", date)
            put("user_email", email)
        }
        val result = db.insert("transactions", null, values)
        return result != -1L
    }

    // حساب الدخل الخاص بالمستخدم الحالي فقط
    fun getTotalIncome(email: String): Double {
        var total = 0.0
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT SUM(amount) FROM transactions WHERE type='Income' AND user_email=?", arrayOf(email))
        if (cursor.moveToFirst()) total = cursor.getDouble(0)
        cursor.close()
        return total
    }

    // حساب المصاريف الخاصة بالمستخدم الحالي فقط
    fun getTotalExpenses(email: String): Double {
        var total = 0.0
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT SUM(amount) FROM transactions WHERE type='Expense' AND user_email=?", arrayOf(email))
        if (cursor.moveToFirst()) total = cursor.getDouble(0)
        cursor.close()
        return total
    }

    // جلب العمليات الخاصة بالمستخدم الحالي فقط
    fun getAllTransactions(email: String): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM transactions WHERE user_email=? ORDER BY date DESC", arrayOf(email))
        if (cursor.moveToFirst()) {
            do {
                val map = mapOf(
                    "title" to cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    "amount" to cursor.getDouble(cursor.getColumnIndexOrThrow("amount")).toString(),
                    "type" to cursor.getString(cursor.getColumnIndexOrThrow("type")),
                    "date" to cursor.getString(cursor.getColumnIndexOrThrow("date"))
                )
                list.add(map)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteUser(email: String): Boolean {
        val db = this.writableDatabase
        val result = db.delete("users", "email=?", arrayOf(email))
        return result > 0
    }
}