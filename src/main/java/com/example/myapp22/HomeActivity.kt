package com.example.myapp22

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        updateDashboard()

        findViewById<CardView>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<Button>(R.id.btnAddExpense).setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java))
        }
    }

    private fun updateDashboard() {
        val dbHelper = DatabaseHelper(this)
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userEmail = sharedPref.getString("current_user_email", "") ?: ""
        val userName = sharedPref.getString("current_user_name", "User")

        // تحديث النص في الواجهة
        findViewById<TextView>(R.id.txtUserName).text = "Welcome, $userName"

        val income = dbHelper.getTotalIncome(userEmail)
        val expense = dbHelper.getTotalExpenses(userEmail)

        findViewById<TextView>(R.id.txtTotalBalance).text = "SAR ${income - expense}"
        findViewById<TextView>(R.id.txtIncome).text = "﷼ ${income.toInt()}"
        findViewById<TextView>(R.id.txtExpense).text = "﷼ ${expense.toInt()}"

        // تحديث الـ Progress Bar
        val progress = findViewById<ProgressBar>(R.id.pieChartProgress)
        val percentTv = findViewById<TextView>(R.id.txtPercentage)
        if (income > 0) {
            val p = ((expense / income) * 100).toInt()
            progress.progress = p
            percentTv.text = "$p%"
        } else {
            progress.progress = 0
            percentTv.text = "0%"
        }

        // تحديث الـ RecyclerView
        val rvTransactions = findViewById<RecyclerView>(R.id.rvTransactions)
        val transactionList = dbHelper.getAllTransactions(userEmail)
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = TransactionAdapter(transactionList)
    }

    class TransactionAdapter(private val list: List<Map<String, String>>) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {
        class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val title = v.findViewById<TextView>(android.R.id.text1)
            val details = v.findViewById<TextView>(android.R.id.text2)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val data = list[position]
            holder.title.text = "${data["title"]} - ${data["date"]}"
            holder.details.text = "SAR ${data["amount"]}"
            holder.details.setTextColor(if (data["type"] == "Income") Color.GREEN else Color.RED)
        }
        override fun getItemCount() = list.size
    }

    override fun onResume() {
        super.onResume()
        updateDashboard() // لضمان تحديث البيانات عند العودة من إضافة مصروف
    }
}