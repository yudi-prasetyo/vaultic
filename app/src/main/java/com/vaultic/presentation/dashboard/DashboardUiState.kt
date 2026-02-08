package com.vaultic.presentation.dashboard

import com.vaultic.data.model.Transaction
import com.vaultic.data.model.TransactionType
import java.text.SimpleDateFormat
import java.util.*

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val balance: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val dailyIncomeData: List<com.vaultic.data.model.MonthlyEntry> = emptyList(),
    val dailyExpenseData: List<com.vaultic.data.model.MonthlyEntry> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

fun calculateDashboardData(
    incomeList: List<com.vaultic.data.model.Income>,
    expenseList: List<com.vaultic.data.model.Expense>
): DashboardUiState {
    val totalIncome = incomeList.sumOf { it.amount }
    val totalExpenses = expenseList.sumOf { it.totalAmount }
    val balance = totalIncome - totalExpenses

    val allTransactions = (incomeList.map { income ->
        Transaction(
            id = income.id,
            type = TransactionType.INCOME,
            title = income.source,
            amount = income.amount,
            date = income.date,
            details = income.notes
        )
    } + expenseList.map { expense ->
        Transaction(
            id = expense.id,
            type = TransactionType.EXPENSE,
            title = expense.merchantName,
            amount = expense.totalAmount,
            date = expense.date,
            details = expense.items.takeIf { it.isNotBlank() }
        )
    }).sortedByDescending { it.date }

    val recentTransactions = allTransactions.take(10)

    // Get current month transactions only
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)

    val currentMonthIncome = incomeList.filter { income ->
        val incomeCal = Calendar.getInstance().apply { timeInMillis = income.date }
        incomeCal.get(Calendar.MONTH) == currentMonth && incomeCal.get(Calendar.YEAR) == currentYear
    }

    val currentMonthExpenses = expenseList.filter { expense ->
        val expenseCal = Calendar.getInstance().apply { timeInMillis = expense.date }
        expenseCal.get(Calendar.MONTH) == currentMonth && expenseCal.get(Calendar.YEAR) == currentYear
    }

    // Group by day for current month
    val dayFormat = SimpleDateFormat("d", Locale.getDefault())

    val dailyIncomeData = currentMonthIncome
        .groupBy { dayFormat.format(Date(it.date)) }
        .map { (day, items) ->
            com.vaultic.data.model.MonthlyEntry(day, items.sumOf { it.amount })
        }
        .sortedBy { it.month.toIntOrNull() ?: 0 }

    val dailyExpenseData = currentMonthExpenses
        .groupBy { dayFormat.format(Date(it.date)) }
        .map { (day, items) ->
            com.vaultic.data.model.MonthlyEntry(day, items.sumOf { it.totalAmount })
        }
        .sortedBy { it.month.toIntOrNull() ?: 0 }

    return DashboardUiState(
        totalIncome = totalIncome,
        totalExpenses = totalExpenses,
        balance = balance,
        recentTransactions = recentTransactions,
        dailyIncomeData = dailyIncomeData,
        dailyExpenseData = dailyExpenseData,
        isLoading = false
    )
}
