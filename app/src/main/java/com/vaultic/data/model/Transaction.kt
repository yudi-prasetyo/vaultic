package com.vaultic.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Transaction(
    val id: Long,
    val type: TransactionType,
    val title: String,
    val amount: Double,
    val date: Long,
    val details: String? = null
)

enum class TransactionType {
    EXPENSE, INCOME
}

data class MonthlyData(
    val income: List<MonthlyEntry> = emptyList(),
    val expenses: List<MonthlyEntry> = emptyList()
)

data class MonthlyEntry(
    val month: String,
    val amount: Double
)

// formatAmount function has been moved to Currency.kt

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatMonth(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
