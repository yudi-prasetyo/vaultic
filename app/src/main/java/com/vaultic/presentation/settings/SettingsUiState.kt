package com.vaultic.presentation.settings

import com.vaultic.data.model.Currency

data class SettingsUiState(
    val selectedCurrency: Currency = Currency.USD,
    val showCurrencyWarning: Boolean = false
)
