package com.example.monthlyexpensetracker

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monthlyexpensetracker.adapter.ExpenseAdapter
import com.example.monthlyexpensetracker.data.ExpenseDatabaseHelper
import com.example.monthlyexpensetracker.databinding.ActivityExpenseListBinding
import java.text.NumberFormat
import java.util.Locale

class ExpenseListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExpenseListBinding
    private lateinit var databaseHelper: ExpenseDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityExpenseListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = ExpenseDatabaseHelper(this)

        setupActions()
        loadSummary()
        setupRecyclerView()
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadSummary() {
        val totalAmount = databaseHelper.getTotalAmount()
        val transactionCount = databaseHelper.getExpenseCount()

        binding.tvListTotal.text = formatRupiah(totalAmount)
        binding.tvListCount.text = transactionCount.toString()
    }

    private fun setupRecyclerView() {
        val expenseList = databaseHelper.getAllExpenses()

        if (expenseList.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvExpenses.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvExpenses.visibility = View.VISIBLE

            binding.rvExpenses.layoutManager = LinearLayoutManager(this)
            binding.rvExpenses.adapter = ExpenseAdapter(expenseList)
        }
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        return formatter.format(amount)
    }
}