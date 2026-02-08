package com.vaultic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "expenses")
@Serializable
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val merchantName: String,
    val date: Long,
    val items: String,
    val totalAmount: Double,
    val receiptImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class ReceiptItem(
    val name: String,
    val price: Double,
    val quantity: Int = 1
)

data class ReceiptData(
    val merchantName: String = "",
    val date: Long = System.currentTimeMillis(),
    val items: List<ReceiptItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val confidenceScore: Float = 0.0f,
    val rawText: String = ""
)
