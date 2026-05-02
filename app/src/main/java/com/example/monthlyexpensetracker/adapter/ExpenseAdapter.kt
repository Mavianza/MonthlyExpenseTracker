package com.example.monthlyexpensetracker.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.monthlyexpensetracker.R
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
        val context = holder.itemView.context
        val expense = expenseList[position]

        holder.binding.tvTitle.text = expense.title
        holder.binding.tvCategory.text = expense.category
        holder.binding.tvAmount.text = context.getString(R.string.minus_rupiah_format, formatRupiah(expense.amount))
        holder.binding.tvDate.text = expense.date

        holder.binding.tvNote.text = if (expense.note.isBlank()) {
            context.getString(R.string.no_note)
        } else {
            expense.note
        }

        setCategoryDot(holder, expense.category)
    }

    override fun getItemCount(): Int {
        return expenseList.size
    }

    private fun setCategoryDot(holder: ExpenseViewHolder, category: String) {
        val context = holder.itemView.context
        val dotBackground = when (category) {
            context.getString(R.string.category_makanan) -> R.drawable.bg_dot_orange
            context.getString(R.string.category_transportasi) -> R.drawable.bg_dot_blue
            context.getString(R.string.category_pendidikan) -> R.drawable.bg_dot_blue
            context.getString(R.string.category_hiburan) -> R.drawable.bg_dot_orange
            context.getString(R.string.category_kesehatan) -> R.drawable.bg_dot_blue
            else -> R.drawable.bg_dot_orange
        }

        holder.binding.viewCategoryDot.setBackgroundResource(dotBackground)
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        return formatter.format(amount)
    }
}