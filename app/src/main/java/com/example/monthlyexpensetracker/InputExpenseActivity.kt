package com.example.monthlyexpensetracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.monthlyexpensetracker.data.ExpenseDatabaseHelper
import com.example.monthlyexpensetracker.databinding.ActivityInputExpenseBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.Intent
class InputExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputExpenseBinding
    private lateinit var databaseHelper: ExpenseDatabaseHelper

    private val categories = listOf(
        "Makanan",
        "Transportasi",
        "Belanja",
        "Tagihan",
        "Hiburan",
        "Kesehatan",
        "Pendidikan",
        "Lainnya"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInputExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = ExpenseDatabaseHelper(this)

        setupSpinner()
        setupDefaultDate()

        binding.btnSave.setOnClickListener {
            saveExpense()
        }
        binding.btnOpenList.setOnClickListener {
            startActivity(Intent(this, ExpenseListActivity::class.java))
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDefaultDate() {
        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        binding.etDate.setText(currentDate)
    }

    private fun saveExpense() {
        val title = binding.etTitle.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val amountText = binding.etAmount.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val note = binding.etNote.text.toString().trim()

        if (title.isEmpty()) {
            binding.etTitle.error = "Nama pengeluaran tidak boleh kosong"
            return
        }

        if (amountText.isEmpty()) {
            binding.etAmount.error = "Nominal tidak boleh kosong"
            return
        }

        val amount = amountText.toLongOrNull()

        if (amount == null || amount <= 0) {
            binding.etAmount.error = "Nominal harus berupa angka lebih dari 0"
            return
        }

        if (date.isEmpty()) {
            binding.etDate.error = "Tanggal tidak boleh kosong"
            return
        }

        val isInserted = databaseHelper.insertExpense(
            title = title,
            category = category,
            amount = amount,
            date = date,
            note = note
        )

        if (isInserted) {
            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
            clearForm()
        } else {
            Toast.makeText(this, "Data gagal disimpan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearForm() {
        binding.etTitle.text.clear()
        binding.etAmount.text.clear()
        binding.etNote.text.clear()
        setupDefaultDate()
        binding.spinnerCategory.setSelection(0)
    }
}