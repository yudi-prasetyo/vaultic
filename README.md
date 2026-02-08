# Vaultic - AI-Powered Financial Tracker

A modern Android app for tracking expenses and income using **Google Gemini AI** for intelligent receipt scanning and multi-language support.

## Features

### 📷 AI Receipt Scanner
- Camera integration with CameraX
- **Google Gemini Vision AI** for intelligent OCR
- Supports **multiple languages** (English, Indonesian, Spanish, Chinese, Japanese, Korean, etc.)
- Flexible number format detection (comma/dot thousands separators)
- Extracts:
  - Merchant name
  - Date (ISO format)
  - Itemized list with quantities
  - Total amount
- Manual expense entry option (no camera required)
- Edit extracted data before saving with quantity support

### 💰 Income Tracking
- Easy income input form
- Multiple income sources (Salary, Freelance, Investment, etc.)
- Date picker for accurate tracking
- Optional notes field

### 📊 Financial Dashboard
- Total income, expenses, and balance
- **Daily breakdown charts** for current month
- Recent transactions list with bottom sheet details
- **Tap to view** transaction details
- **Multi-currency support** (USD, IDR, EUR)
- Clean, minimal Material 3 design

### ⚙️ Settings
- Currency selection (USD, IDR, EUR)
- Dynamic number formatting (e.g., 1.000.000 for IDR, 1,000,000 for USD)
- Display format changes applied immediately

## Tech Stack

- **Language**: Kotlin 1.9.24
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM with Clean Architecture
- **Database**: Room 2.6.1
- **AI/OCR**: Google Gemini AI (generativeai:0.9.0)
- **Dependency Injection**: Hilt 2.51
- **Camera**: CameraX 1.4.2
- **Navigation**: Jetpack Navigation Compose 2.7.7
- **Charts**: Custom bar charts with Compose Canvas
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Project Structure

```
vaultic/
├── app/
│   ├── src/main/
│   │   ├── java/com/vaultic/
│   │   │   ├── data/
│   │   │   │   ├── datasource/
│   │   │   │   │   ├── local/         # Room database
│   │   │   │   │   └── ocr/           # Gemini AI processing
│   │   │   │   ├── model/             # Data models
│   │   │   │   └── repository/        # Business logic
│   │   │   ├── di/                    # Hilt modules
│   │   │   ├── presentation/
│   │   │   │   ├── scanner/           # Receipt scanning
│   │   │   │   ├── income/            # Income tracking
│   │   │   │   ├── dashboard/         # Financial overview
│   │   │   │   └── settings/          # App settings
│   │   │   ├── ui/
│   │   │   │   ├── theme/             # Material 3 theming
│   │   │   │   ├── components/        # Reusable UI components
│   │   │   │   └── navigation/        # Navigation setup
│   │   │   ├── MainActivity.kt
│   │   │   └── VaulticApplication.kt
│   │   └── res/                       # Resources
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Setup & Configuration

### Prerequisites

- Android Studio Hedgehog or later
- JDK 17 or higher
- Android SDK 24+ (minSdk), 34 (targetSdk)

### 1. Clone & Open

```bash
git clone <repository-url>
cd vaultic
```

Open in Android Studio and sync Gradle files.

### 2. Configure API Key

Create `local.properties` in the project root:

```properties
sdk.dir=/path/to/your/android/sdk
GEMINI_API_KEY=AIzaSyYourApiKeyHere
```

**Get your free API key:** https://ai.google.dev/

**Note:** `local.properties` is in `.gitignore` and won't be committed.

### 3. Build & Run

```bash
# Build
./gradlew build

# Install debug version
./gradlew installDebug

# Or run from Android Studio
```

## Key Features Implementation

### Receipt Scanning with Gemini AI

The app uses **Google Gemini 1.5 Flash** with vision capabilities for receipt analysis:

```kotlin
// Direct image processing
val receiptData = ocrProcessor.processReceipt(bitmap)
```

**AI Capabilities:**
- **Multi-language support**: Reads receipts in any language
- **Flexible number formats**: Handles US ($1,234.56), European (€1.234,56), Indonesian (Rp 1.000.000), etc.
- **Intelligent extraction**: Understands receipt layout and context
- **High accuracy**: Better than traditional OCR for complex receipts

### Data Storage

Room database with entities:
- `Expense`: Merchant, date, items (JSON), total amount
- `Income`: Amount, source, date, notes

### UI Components

- **Material 3** design system
- **Bottom navigation** with 4 tabs: Scanner, Dashboard, Income, Settings
- **Bottom sheets** for transaction details
- **Responsive** cards and charts
- **Dark mode** support

### Currency System

Dynamic formatting based on selected currency:
- **USD**: `$ 1,000,000.00` (comma thousands, dot decimal)
- **IDR**: `Rp 1.000.000` (dot thousands, no decimal)
- **EUR**: `€ 1.000.000,00` (dot thousands, comma decimal)

## Usage

### Scan a Receipt

1. Navigate to Scanner tab
2. Grant camera permission
3. Point camera at receipt
4. Tap capture button or "+" for manual entry
5. Review and edit extracted data (items, quantities, prices)
6. Save expense

### Add Income

1. Navigate to Income tab
2. Enter amount
3. Select source
4. Choose date
5. Add notes (optional)
6. Save income

### View Dashboard

1. Navigate to Dashboard tab
2. View total income, expenses, balance
3. Check daily charts for current month
4. Tap any transaction to see details
5. Delete transactions from bottom sheet

### Change Settings

1. Navigate to Settings tab
2. Select your preferred currency
3. Format updates immediately across the app

## Architecture

### MVVM Pattern

- **View**: Composable screens with state hoisting
- **ViewModel**: Business logic, state management
- **Repository**: Data operations, caching
- **DataSource**: Local storage, external services

### Clean Architecture

Separation of concerns:
- `data/`: Data layer (repositories, datasources, models)
- `di/`: Dependency injection
- `presentation/`: UI layer (viewmodels, screens)
- `ui/`: Shared UI components

## Error Handling

- **Camera Permission**: Graceful request with rationale
- **OCR Failure**: Retry option with error message
- **Input Validation**: Real-time validation with error messages
- **Database Errors**: Proper exception handling
- **No API Key**: Clear message to add key in Settings

## Future Enhancements

- [ ] Expense categories and tags
- [ ] Budget tracking and alerts
- [ ] Export data to CSV/PDF
- [ ] Cloud sync with Firebase
- [ ] Advanced charts and analytics
- [ ] Transaction search and filters
- [ ] Recurring transactions
- [ ] Receipt image storage and viewing
- [ ] Multiple accounts/wallets

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is licensed under the MIT License.

## Author

Built with ❤️ using Jetpack Compose and Google Gemini AI

---

**Version**: 1.0.0  
**Last Updated**: February 2026
