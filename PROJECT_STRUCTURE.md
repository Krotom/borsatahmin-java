# Project Structure

## Overview
This document describes the complete structure of the Borsa Tahmin Stock Prediction System.

## Directory Structure

```
borsatahmin-java/
├── src/
│   ├── main/
│   │   ├── java/com/borsatahmin/
│   │   │   ├── api/                          # REST API Controllers
│   │   │   │   ├── AnalysisController.java   # Stock analysis endpoints
│   │   │   │   └── ConfigController.java     # Configuration endpoints
│   │   │   │
│   │   │   ├── config/                       # Configuration Classes
│   │   │   │   ├── AppConfig.java            # Main application config
│   │   │   │   ├── FeatureConfig.java        # Feature engineering config
│   │   │   │   ├── LSTMConfig.java           # LSTM model config
│   │   │   │   ├── ScreeningConfig.java      # Screening parameters
│   │   │   │   └── XGBoostConfig.java        # XGBoost model config
│   │   │   │
│   │   │   ├── ml/                           # Machine Learning Models
│   │   │   │   ├── LSTMModel.java            # LSTM time-series model
│   │   │   │   └── XGBoostModel.java         # XGBoost classifier
│   │   │   │
│   │   │   ├── model/                        # Data Models & DTOs
│   │   │   │   ├── AnalysisReport.java       # Complete analysis report
│   │   │   │   ├── LSTMSequence.java         # LSTM sequence data
│   │   │   │   ├── PredictionResult.java     # Prediction output
│   │   │   │   ├── ScreeningResult.java      # Quick screening result
│   │   │   │   └── StockData.java            # Stock OHLCV + indicators
│   │   │   │
│   │   │   ├── scheduler/                    # Automated Scheduling
│   │   │   │   └── AnalysisScheduler.java    # Periodic analysis scheduler
│   │   │   │
│   │   │   ├── service/                      # Business Logic Services
│   │   │   │   ├── DataService.java          # Data fetching & caching
│   │   │   │   ├── FeatureEngineeringService.java  # Technical indicators
│   │   │   │   ├── ModelManager.java         # Model persistence
│   │   │   │   ├── SequenceBuilder.java      # LSTM sequence builder
│   │   │   │   └── StockAnalyzer.java        # Main analysis engine
│   │   │   │
│   │   │   ├── ui/                           # JavaFX User Interface
│   │   │   │   ├── MainApplication.java      # JavaFX entry point
│   │   │   │   └── MainController.java       # UI controller
│   │   │   │
│   │   │   ├── util/                         # Utility Classes
│   │   │   │   ├── DataNormalizer.java       # Min-Max normalization
│   │   │   │   ├── JsonUtil.java             # JSON I/O utilities
│   │   │   │   └── StockTickers.java         # Ticker list utilities
│   │   │   │
│   │   │   └── BorsaTahminApplication.java   # Spring Boot main class
│   │   │
│   │   └── resources/
│   │       ├── application.properties        # Application configuration
│   │       ├── logback.xml                   # Logging configuration
│   │       ├── css/
│   │       │   └── style.css                 # JavaFX styles
│   │       └── fxml/
│   │           └── main.fxml                 # JavaFX layout
│   │
│   └── test/                                 # Unit tests (to be added)
│
├── cache/                                    # Data cache directory (auto-created)
├── models/                                   # Trained models (auto-created)
├── reports/                                  # Analysis reports (auto-created)
├── logs/                                     # Application logs (auto-created)
│
├── pom.xml                                   # Maven configuration
├── README.md                                 # Project documentation
├── .gitignore                                # Git ignore rules
├── build.bat                                 # Build script
├── run-api.bat                               # Run REST API
└── run-ui.bat                                # Run JavaFX UI
```

## Component Descriptions

### API Layer (`api/`)
- **AnalysisController**: REST endpoints for stock analysis
  - Single ticker analysis
  - Multiple ticker analysis
  - BIST stock analysis
- **ConfigController**: Configuration management endpoints
  - Get current config
  - Clear cache

### Configuration (`config/`)
- **AppConfig**: Main application settings (target %, workers, cache)
- **FeatureConfig**: Technical indicator parameters (RSI, EMA, Bollinger)
- **LSTMConfig**: LSTM architecture (layers, units, dropout, epochs)
- **ScreeningConfig**: Quick screening thresholds
- **XGBoostConfig**: XGBoost parameters (depth, learning rate, estimators)

