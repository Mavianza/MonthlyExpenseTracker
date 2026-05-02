package com.example.monthlyexpensetracker.data

data class Expense(
    val id: Int,
    val title: String,
    val category: String,
    val amount: Long,
    val date: String,
    val note: String
)