package com.vaultic.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.vaultic.data.model.Income
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: Income): Long
    
    @Update
    suspend fun updateIncome(income: Income)
    
    @Delete
    suspend fun deleteIncome(income: Income)
    
    @Query("SELECT * FROM income ORDER BY date DESC")
    fun getAllIncome(): Flow<List<Income>>
    
    @Query("SELECT * FROM income WHERE id = :incomeId")
    suspend fun getIncomeById(incomeId: Long): Income?
    
    @Query("SELECT * FROM income WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getIncomeByDateRange(startDate: Long, endDate: Long): Flow<List<Income>>
    
    @Query("SELECT * FROM income WHERE source = :source ORDER BY date DESC")
    fun getIncomeBySource(source: String): Flow<List<Income>>
    
    @Query("SELECT SUM(amount) FROM income")
    fun getTotalIncome(): Flow<Double>
    
    @Query("SELECT SUM(amount) FROM income WHERE date BETWEEN :startDate AND :endDate")
    fun getTotalIncomeByDateRange(startDate: Long, endDate: Long): Flow<Double>
    
    @Query("SELECT * FROM income ORDER BY date DESC LIMIT :limit")
    fun getRecentIncome(limit: Int = 10): Flow<List<Income>>
}