### Machine Learning (`ml/`)
- **LSTMModel**: Deep learning time-series model using DeepLearning4J
  - 2-layer LSTM architecture
  - Binary classification output
  - Model save/load capabilities
- **XGBoostModel**: Gradient boosting classifier
  - Technical indicator features
  - Adaptive estimators
  - Feature importance analysis

### Data Models (`model/`)
- **StockData**: OHLCV data + technical indicators
- **PredictionResult**: Model predictions with metadata
- **ScreeningResult**: Quick screening metrics
- **AnalysisReport**: Complete analysis summary
- **LSTMSequence**: Prepared sequences for LSTM

### Services (`service/`)
- **DataService**: Yahoo Finance integration with multi-level caching
- **FeatureEngineeringService**: Calculate RSI, EMA, MACD, Bollinger Bands
- **SequenceBuilder**: Prepare time-series sequences for LSTM
- **ModelManager**: Save/load models and normalizers
- **StockAnalyzer**: Main analysis engine with ensemble prediction

### Scheduler (`scheduler/`)
- **AnalysisScheduler**: Automated periodic analysis
  - Configurable cron schedule
  - Report generation
  - Manual trigger support

### User Interface (`ui/`)
- **MainApplication**: JavaFX application launcher
- **MainController**: UI logic and event handling
- **FXML/CSS**: Layout and styling

### Utilities (`util/`)
- **DataNormalizer**: Min-Max scaling for neural networks
- **JsonUtil**: Error-tolerant JSON serialization
- **StockTickers**: Predefined ticker lists (BIST, sectors)

## Data Flow

1. **Input**: Ticker symbols
2. **Stage 1 - Screening**: Quick technical analysis (RSI, volume, momentum)
3. **Stage 2 - Detailed Analysis**:
   - Fetch historical data (Yahoo Finance)
   - Calculate technical indicators
   - Prepare LSTM sequences
   - Train LSTM model
   - Train XGBoost model
   - Generate ensemble prediction
4. **Output**: PredictionResult with probabilities

## Key Features

### Multi-Model Ensemble
- LSTM: Sequential pattern recognition
- XGBoost: Technical indicator classification
- Ensemble: Average of both predictions

### Caching Strategy
- **Memory Cache**: Recent data (Caffeine, 1-hour TTL)
- **Disk Cache**: JSON files for persistence
- **Model Cache**: Trained models for reuse

### Configuration
All parameters externalized in `application.properties`:
- Model hyperparameters
- Screening thresholds
- Cache settings
- Scheduler cron expressions

### Error Handling
- Graceful degradation on data fetch failures
- Error-tolerant JSON I/O
- Comprehensive logging
- Exception handling at all layers

## Running the Application

### Build
```bash
mvn clean install
# or
build.bat
```

### Run REST API
```bash
mvn spring-boot:run
# or
run-api.bat
```

### Run JavaFX UI
```bash
mvn javafx:run
# or
run-ui.bat
```

## API Endpoints

- `GET /api/analysis/ticker/{ticker}` - Analyze single ticker
- `POST /api/analysis/tickers` - Analyze multiple tickers
- `GET /api/analysis/bist` - Analyze BIST stocks
- `GET /api/config` - Get configuration
- `POST /api/config/cache/clear` - Clear cache

## Technologies Used

- **Spring Boot 3.2.0**: Application framework
- **DeepLearning4J 1.0.0-M2.1**: LSTM implementation
- **XGBoost 2.0.3**: Gradient boosting
- **JavaFX 21**: Desktop UI
- **Yahoo Finance API**: Stock data
- **Jackson**: JSON processing
- **Caffeine**: In-memory caching
- **Quartz**: Job scheduling
- **Logback**: Logging
- **Lombok**: Boilerplate reduction

## Performance Characteristics

- **Screening**: ~100 stocks in 30-60 seconds
- **Detailed Analysis**: ~10 stocks in 2-5 minutes
- **Memory Usage**: 500MB-2GB
- **Concurrent Workers**: Configurable (default: 8)

## Future Enhancements

- [ ] Model retraining scheduler
- [ ] Backtesting framework
- [ ] Portfolio optimization
- [ ] Real-time streaming data
- [ ] Advanced charting
- [ ] Email/SMS notifications
- [ ] Database persistence
- [ ] User authentication
- [ ] Multi-market support
