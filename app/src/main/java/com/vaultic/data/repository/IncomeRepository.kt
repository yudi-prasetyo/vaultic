package com.vaultic.data.repository

import com.vaultic.data.datasource.local.IncomeDao
import com.vaultic.data.model.Income
import com.vaultic.data.model.formatDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncomeRepository @Inject constructor(
    private val incomeDao: IncomeDao
) {
    
    suspend fun insertIncome(income: Income): Long {
        return incomeDao.insertIncome(income)
    }
    
    suspend fun updateIncome(income: Income) {
        incomeDao.updateIncome(income)
    }
    
    suspend fun deleteIncome(income: Income) {
        incomeDao.deleteIncome(income)
    }
    
    fun getAllIncome(): Flow<List<Income>> {
        return incomeDao.getAllIncome()
    }
    
    suspend fun getIncomeById(incomeId: Long): Income? {
        return incomeDao.getIncomeById(incomeId)
    }
    
    fun getIncomeByDateRange(startDate: Long, endDate: Long): Flow<List<Income>> {
        return incomeDao.getIncomeByDateRange(startDate, endDate)
    }
    
    fun getIncomeBySource(source: String): Flow<List<Income>> {
        return incomeDao.getIncomeBySource(source)
    }
    
    fun getTotalIncome(): Flow<Double> {
        return incomeDao.getTotalIncome()
    }
    
    fun getIncomeForLastNMonths(months: Int): Flow<List<Income>> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.timeInMillis
        calendar.add(Calendar.MONTH, -months)
        val startDate = calendar.timeInMillis
        return getIncomeByDateRange(startDate, endDate)
    }
    
    fun getMonthlyIncome(): Flow<Map<String, Double>> {
        return getIncomeForLastNMonths(12).map { income ->
            income.groupBy { formatDate(it.date).split(",")[0] }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }
    }
}
