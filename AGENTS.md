# Vaultic - Agent Handover Guide

## Project Overview
Android financial tracker app with AI-powered receipt scanning. Built with Kotlin, Jetpack Compose, MVVM architecture, Hilt DI, and Room database.

## Build Commands

```bash
# Full build
./gradlew build

# Clean build
./gradlew clean build

# Compile only
./gradlew compileDebugKotlin

# Install debug APK
./gradlew installDebug

# Run all tests
./gradlew test

# Run unit tests only
./gradlew testDebugUnitTest

# Run single test class
./gradlew testDebugUnitTest --tests "com.vaultic.ExampleUnitTest"

# Run single test method
./gradlew testDebugUnitTest --tests "com.vaultic.ExampleUnitTest.testMethod"

# Run instrumentation tests
./gradlew connectedAndroidTest

# Generate lint report
./gradlew lint

# Check dependencies
./gradlew dependencies
```

## Code Style Guidelines

### Kotlin Official Style
Project uses Kotlin Official code style (configured in `.idea/codeStyles/Project.xml`).

### Imports - Ordering
```kotlin
// 1. Android imports (androidx)
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

// 2. Third-party libraries (alphabetical)
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow

// 3. Project imports (com.vaultic)
import com.vaultic.data.model.Currency
import com.vaultic.data.repository.ExpenseRepository
```

### Naming Conventions

**Files:**
- Screens: `FeatureScreen.kt`
- ViewModels: `FeatureViewModel.kt`
- UI State: `FeatureUiState.kt`
- Repositories: `FeatureRepository.kt`
- DAOs: `FeatureDao.kt`
- Components: `FeatureCard.kt`, `FeatureBottomSheet.kt`

**Classes:**
- ViewModels: `DashboardViewModel`
- UI State: `DashboardUiState` (data class or sealed class)
- Repositories: `ExpenseRepository`
- Screens: `DashboardScreen` (@Composable)

**Functions:**
- Composables: `DashboardScreen()`, `StatCard()`
- ViewModel methods: `loadData()`, `saveExpense()`
- Repository methods: `getExpenses()`, `insertExpense()`
- Private helpers: `calculateTotal()`, `parseItems()`

**Variables:**
- StateFlow private: `_uiState`
- StateFlow public: `uiState`
- Composable state: `val data by viewModel.data.collectAsState()`
- Constants: `TAG`, `DATABASE_NAME`

### Types & State Management

**UI State Pattern:**
```kotlin
// Sealed class for screens with multiple states
sealed class FeatureUiState {
    object Loading : FeatureUiState()
    data class Success(val data: Data) : FeatureUiState()
    data class Error(val message: String) : FeatureUiState()
}

// Data class for simple state aggregation
data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val isLoading: Boolean = true,
    val error: String? = null
)
```

**StateFlow Pattern:**
```kotlin
@HiltViewModel
class FeatureViewModel @Inject constructor(...) : ViewModel() {
    private val _uiState = MutableStateFlow<FeatureUiState>(FeatureUiState.Loading)
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()
    
    // Shared currency from SettingsManager (expose directly)
    val currency: StateFlow<Currency> = settingsManager.currency
}

// In Composable
@Composable
fun FeatureScreen(viewModel: FeatureViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val currency by viewModel.currency.collectAsState()
}
```

### Error Handling

**Repository Level:**
```kotlin
// Use Result<T> for operations that can fail
suspend fun operation(): Result<Data> = try {
    val result = dao.getData()
    Result.success(result)
} catch (e: Exception) {
    Result.failure(e)
}
```

**ViewModel Level:**
```kotlin
viewModelScope.launch {
    _uiState.value = FeatureUiState.Loading
    repository.operation()
        .onSuccess { data ->
            _uiState.value = FeatureUiState.Success(data)
        }
        .onFailure { e ->
            Log.e(TAG, "Operation failed", e)
            _uiState.value = FeatureUiState.Error("Failed: ${e.message}")
        }
}
```

**Logging:**
```kotlin
private const val TAG = "FeatureViewModel"

Log.d(TAG, "Debug message")
Log.e(TAG, "Error message", exception)
```

### Architecture Patterns

**Clean Architecture Layers:**
```
presentation/     # UI Layer (Screens, ViewModels)
├── Screen.kt
├── ViewModel.kt
└── UiState.kt

data/            # Data Layer
├── datasource/  # DAOs, API, Settings
├── model/       # Data classes
└── repository/  # Repositories

di/              # Dependency Injection
└── modules

ui/              # Shared UI Components
├── components/
├── theme/
└── navigation/
```

**Dependency Injection:**
```kotlin
// Use Hilt for all dependencies
@HiltViewModel
class ViewModel @Inject constructor(
    private val repository: Repository,
    settingsManager: SettingsManager
) : ViewModel()

// Don't create manual singletons
```

### Composable Guidelines

**Parameters:**
```kotlin
@Composable
fun TransactionCard(
    transaction: Transaction,
    currency: Currency,        // Pass through hierarchy, don't inject
    onClick: () -> Unit,
    modifier: Modifier = Modifier  // Always include
) { ... }
```

**Preview:**
```kotlin
@Preview
@Composable
private fun TransactionCardPreview() {
    VaulticTheme {
        TransactionCard(
            transaction = sampleTransaction,
            currency = Currency.USD,
            onClick = {}
        )
    }
}
```

### Currency Handling

**Rule:** Pass currency through composable hierarchy, never inject SettingsManager in UI components.

```kotlin
// ViewModel exposes
val currency: StateFlow<Currency> = settingsManager.currency

// Screen collects and passes down
val currency by viewModel.currency.collectAsState()
TransactionCard(..., currency = currency)

// Component uses parameter
fun TransactionCard(..., currency: Currency) {
    Text(formatAmount(amount, currency))
}
```

### Formatting

**Amount Formatting:**
```kotlin
// Use formatAmount() for all currency displays
Text(formatAmount(1234.56, currency))  // "Rp 1.235" or "$ 1,234.56"
```

**Date Formatting:**
```kotlin
// Use formatDate() from Transaction.kt
Text(formatDate(timestamp))
```

## Quick Reference

### Key Files
| Purpose | Location |
|---------|----------|
| MainActivity | `MainActivity.kt` |
| Navigation | `Routes.kt` |
| Theme | `ui/theme/Theme.kt` |
| Database | `data/datasource/local/AppDatabase.kt` |
| Currency | `data/model/Currency.kt` |
| OCR | `data/datasource/ocr/ReceiptOcrProcessor.kt` |

### Common Imports
```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
```

### External Rules
- No Cursor rules found (`.cursorrules` or `.cursor/rules/`)
- No Copilot instructions found (`.github/copilot-instructions.md`)

## Notes
- **Always read before modifying** - Use Read tool first
- **Follow existing patterns** - Match code style and architecture
- **Test after changes** - Run `./gradlew build` to verify
- **Update docs** - Keep README/PROJECT_SUMMARY in sync
- **Use Hilt** - Never create manual singletons
- **StateFlow over LiveData** - For reactive UI
- **Material 3** - Use latest Material design components

Last Updated: February 2026
