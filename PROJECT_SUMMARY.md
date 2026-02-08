# Vaultic - Project Summary

## Project Overview

Vaultic is a modern Android financial tracker app built with **Jetpack Compose**, **MVVM architecture**, and **Google Gemini AI** for intelligent multi-language receipt scanning.

## Tech Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Kotlin 1.9.24 |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Architecture** | MVVM with Clean Architecture |
| **Database** | Room 2.6.1 |
| **AI/OCR** | Google Gemini AI (generativeai:0.9.0) |
| **Camera** | CameraX 1.4.2 |
| **DI** | Hilt 2.51 |
| **Navigation** | Jetpack Navigation Compose 2.7.7 |
| **Permissions** | Accompanist Permissions 0.34.0 |
| **Serialization** | Kotlinx Serialization 1.6.3 |
| **Min SDK** | 24 (Android 7.0) |
| **Target SDK** | 34 (Android 14) |

## Files Overview

### Configuration (5 files)
- `build.gradle.kts` (root) - Project-level build config
- `settings.gradle.kts` - Project settings
- `gradle.properties` - Gradle properties with Java home
- `app/build.gradle.kts` - App-level build config with Gemini SDK
- `.gitignore` - Git ignore rules

### Application Setup (2 files)
- `VaulticApplication.kt` - Hilt application class
- `MainActivity.kt` - Main activity with navigation

### Data Layer (13 files)

**Models** (4 files)
- `data/model/Expense.kt` - Expense entity and ReceiptItem
- `data/model/Income.kt` - Income entity
- `data/model/Transaction.kt` - Transaction model and utilities
- `data/model/Currency.kt` - Currency enum with formatting

**Local Database** (5 files)
- `data/datasource/local/AppDatabase.kt` - Room database
- `data/datasource/local/Converters.kt` - Type converters for JSON
- `data/datasource/local/ExpenseDao.kt` - Expense data access
- `data/datasource/local/IncomeDao.kt` - Income data access
- `data/datasource/local/SettingsManager.kt` - Currency persistence

**OCR Processing** (1 file)
- `data/datasource/ocr/ReceiptOcrProcessor.kt` - Gemini AI integration

**Repositories** (2 files)
- `data/repository/ExpenseRepository.kt` - Expense business logic
- `data/repository/IncomeRepository.kt` - Income business logic

### Dependency Injection (2 files)
- `di/AppModule.kt` - App-level dependencies
- `di/DatabaseModule.kt` - Database and DAO providers

### UI Layer (17 files)

**Theme** (3 files)
- `ui/theme/Color.kt` - Material 3 color palette
- `ui/theme/Type.kt` - Typography system
- `ui/theme/Theme.kt` - App theme with dark mode

**Components** (7 files)
- `ui/components/CameraPreview.kt` - CameraX integration with controller
- `ui/components/ReceiptEditDialog.kt` - Edit receipt with quantity support
- `ui/components/StatCard.kt` - Financial stat display with currency
- `ui/components/TransactionCard.kt` - Transaction list item
- `ui/components/TransactionDetailBottomSheet.kt` - Transaction details
- `ui/components/VaulticBottomNav.kt` - Bottom navigation

**Navigation** (1 file)
- `ui/navigation/Routes.kt` - Screen routes

### Presentation Layer (12 files)

**Scanner Feature** (3 files)
- `presentation/scanner/ScannerUiState.kt` - Scanner state
- `presentation/scanner/ScannerViewModel.kt` - Scanner business logic
- `presentation/scanner/ScannerScreen.kt` - Camera and OCR UI

**Income Feature** (3 files)
- `presentation/income/IncomeUiState.kt` - Income form state
- `presentation/income/IncomeViewModel.kt` - Income business logic
- `presentation/income/IncomeScreen.kt` - Income form UI

**Dashboard Feature** (3 files)
- `presentation/dashboard/DashboardUiState.kt` - Dashboard state
- `presentation/dashboard/DashboardViewModel.kt` - Dashboard business logic
- `presentation/dashboard/DashboardScreen.kt` - Dashboard with charts

**Settings Feature** (3 files)
- `presentation/settings/SettingsUiState.kt` - Settings state
- `presentation/settings/SettingsViewModel.kt` - Settings logic
- `presentation/settings/SettingsScreen.kt` - Settings UI

