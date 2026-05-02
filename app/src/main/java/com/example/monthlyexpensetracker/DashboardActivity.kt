package com.example.monthlyexpensetracker

import android.graphics.Color
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.monthlyexpensetracker.data.ExpenseDatabaseHelper
import com.example.monthlyexpensetracker.databinding.ActivityDashboardBinding
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var databaseHelper: ExpenseDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = ExpenseDatabaseHelper(this)

        loadDashboard()
    }

    private fun loadDashboard() {
        val totalAmount = databaseHelper.getTotalAmount()
        val transactionCount = databaseHelper.getExpenseCount()
        val categoryTotals = databaseHelper.getCategoryTotals()

        binding.tvTotalAmount.text = formatRupiah(totalAmount)
        binding.tvTransactionCount.text = "Jumlah transaksi: $transactionCount"

        if (categoryTotals.isEmpty()) {
            binding.tvTopCategory.text = "Kategori terbesar: -"
            showEmptyCategoryMessage()
            return
        }

        val topCategory = categoryTotals.maxByOrNull { it.value }

        binding.tvTopCategory.text = if (topCategory != null) {
            "Kategori terbesar: ${topCategory.key} (${formatRupiah(topCategory.value)})"
        } else {
            "Kategori terbesar: -"
        }

        showCategoryBars(categoryTotals)
    }

    private fun showEmptyCategoryMessage() {
        binding.categoryContainer.removeAllViews()

        val textView = TextView(this).apply {
            text = "Belum ada data untuk ditampilkan"
            textSize = 15f
            setTextColor(Color.parseColor("#6B7280"))
        }

        binding.categoryContainer.addView(textView)
    }

    private fun showCategoryBars(categoryTotals: Map<String, Long>) {
        binding.categoryContainer.removeAllViews()

        val maxAmount = categoryTotals.values.maxOrNull() ?: 1L

        for ((category, amount) in categoryTotals) {
            val titleTextView = TextView(this).apply {
                text = "$category - ${formatRupiah(amount)}"
                textSize = 15f
                setTextColor(Color.parseColor("#111827"))
                setPadding(0, 12, 0, 4)
            }

            val progressBar = ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
            ).apply {
                max = 100
                progress = ((amount.toDouble() / maxAmount.toDouble()) * 100).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            binding.categoryContainer.addView(titleTextView)
            binding.categoryContainer.addView(progressBar)
        }
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        return formatter.format(amount)
    }
}