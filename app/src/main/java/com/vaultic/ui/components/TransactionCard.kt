package com.vaultic.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vaultic.data.model.Currency
import com.vaultic.data.model.ReceiptItem
import com.vaultic.data.model.Transaction
import com.vaultic.data.model.TransactionType
import com.vaultic.data.model.formatAmount
import com.vaultic.data.model.formatDate

@Composable
fun TransactionCard(
    transaction: Transaction,
    onClick: () -> Unit,
    currency: Currency,
    modifier: Modifier = Modifier
) {
    val itemCount = remember(transaction.details) {
        if (transaction.type == TransactionType.EXPENSE) {
            parseItemsFromJson(transaction.details).size
        } else {
            0
        }
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (transaction.type == TransactionType.INCOME) {
                        Icons.Default.MonetizationOn
                    } else {
                        Icons.Default.MoneyOff
                    },
                    contentDescription = null,
                    tint = if (transaction.type == TransactionType.INCOME) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatDate(transaction.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Show item count for expenses, notes for income
                    if (transaction.type == TransactionType.EXPENSE) {
                        Text(
                            text = if (itemCount > 0) {
                                "$itemCount items"
                            } else {
                                "No item details"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        transaction.details?.let { notes ->
                            if (notes.isNotBlank()) {
                                Text(
                                    text = notes.take(30) + if (notes.length > 30) "..." else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            
            Text(
                text = if (transaction.type == TransactionType.INCOME) {
                    "+${formatAmount(transaction.amount, currency)}"
                } else {
                    "-${formatAmount(transaction.amount, currency)}"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (transaction.type == TransactionType.INCOME) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

private fun parseItemsFromJson(jsonString: String?): List<ReceiptItem> {
    return try {
        if (jsonString.isNullOrBlank()) return emptyList()
        val listType = object : TypeToken<List<ReceiptItem>>() {}.type
        Gson().fromJson<List<ReceiptItem>>(jsonString, listType) ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }
}
