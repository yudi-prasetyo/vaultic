package com.vaultic.presentation.income

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaultic.data.model.Income
import com.vaultic.data.repository.IncomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncomeViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(IncomeUiState())
    val uiState: StateFlow<IncomeUiState> = _uiState.asStateFlow()
    
    fun onAmountChange(amount: String) {
        _uiState.value = _uiState.value.copy(amount = amount, error = null)
    }
    
    fun onSourceChange(source: String) {
        _uiState.value = _uiState.value.copy(source = source, error = null)
    }
    
    fun onDateChange(date: Long) {
        _uiState.value = _uiState.value.copy(date = date, error = null)
    }
    
    fun onNotesChange(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes, error = null)
    }
    
    fun saveIncome() {
        val state = _uiState.value
        
        when {
            state.amount.isBlank() -> {
                _uiState.value = state.copy(error = "Amount is required")
            }
            state.amount.toDoubleOrNull() == null || state.amount.toDouble() <= 0 -> {
                _uiState.value = state.copy(error = "Please enter a valid amount")
            }
            state.source.isBlank() -> {
                _uiState.value = state.copy(error = "Source is required")
            }
            else -> {
                viewModelScope.launch {
                    _uiState.value = state.copy(isLoading = true, error = null)
                    
                    try {
                        val income = Income(
                            amount = state.amount.toDouble(),
                            source = state.source,
                            date = state.date,
                            notes = state.notes.takeIf { it.isNotBlank() }
                        )
                        
                        incomeRepository.insertIncome(income)
                        _uiState.value = IncomeUiState(
                            success = true,
                            isLoading = false
                        )
                    } catch (e: Exception) {
                        _uiState.value = state.copy(
                            isLoading = false,
                            error = "Failed to save income: ${e.message}"
                        )
                    }
                }
            }
        }
    }
    
    fun clearForm() {
        _uiState.value = IncomeUiState()
    }
    
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(success = false)
    }
}
