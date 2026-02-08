package com.vaultic.presentation.income

data class IncomeUiState(
    val amount: String = "",
    val source: String = "",
    val date: Long = System.currentTimeMillis(),
    val notes: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)
