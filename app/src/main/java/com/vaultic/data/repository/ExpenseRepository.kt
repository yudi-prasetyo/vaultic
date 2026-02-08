package com.vaultic.data.repository

import com.vaultic.data.datasource.local.ExpenseDao
import com.vaultic.data.model.Expense
import com.vaultic.data.model.ReceiptItem
import com.vaultic.data.model.formatDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao
) {
    
    suspend fun insertExpense(expense: Expense): Long {
        return expenseDao.insertExpense(expense)
    }
    
    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }
    
    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }
    
    fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses()
    }
    
    suspend fun getExpenseById(expenseId: Long): Expense? {
        return expenseDao.getExpenseById(expenseId)
    }
    
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRange(startDate, endDate)
    }
    
    fun searchExpenses(query: String): Flow<List<Expense>> {
        return expenseDao.searchExpenses("%$query%")
    }
    
    fun getTotalExpenses(): Flow<Double> {
        return expenseDao.getTotalExpenses()
    }
    
    fun getExpensesForLastNMonths(months: Int): Flow<List<Expense>> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.timeInMillis
        calendar.add(Calendar.MONTH, -months)
        val startDate = calendar.timeInMillis
        return getExpensesByDateRange(startDate, endDate)
    }
    
    fun getMonthlyExpenses(): Flow<Map<String, Double>> {
        return getExpensesForLastNMonths(12).map { expenses ->
            expenses.groupBy { formatDate(it.date).split(",")[0] }
                .mapValues { entry -> entry.value.sumOf { it.totalAmount } }
        }
    }
}
