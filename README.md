# SmartBully - AI-Powered Cyberbullying Detection

A fully functional Android application that detects cyberbullying, harassment, toxic language, and contextual offensive content across chat applications using Android Accessibility Services, on-device ML models, and cloud LLM enhancement.

## Features

### Core Functionality
- **Real-time Message Monitoring**: Uses Android AccessibilityService to monitor messages from WhatsApp, Messenger, Instagram, Telegram, and Snapchat
- **Multi-Stage ML Analysis**: 
  - On-device TensorFlow Lite toxicity classifier
  - Sentiment analysis
  - Context-aware offense scoring
  - Optional cloud LLM enhancement for borderline cases
- **Instant Alerts**: High-priority notifications for detected threats
- **Guardian Mode**: Send alerts to a parent or guardian
- **Comprehensive Logging**: Encrypted local storage of all detections

### Technology Stack
- **Language**: 100% Kotlin
- **Architecture**: MVVM + Clean Architecture
- **UI**: Jetpack Compose with Material 3
- **DI**: Hilt
- **Database**: Room + DataStore
- **ML**: TensorFlow Lite + Cloud LLM (Gemini/GPT)
- **Background**: Coroutines + Flow

## Project Structure

```
app/
├── accessibility/          # AccessibilityService implementation
├── data/
│   ├── local/             # Room database, DAOs, entities
│   ├── remote/            # Cloud API, DTOs
│   └── repository/        # Repository implementations
├── domain/
│   ├── model/             # Domain models
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Business logic
├── ml/                    # ML analyzers and cloud enhancer
├── notification/          # Alert management
└── presentation/          # UI (Compose screens, ViewModels)
```

## Setup Instructions

### 1. Prerequisites
- Android Studio Hedgehog or later
- Android SDK 26+
- Kotlin 1.9.20+

### 2. ML Models
Place your TensorFlow Lite models in `app/src/main/assets/`:
- `toxicity_model.tflite` - Multi-label toxicity classifier
- `sentiment_model.tflite` - Sentiment analysis model

If models are not provided, the app will use fallback heuristic analysis.

### 3. Cloud LLM Configuration
Update the base URL in `AppModule.kt`:
```kotlin
.baseUrl("https://your-llm-api.com/")
```

### 4. Build and Run
```bash
./gradlew assembleDebug
```

## Usage

### 1. Enable Accessibility Service
- Open the app
- Tap "Enable Service" on the dashboard
- Grant accessibility permissions in system settings

### 2. Configure Settings
- Adjust detection sensitivity (Low/Medium/High)
- Enable Guardian Mode and add guardian email
- Toggle Cloud AI Enhancement
- Choose Offline Mode for complete privacy

### 3. Monitor Detections
- View real-time alerts
- Check dashboard for weekly statistics
- Browse detailed logs with toxicity breakdowns

## Privacy & Security

- ✅ All data encrypted on device
- ✅ Messages anonymized before cloud processing
- ✅ No external sharing without permission
- ✅ Full offline mode support
- ✅ User can delete logs anytime

## ML Pipeline

### Stage 1: Toxicity Classification
Analyzes text for:
- Toxic content
- Severe toxicity
- Insults
- Harassment
- Threats
- Hate speech

### Stage 2: Sentiment Analysis
Determines emotional polarity (-1 to +1)

### Stage 3: Fusion & Scoring
Combines toxicity + sentiment into Context-Aware Offense Score (0-1)

### Stage 4: Cloud Enhancement (Optional)
Borderline cases (0.4-0.6) sent to cloud LLM for enhanced classification

## Severity Levels

- **HIGH** (≥0.75): Immediate alert, high priority notification
- **MEDIUM** (0.40-0.75): Warning alert, may trigger cloud analysis
- **LOW** (<0.40): Logged but no alert

## Testing

```bash
# Unit tests
./gradlew test

# UI tests
./gradlew connectedAndroidTest
```

## License

This project is for educational and safety purposes. Ensure compliance with local privacy laws and obtain proper consent before deployment.

## Contributing

Contributions welcome! Please ensure:
- Code follows Kotlin style guide
- All tests pass
- Privacy and security best practices maintained
