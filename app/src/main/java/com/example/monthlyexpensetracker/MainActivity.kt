package com.example.monthlyexpensetracker

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.monthlyexpensetracker.data.Expense
import com.example.monthlyexpensetracker.data.ExpenseDatabaseHelper
import com.example.monthlyexpensetracker.databinding.ActivityMainBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var databaseHelper: ExpenseDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = ExpenseDatabaseHelper(this)

        setupNavigation()
        loadHomeData()
    }

    override fun onResume() {
        super.onResume()
        loadHomeData()
    }

    private fun setupNavigation() {
        binding.btnInput.setOnClickListener {
            startActivity(Intent(this, InputExpenseActivity::class.java))
        }

        binding.btnList.setOnClickListener {
            startActivity(Intent(this, ExpenseListActivity::class.java))
        }

        binding.btnDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        binding.tvSeeAll.setOnClickListener {
            startActivity(Intent(this, ExpenseListActivity::class.java))
        }
    }

    private fun loadHomeData() {
        val totalAmount = databaseHelper.getTotalAmount()
        val transactionCount = databaseHelper.getExpenseCount()
        val latestExpenses = databaseHelper.getLatestExpenses(2)

        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val maxDay = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)
        val daysLeft = maxDay - currentDay
        val dailyAverage = if (currentDay > 0) totalAmount / currentDay else 0L

        binding.tvHomeTotal.text = formatRupiah(totalAmount)
        binding.tvHomeTransactionCount.text = getString(R.string.transaction_count_format, transactionCount)
        binding.tvHomeDailyAverage.text = formatRupiah(dailyAverage)
        binding.tvBottomAverage.text = formatRupiah(dailyAverage)
        binding.tvBottomTransaction.text = transactionCount.toString()
        binding.tvDaysLeft.text = daysLeft.toString()
        binding.tvHomeMonth.text = getCurrentMonthText()

        showLatestExpenses(latestExpenses)
    }

    private fun showLatestExpenses(latestExpenses: List<Expense>) {
        if (latestExpenses.isEmpty()) {
            binding.tvLatestTitle1.text = getString(R.string.no_transaction)
            binding.tvLatestInfo1.text = getString(R.string.add_expense_instruction)
            binding.tvLatestAmount1.text = getString(R.string.hyphen)

            binding.tvLatestTitle2.text = getString(R.string.no_transaction)
            binding.tvLatestInfo2.text = getString(R.string.history_will_appear_here)
            binding.tvLatestAmount2.text = getString(R.string.hyphen)
            return
        }

        val firstExpense = latestExpenses[0]
        binding.tvLatestTitle1.text = firstExpense.title
        binding.tvLatestInfo1.text = getString(R.string.expense_info_format, firstExpense.category, firstExpense.date)
        binding.tvLatestAmount1.text = getString(R.string.minus_rupiah_format, formatRupiah(firstExpense.amount))

        if (latestExpenses.size > 1) {
            val secondExpense = latestExpenses[1]
            binding.tvLatestTitle2.text = secondExpense.title
            binding.tvLatestInfo2.text = getString(R.string.expense_info_format, secondExpense.category, secondExpense.date)
            binding.tvLatestAmount2.text = getString(R.string.minus_rupiah_format, formatRupiah(secondExpense.amount))
        } else {
            binding.tvLatestTitle2.text = getString(R.string.no_other_transaction)
            binding.tvLatestInfo2.text = getString(R.string.add_next_data)
            binding.tvLatestAmount2.text = getString(R.string.hyphen)
        }
    }

    private fun getCurrentMonthText(): String {
        val formatter = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        return formatter.format(Calendar.getInstance().time)
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale.forLanguageTag("id-ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        return formatter.format(amount)
    }
}