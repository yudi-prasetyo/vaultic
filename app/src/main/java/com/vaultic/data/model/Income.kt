package com.vaultic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "income")
@Serializable
data class Income(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val source: String,
    val date: Long,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

sealed class IncomeSource(val displayName: String, val value: String) {
    data object Salary : IncomeSource("Salary", "Salary")
    data object Freelance : IncomeSource("Freelance", "Freelance")
    data object Investment : IncomeSource("Investment", "Investment")
    data object Gift : IncomeSource("Gift", "Gift")
    data object Other : IncomeSource("Other", "Other")
    
    companion object {
        fun fromValue(value: String): IncomeSource = when (value) {
            "Salary" -> Salary
            "Freelance" -> Freelance
            "Investment" -> Investment
            "Gift" -> Gift
            else -> Other
        }
        
        fun getAllSources(): List<IncomeSource> = listOf(
            Salary, Freelance, Investment, Gift, Other
        )
    }
}
