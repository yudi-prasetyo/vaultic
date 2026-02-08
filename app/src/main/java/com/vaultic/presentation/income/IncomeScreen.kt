package com.vaultic.presentation.income

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vaultic.data.model.IncomeSource
import com.vaultic.ui.components.DatePickerField
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeScreen(
    viewModel: IncomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Income") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.success) {
            SuccessContent(
                onContinue = {
                    viewModel.clearSuccess()
                    viewModel.clearForm()
                }
            )
        } else {
            IncomeForm(
                uiState = uiState,
                onAmountChange = viewModel::onAmountChange,
                onSourceChange = viewModel::onSourceChange,
                onDateChange = viewModel::onDateChange,
                onNotesChange = viewModel::onNotesChange,
                onSave = viewModel::saveIncome,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
        
        LaunchedEffect(uiState.error) {
            uiState.error?.let {
                scope.launch {
                    snackbarHostState.showSnackbar(it)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeForm(
    uiState: IncomeUiState,
    onAmountChange: (String) -> Unit,
    onSourceChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChange,
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = uiState.error?.contains("amount") == true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            prefix = { Text("$") },
            supportingText = {
                if (uiState.error?.contains("amount") == true) {
                    Text(uiState.error ?: "")
                }
            }
        )
        
        var sourceExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = sourceExpanded,
            onExpandedChange = { sourceExpanded = it }
        ) {
            OutlinedTextField(
                value = if (uiState.source.isBlank()) "Select Source" else uiState.source,
                onValueChange = {},
                readOnly = true,
                label = { Text("Source") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sourceExpanded) },
                isError = uiState.error?.contains("Source") == true,
                supportingText = {
                    if (uiState.error?.contains("Source") == true) {
                        Text(uiState.error ?: "")
                    }
                }
            )
            
            ExposedDropdownMenu(
                expanded = sourceExpanded,
                onDismissRequest = { sourceExpanded = false }
            ) {
                IncomeSource.getAllSources().forEach { source ->
                    DropdownMenuItem(
                        text = { Text(source.displayName) },
                        onClick = {
                            onSourceChange(source.value)
                            sourceExpanded = false
                        }
                    )
                }
            }
        }
        
        DatePickerField(
            date = uiState.date,
            onDateChange = onDateChange,
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = uiState.notes,
            onValueChange = onNotesChange,
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Save Income")
            }
        }
    }
}

@Composable
fun SuccessContent(
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Income Saved!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your income has been recorded successfully",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue")
        }
    }
}
