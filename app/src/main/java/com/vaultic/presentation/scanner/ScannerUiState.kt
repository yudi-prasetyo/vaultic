package com.vaultic.presentation.scanner

sealed class ScannerUiState {
    object Initial : ScannerUiState()
    object CheckingPermission : ScannerUiState()
    object PermissionGranted : ScannerUiState()
    object PermissionDenied : ScannerUiState()
    data class Processing(val progress: Float = 0f) : ScannerUiState()
    data class ReceiptExtracted(
        val merchantName: String,
        val date: Long,
        val items: List<com.vaultic.data.model.ReceiptItem>,
        val totalAmount: Double,
        val confidenceScore: Float
    ) : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
    object Success : ScannerUiState()
}
