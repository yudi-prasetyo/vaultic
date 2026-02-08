package com.vaultic.presentation.scanner

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaultic.data.datasource.ocr.ReceiptOcrProcessor
import com.vaultic.data.local.SettingsManager
import com.vaultic.data.model.Currency
import com.vaultic.data.model.Expense
import com.vaultic.data.model.ReceiptItem
import com.vaultic.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

private const val TAG = "ScannerViewModel"

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val ocrProcessor: ReceiptOcrProcessor,
    private val expenseRepository: ExpenseRepository,
    settingsManager: SettingsManager
) : ViewModel() {
    
    val currency: StateFlow<Currency> = settingsManager.currency
    
    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Initial)
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()
    
    fun checkPermission() {
        Log.d(TAG, "Checking permission")
        _uiState.value = ScannerUiState.CheckingPermission
    }

    fun onPermissionGranted() {
        Log.d(TAG, "Permission granted")
        _uiState.value = ScannerUiState.PermissionGranted
    }

    fun onPermissionDenied() {
        Log.d(TAG, "Permission denied")
        _uiState.value = ScannerUiState.PermissionDenied
    }

    fun processReceipt(bitmap: Bitmap) {
        Log.d(TAG, "processReceipt() called with bitmap: ${bitmap.width}x${bitmap.height}")
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Processing(0.5f)
            Log.d(TAG, "State changed to Processing")

            ocrProcessor.processReceipt(bitmap)
                .onSuccess { receiptData ->
                    Log.d(TAG, "OCR processing successful: merchant=${receiptData.merchantName}, amount=${receiptData.totalAmount}")
                    _uiState.value = ScannerUiState.ReceiptExtracted(
                        merchantName = receiptData.merchantName,
                        date = receiptData.date,
                        items = receiptData.items,
                        totalAmount = receiptData.totalAmount,
                        confidenceScore = receiptData.confidenceScore
                    )
                    Log.d(TAG, "State changed to ReceiptExtracted")
                }
                .onFailure { e ->
                    Log.e(TAG, "OCR processing failed: ${e.message}", e)
                    _uiState.value = ScannerUiState.Error(
                        "Failed to process receipt: ${e.message ?: "Unknown error"}"
                    )
                }
        }
    }
    
    fun updateReceiptData(
        merchantName: String,
        date: Long,
        items: List<ReceiptItem>,
        totalAmount: Double
    ) {
        _uiState.value = ScannerUiState.ReceiptExtracted(
            merchantName = merchantName,
            date = date,
            items = items,
            totalAmount = totalAmount,
            confidenceScore = (_uiState.value as? ScannerUiState.ReceiptExtracted)?.confidenceScore ?: 0f
        )
    }
    
    fun saveReceipt(imagePath: String? = null) {
        Log.d(TAG, "saveReceipt() called")
        viewModelScope.launch {
            val state = _uiState.value as? ScannerUiState.ReceiptExtracted
            if (state != null) {
                try {
                    val gson = Gson()
                    val itemsJson = gson.toJson(state.items)
                    Log.d(TAG, "Saving expense: merchant=${state.merchantName}, amount=${state.totalAmount}")

                    val expense = Expense(
                        merchantName = state.merchantName,
                        date = state.date,
                        items = itemsJson,
                        totalAmount = state.totalAmount,
                        receiptImagePath = imagePath
                    )

                    expenseRepository.insertExpense(expense)
                    Log.d(TAG, "Expense saved successfully")
                    _uiState.value = ScannerUiState.Success
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to save receipt: ${e.message}", e)
                    _uiState.value = ScannerUiState.Error(
                        "Failed to save receipt: ${e.message}"
                    )
                }
            } else {
                Log.w(TAG, "Cannot save receipt: current state is not ReceiptExtracted")
            }
        }
    }

    fun startManualEntry() {
        Log.d(TAG, "startManualEntry() called")
        _uiState.value = ScannerUiState.ReceiptExtracted(
            merchantName = "",
            date = System.currentTimeMillis(),
            items = emptyList(),
            totalAmount = 0.0,
            confidenceScore = 1.0f
        )
    }

    fun cancelEditing() {
        Log.d(TAG, "cancelEditing() called")
        _uiState.value = ScannerUiState.PermissionGranted
    }

    fun reset() {
        Log.d(TAG, "reset() called")
        _uiState.value = ScannerUiState.Initial
    }
}
