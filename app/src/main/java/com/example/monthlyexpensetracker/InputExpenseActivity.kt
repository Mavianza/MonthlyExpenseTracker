package com.example.monthlyexpensetracker

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.monthlyexpensetracker.data.ExpenseDatabaseHelper
import com.example.monthlyexpensetracker.databinding.ActivityInputExpenseBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InputExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputExpenseBinding
    private lateinit var databaseHelper: ExpenseDatabaseHelper

    private var selectedCategory = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInputExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = ExpenseDatabaseHelper(this)

        selectedCategory = getString(R.string.category_makanan)

        setupDefaultDate()
        setupCategoryChips()
        setupActions()
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSave.setOnClickListener {
            saveExpense()
        }
    }

    private fun setupDefaultDate() {
        val currentDate = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).format(Date())
        binding.etDate.setText(currentDate)
    }

    private fun setupCategoryChips() {
        val chips = listOf(
            binding.chipMakanan to getString(R.string.category_makanan),
            binding.chipTransportasi to getString(R.string.category_transportasi),
            binding.chipPendidikan to getString(R.string.category_pendidikan),
            binding.chipHiburan to getString(R.string.category_hiburan),
            binding.chipKesehatan to getString(R.string.category_kesehatan),
            binding.chipLainnya to getString(R.string.category_lainnya)
        )

        chips.forEach { (chip, category) ->
            chip.setOnClickListener {
                selectedCategory = category
                updateChipSelection(chips)
            }
        }

        updateChipSelection(chips)
    }

    private fun updateChipSelection(chips: List<Pair<TextView, String>>) {
        chips.forEach { (chip, category) ->
            if (category == selectedCategory) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected)
                chip.setTextColor(ContextCompat.getColor(this, R.color.input_orange))
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_unselected)
                chip.setTextColor(ContextCompat.getColor(this, R.color.home_text_dark))
            }
        }
    }

    private fun saveExpense() {
        val title = binding.etTitle.text.toString().trim()
        val amountText = binding.etAmount.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val note = binding.etNote.text.toString().trim()

        if (title.isEmpty()) {
            binding.etTitle.error = getString(R.string.error_empty_title)
            return
        }

        if (amountText.isEmpty()) {
            binding.etAmount.error = getString(R.string.error_empty_amount)
            Toast.makeText(this, getString(R.string.error_empty_amount), Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toLongOrNull()

        if (amount == null || amount <= 0) {
            binding.etAmount.error = getString(R.string.error_invalid_amount)
            Toast.makeText(this, getString(R.string.error_invalid_amount_toast), Toast.LENGTH_SHORT).show()
            return
        }

        if (date.isEmpty()) {
            binding.etDate.error = getString(R.string.error_empty_date)
            return
        }

        val isInserted = databaseHelper.insertExpense(
            title = title,
            category = selectedCategory,
            amount = amount,
            date = date,
            note = note
        )

        if (isInserted) {
            Toast.makeText(this, getString(R.string.success_save), Toast.LENGTH_SHORT).show()
            clearForm()
        } else {
            Toast.makeText(this, getString(R.string.failed_save), Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearForm() {
        binding.etTitle.text.clear()
        binding.etAmount.text.clear()
        binding.etNote.text.clear()

        selectedCategory = getString(R.string.category_makanan)
        setupDefaultDate()
        setupCategoryChips()
    }
}