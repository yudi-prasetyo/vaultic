package com.vaultic.presentation.scanner

import android.Manifest
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.vaultic.data.model.Currency
import com.vaultic.ui.components.CameraController
import com.vaultic.ui.components.CameraPreview
import com.vaultic.ui.components.ReceiptEditDialog

private const val TAG = "ScannerScreen"

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val currency by viewModel.currency.collectAsState()
    
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    
    LaunchedEffect(cameraPermissionState.status) {
        if (cameraPermissionState.status.isGranted) {
            viewModel.onPermissionGranted()
        } else {
            viewModel.onPermissionDenied()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan Receipt") }
            )
        },
        floatingActionButton = {
            // Manual entry FAB - always visible
            FloatingActionButton(
                onClick = {
                    Log.d(TAG, "Manual entry FAB clicked")
                    viewModel.startManualEntry()
                },
                containerColor = MaterialTheme.colorScheme.secondary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense Manually")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (uiState) {
                is ScannerUiState.Initial,
                is ScannerUiState.CheckingPermission -> {
                    PermissionHandler(
                        cameraPermissionState = cameraPermissionState
                    )
                }
                
                is ScannerUiState.PermissionDenied -> {
                    PermissionDeniedContent(
                        onRequestPermission = { cameraPermissionState.launchPermissionRequest() }
                    )
                }
                
                is ScannerUiState.PermissionGranted -> {
                    CameraContent(
                        onCapture = { bitmap ->
                            Log.d(TAG, "Receipt captured, processing...")
                            viewModel.processReceipt(bitmap)
                        },
                        onError = { error ->
                            Log.e(TAG, "Camera error: ${error.message}", error)
                            viewModel.reset()
                        }
                    )
                }
                
                is ScannerUiState.Processing -> {
                    ProcessingContent()
                }
                
                is ScannerUiState.ReceiptExtracted -> {
                    val state = uiState as ScannerUiState.ReceiptExtracted
                    var merchantName by remember { mutableStateOf(state.merchantName) }
                    var date by remember { mutableStateOf(state.date) }
                    var items by remember { mutableStateOf(state.items) }
                    var totalAmount by remember { mutableStateOf(state.totalAmount) }
                    var merchantNameError by remember { mutableStateOf<String?>(null) }
                    
                    ReceiptEditDialog(
                        merchantName = merchantName,
                        onMerchantNameChange = {
                            merchantName = it
                            merchantNameError = if (it.isBlank()) "Merchant name is required" else null
                        },
                        date = date,
                        onDateChange = { date = it },
                        items = items,
                        onItemsChange = { items = it },
                        totalAmount = totalAmount,
                        onTotalAmountChange = { totalAmount = it },
                        merchantNameError = merchantNameError,
                        currency = currency,
                        onSave = {
                            if (merchantName.isNotBlank()) {
                                viewModel.updateReceiptData(merchantName, date, items, totalAmount)
                                viewModel.saveReceipt()
                            } else {
                                merchantNameError = "Merchant name is required"
                            }
                        },
                        onCancel = {
                            viewModel.cancelEditing()
                        }
                    )
                }
                
                is ScannerUiState.Error -> {
                    ErrorContent(
                        message = (uiState as ScannerUiState.Error).message,
                        onRetry = {
                            viewModel.reset()
                        }
                    )
                }
                
                is ScannerUiState.Success -> {
                    SuccessContent(
                        onContinue = {
                            viewModel.reset()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionHandler(
    cameraPermissionState: com.google.accompanist.permissions.PermissionState
) {
    LaunchedEffect(cameraPermissionState.status) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }
}

@Composable
fun PermissionDeniedContent(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera Permission Required",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Vaultic needs camera access to scan receipts.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRequestPermission
        ) {
            Text("Grant Permission")
        }
    }
}

@Composable
fun CameraContent(
    onCapture: (android.graphics.Bitmap) -> Unit,
    onError: (Exception) -> Unit
) {
    var cameraController by remember { mutableStateOf<CameraController?>(null) }
    
    Log.d(TAG, "CameraContent composable, controller: $cameraController")
    
    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onImageCaptured = onCapture,
            onError = onError,
            onControllerCreated = { controller ->
                Log.d(TAG, "CameraController created and received")
                cameraController = controller
            }
        )
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            FloatingActionButton(
                onClick = { 
                    Log.d(TAG, "Capture button clicked, controller: $cameraController")
                    cameraController?.capture() 
                },
                modifier = Modifier.size(72.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Camera,
                    contentDescription = "Capture",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
fun ProcessingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Processing receipt...",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRetry) {
            Text("Retry")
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
        Text(
            text = "Success!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Receipt saved successfully",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onContinue) {
            Text("Continue")
        }
    }
}
