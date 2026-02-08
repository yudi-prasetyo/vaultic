package com.vaultic.presentation.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaultic.data.local.SettingsManager
import com.vaultic.data.model.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "SettingsViewModel"

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val currency = settingsManager.getCurrency()
            _uiState.update { currentState ->
                currentState.copy(
                    selectedCurrency = currency
                )
            }
            Log.d(TAG, "Settings loaded: currency=$currency")
        }
    }

    fun onCurrencyChange(currency: Currency) {
        if (currency != _uiState.value.selectedCurrency) {
            settingsManager.setCurrency(currency)
            _uiState.update { currentState ->
                currentState.copy(
                    selectedCurrency = currency,
                    showCurrencyWarning = true
                )
            }
            Log.d(TAG, "Currency changed to: $currency")
        }
    }

    fun dismissCurrencyWarning() {
        _uiState.update { currentState ->
            currentState.copy(showCurrencyWarning = false)
        }
    }
}
