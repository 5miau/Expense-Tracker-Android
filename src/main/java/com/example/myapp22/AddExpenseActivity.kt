package com.example.myapp22

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class AddExpenseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        val etAmount = findViewById<EditText>(R.id.etAmount)
        val etCategory = findViewById<EditText>(R.id.etCategory)
        val etDate = findViewById<EditText>(R.id.etDate)
        val btnSave = findViewById<Button>(R.id.btnSaveExpense)
        val rgType = findViewById<RadioGroup>(R.id.rgType)

        val dbHelper = DatabaseHelper(this)
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                etDate.setText("$year-${month + 1}-$day")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSave.setOnClickListener {
            val amountStr = etAmount.text.toString()
            val category = etCategory.text.toString()
            val date = etDate.text.toString()

            // سحب الإيميل المسجل حالياً
            val userEmail = sharedPref.getString("current_user_email", "") ?: ""

            val selectedTypeId = rgType.checkedRadioButtonId
            val type = if (selectedTypeId == R.id.rbIncome) "Income" else "Expense"

            if (amountStr.isNotEmpty() && category.isNotEmpty() && date.isNotEmpty() && userEmail.isNotEmpty()) {
                val amount = amountStr.toDoubleOrNull() ?: 0.0
                val isSaved = dbHelper.addTransaction(type, category, amount, date, userEmail)

                if (isSaved) {
                    Toast.makeText(this, "Success!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Database Error!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}