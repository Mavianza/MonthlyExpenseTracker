package com.example.monthlyexpensetracker

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.monthlyexpensetracker.data.Expense
import com.example.monthlyexpensetracker.data.ExpenseDatabaseHelper
import com.example.monthlyexpensetracker.databinding.ActivityDashboardBinding
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var databaseHelper: ExpenseDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = ExpenseDatabaseHelper(this)

        setupActions()
        loadDashboard()
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadDashboard() {
        val totalAmount = databaseHelper.getTotalAmount()
        val allExpenses = databaseHelper.getAllExpenses()
        val categoryTotals = databaseHelper.getCategoryTotals()

        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val dailyAverage = if (currentDay > 0) totalAmount / currentDay else 0L

        binding.tvTotalExpense.text = formatRupiah(totalAmount)
        binding.tvAverageExpense.text = formatRupiah(dailyAverage)

        showHighestExpense(allExpenses)
        showCategorySummary(categoryTotals, totalAmount)
    }

    private fun showHighestExpense(expenses: List<Expense>) {
        if (expenses.isEmpty()) {
            binding.tvHighestExpense.text = getString(R.string.rupiah_zero)
            binding.tvHighestCategory.text = getString(R.string.no_expense)
            return
        }

        val highestExpense = expenses.maxByOrNull { it.amount }

        if (highestExpense != null) {
            binding.tvHighestExpense.text = formatRupiah(highestExpense.amount)
            binding.tvHighestCategory.text = highestExpense.title
        } else {
            binding.tvHighestExpense.text = getString(R.string.rupiah_zero)
            binding.tvHighestCategory.text = getString(R.string.no_expense)
        }
    }

    private fun showCategorySummary(categoryTotals: Map<String, Long>, totalAmount: Long) {
        binding.categoryContainer.removeAllViews()

        if (categoryTotals.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = getString(R.string.no_category_data)
                textSize = 14f
                setTextColor(Color.parseColor("#8A91A3"))
            }

            binding.categoryContainer.addView(emptyText)
            return
        }

        val maxCategoryAmount = categoryTotals.values.maxOrNull() ?: 1L

        for ((category, amount) in categoryTotals) {
            val percentage = if (totalAmount > 0) {
                ((amount.toDouble() / totalAmount.toDouble()) * 100).toInt()
            } else {
                0
            }

            addCategoryRow(
                category = category,
                amount = amount,
                percentage = percentage,
                maxAmount = maxCategoryAmount
            )
        }
    }

    private fun addCategoryRow(
        category: String,
        amount: Long,
        percentage: Int,
        maxAmount: Long
    ) {
        val rowContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 8, 0, 8)
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val dotView = View(this).apply {
            background = createCircleDrawable(getCategoryColor(category))
        }

        val dotParams = LinearLayout.LayoutParams(10.dp(), 10.dp()).apply {
            marginEnd = 12.dp()
        }

        val categoryText = TextView(this).apply {
            text = category
            textSize = 14f
            setTextColor(Color.parseColor("#111827"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val categoryParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            weight = 1f
        }

        val percentageText = TextView(this).apply {
            text = getString(R.string.percentage_format, percentage)
            textSize = 13f
            setTextColor(getCategoryColor(category))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val amountText = TextView(this).apply {
            text = formatRupiah(amount)
            textSize = 13f
            setTextColor(Color.parseColor("#111827"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val amountParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            marginStart = 14.dp()
        }

        topRow.addView(dotView, dotParams)
        topRow.addView(categoryText, categoryParams)
        topRow.addView(percentageText)
        topRow.addView(amountText, amountParams)

        val progressBar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progress = ((amount.toDouble() / maxAmount.toDouble()) * 100).toInt()
        }

        val progressParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            8.dp()
        ).apply {
            marginStart = 22.dp()
            topMargin = 8.dp()
        }

        rowContainer.addView(topRow)
        rowContainer.addView(progressBar, progressParams)

        binding.categoryContainer.addView(rowContainer)
    }

    private fun getCategoryColor(category: String): Int {
        return when (category) {
            getString(R.string.category_makanan) -> Color.parseColor("#F59E0B")
            getString(R.string.category_transportasi) -> Color.parseColor("#3B82F6")
            getString(R.string.category_pendidikan) -> Color.parseColor("#8B5CF6")
            getString(R.string.category_hiburan) -> Color.parseColor("#EC4899")
            getString(R.string.category_kesehatan) -> Color.parseColor("#10B981")
            else -> Color.parseColor("#6B7280")
        }
    }

    private fun createCircleDrawable(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        return formatter.format(amount)
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}