### Resources (6 files)
- `res/AndroidManifest.xml` - App manifest with permissions
- `res/values/strings.xml` - String resources
- `res/values/colors.xml` - Color resources
- `res/values/themes.xml` - Theme resources
- `res/xml/file_paths.xml` - File provider paths
- `res/mipmap-anydpi-v26/ic_launcher.xml` - Adaptive icon

**Total Files**: ~55 files

## Key Features Implemented

### 1. AI Receipt Scanner ✅
- Camera preview with CameraX and capture button
- **Google Gemini Vision AI** for multi-language OCR
- Supports any language (English, Indonesian, Spanish, Chinese, etc.)
- Flexible number format detection (comma/dot thousands)
- Intelligent extraction of merchant, date, items, total
- Manual expense entry option (bypasses OCR)
- Edit dialog with item name, price, and quantity fields
- Save/Cancel buttons always visible (scrollable dialog)

### 2. Income Tracking ✅
- Form with validation
- Source selection
- Date picker
- Optional notes field
- Success feedback

### 3. Financial Dashboard ✅
- Total income, expenses, balance cards with currency
- **Daily breakdown charts** for current month (income/expense tabs)
- Recent transactions list
- **Tap to view** transaction details in bottom sheet
- **Bottom sheet shows**:
  - For expenses: Item list (name, qty × price), total
  - For income: Notes/details
  - Delete button with confirmation dialog
- Delete transactions
- Empty state handling

### 4. Settings ✅
- Currency selection (USD, IDR, EUR)
- Dynamic formatting:
  - USD: `$ 1,234.56`
  - IDR: `Rp 1.234.567`
  - EUR: `€ 1.234,56`
- Format changes applied immediately
- API key configured in `local.properties`

### 5. Navigation ✅
- Bottom navigation with 4 tabs
- Scanner, Dashboard, Income, Settings
- State preservation

## Architecture Highlights

### Clean Architecture
```
presentation/    # UI Layer (ViewModels, Screens)
├── ViewModel exposes StateFlow<Currency> from SettingsManager
├── Screens collect currency and pass to components
└── Components receive currency as parameter

data/           # Data Layer
├── SettingsManager: Currency persistence with StateFlow
├── Repositories: Business logic
└── Models: Data classes

di/             # Dependency Injection
└── Hilt modules provide dependencies
```

### MVVM Pattern
- **View**: Composable screens
- **ViewModel**: Business logic, exposes currency StateFlow
- **Model**: Room entities
- **Repository**: Data operations

### Currency Flow
```
SettingsScreen (user changes currency)
    ↓
SettingsManager.saveCurrency() → Updates SharedPreferences
    ↓
SettingsManager._currency.emit(newCurrency)
    ↓
DashboardViewModel.currency / ScannerViewModel.currency
    ↓
Screens collect and pass to components
    ↓
Components display with correct format
```

## Configuration

### API Key Setup
1. Get free API key from https://ai.google.dev/
2. Create `local.properties` in project root:
```properties
GEMINI_API_KEY=AIzaSyYourApiKeyHere
```
3. Key is automatically injected into BuildConfig

### Currency Setup
- Default: USD
- Change in Settings tab
- All amounts update immediately

## Build Instructions

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Or run from Android Studio
```

## Known Limitations

1. Charts are simple custom implementation
2. No expense categories/tags yet
3. No budgeting features
4. No cloud sync (local only)
5. Charts show current month only (daily breakdown)

## Testing Considerations

### Manual Testing Checklist
- [ ] Camera permission flow
- [ ] Receipt scanning with Gemini AI
- [ ] Manual expense entry
- [ ] Currency format changes
- [ ] Transaction detail bottom sheet
- [ ] Delete transaction with confirmation
- [ ] Income tracking
- [ ] Dashboard charts
- [ ] Settings persistence

### Automated Tests (Not Implemented)
- ViewModel unit tests
- Repository tests
- UI/Compose tests

## Version Information

- **Version**: 1.0.0
- **Version Code**: 1
- **Application ID**: com.vaultic
- **Last Updated**: February 2026

---

**Project Status**: ✅ Complete with AI-powered OCR, multi-currency support, and transaction management
