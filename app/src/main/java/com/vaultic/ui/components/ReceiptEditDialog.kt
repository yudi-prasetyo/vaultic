package com.vaultic.ui.components

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vaultic.data.model.Currency
import com.vaultic.data.model.ReceiptItem
import com.vaultic.data.model.formatDate
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptEditDialog(
    merchantName: String,
    onMerchantNameChange: (String) -> Unit,
    date: Long,
    onDateChange: (Long) -> Unit,
    items: List<ReceiptItem>,
    onItemsChange: (List<ReceiptItem>) -> Unit,
    totalAmount: Double,
    onTotalAmountChange: (Double) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    merchantNameError: String? = null,
    currency: Currency = Currency.USD
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            dismissOnBackPress = true, 
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Edit Receipt Details",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                OutlinedTextField(
                    value = merchantName,
                    onValueChange = onMerchantNameChange,
                    label = { Text("Merchant") },
                    isError = merchantNameError != null,
                    supportingText = { merchantNameError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                DatePickerField(
                    date = date,
                    onDateChange = onDateChange,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = if (totalAmount > 0) totalAmount.toString() else "",
                    onValueChange = { 
                        onTotalAmountChange(it.toDoubleOrNull() ?: 0.0) 
                    },
                    label = { Text("Total") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    prefix = { Text(currency.symbol) }
                )
                
                Text(
                    text = "Items",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEach { item ->
                        ReceiptItemRow(
                            item = item,
                            currency = currency,
                            onItemChange = { updatedItem ->
                                onItemsChange(items.map { if (it == item) updatedItem else it })
                            },
                            onDelete = {
                                onItemsChange(items.filterNot { it == item })
                            }
                        )
                    }
                    
                    Button(
                        onClick = {
                            onItemsChange(items + ReceiptItem("", 0.0, 1))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Item")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onCancel) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onSave) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
fun DatePickerField(
    date: Long,
    onDateChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply { timeInMillis = date }
    
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val newCalendar = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
            }
            onDateChange(newCalendar.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    
    OutlinedTextField(
        value = formatDate(date),
        onValueChange = {},
        label = { Text("Date") },
        readOnly = true,
        modifier = modifier.clickable { datePickerDialog.show() },
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = { datePickerDialog.show() }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select Date")
            }
        }
    )
}

@Composable
fun ReceiptItemRow(
    item: ReceiptItem,
    currency: Currency,
    onItemChange: (ReceiptItem) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Item name
            OutlinedTextField(
                value = item.name,
                onValueChange = { onItemChange(item.copy(name = it)) },
                label = { Text("Item name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Row 2: Price, Quantity, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Price field
                OutlinedTextField(
                    value = if (item.price > 0) item.price.toString() else "",
                    onValueChange = { 
                        onItemChange(item.copy(price = it.toDoubleOrNull() ?: 0.0))
                    },
                    label = { Text("Price") },
                    modifier = Modifier.weight(2f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    prefix = { Text(currency.symbol) }
                )
                
                // Quantity field
                OutlinedTextField(
                    value = item.quantity.toString(),
                    onValueChange = { 
                        val qty = it.toIntOrNull() ?: 1
                        onItemChange(item.copy(quantity = qty.coerceAtLeast(1)))
                    },
                    label = { Text("Qty") },
                    modifier = Modifier.width(70.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                
                // Delete button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Delete, 
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
