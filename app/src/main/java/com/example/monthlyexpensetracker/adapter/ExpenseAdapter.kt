package com.example.monthlyexpensetracker.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.monthlyexpensetracker.data.Expense
import com.example.monthlyexpensetracker.databinding.ItemExpenseBinding
import java.text.NumberFormat
import java.util.Locale

class ExpenseAdapter(
    private val expenseList: List<Expense>
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(
        val binding: ItemExpenseBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenseList[position]

        holder.binding.tvTitle.text = expense.title
        holder.binding.tvCategory.text = "Kategori: ${expense.category}"
        holder.binding.tvAmount.text = formatRupiah(expense.amount)
        holder.binding.tvDate.text = expense.date

        holder.binding.tvNote.text = if (expense.note.isBlank()) {
            "Tidak ada catatan"
        } else {
            expense.note
        }
    }

    override fun getItemCount(): Int {
        return expenseList.size
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        return formatter.format(amount)
    }
}