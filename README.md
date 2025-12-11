# Borsa Tahmin - Stock Prediction System

A comprehensive Java-based stock prediction system using LSTM and XGBoost models for Turkish stock market (BIST) analysis.

## Features

### Core Functionality
- **LSTM Time-Series Model**: Deep learning model for sequential stock price prediction
- **XGBoost Classifier**: Gradient boosting model for technical indicator-based prediction
- **Multi-Model Ensemble**: Combines LSTM and XGBoost predictions for improved accuracy
- **Feature Engineering**: Automatic calculation of technical indicators (RSI, EMA, MACD, Bollinger Bands)
- **Two-Stage Analysis**: Quick screening followed by detailed analysis for efficiency

### Technical Features
- **Automatic Normalization/Denormalization**: Min-Max scaling for neural network inputs
- **Sequence Builder**: Prepares time-series data for LSTM training
- **Model Management**: Save/load trained models with versioning
- **Data Caching**: Multi-level caching (memory + disk) for Yahoo Finance data
- **Error-Tolerant JSON I/O**: Robust data persistence with error handling

### User Interfaces
- **REST API**: Spring Boot-based API for programmatic access
- **JavaFX UI**: Desktop application with real-time analysis and visualization
- **Automated Scheduler**: Periodic analysis with configurable cron expressions

### Configuration System
- Externalized configuration via `application.properties`
- Configurable model parameters (LSTM units, XGBoost depth, etc.)
- Adjustable screening thresholds and analysis targets

## Architecture

```
com.borsatahmin/
├── api/                    # REST API controllers
├── config/                 # Configuration classes
├── ml/                     # Machine learning models (LSTM, XGBoost)
├── model/                  # Data models and DTOs
├── scheduler/              # Automated analysis scheduler
├── service/                # Business logic services
├── ui/                     # JavaFX user interface
└── util/                   # Utility classes
```

## Requirements

- Java 17 or higher
- Maven 3.6+
- 4GB+ RAM (for model training)

## Installation

1. Clone the repository
2. Build the project:
   ```bash
   mvn clean install
   ```

## Usage

### Running as Spring Boot Application (REST API)

```bash
mvn spring-boot:run
```

The REST API will be available at `http://localhost:8080/api`

### Running JavaFX UI

```bash
mvn javafx:run
```

### REST API Endpoints

- `GET /api/analysis/ticker/{ticker}` - Analyze a single ticker
- `POST /api/analysis/tickers` - Analyze multiple tickers
- `GET /api/analysis/bist` - Analyze default BIST stocks
- `GET /api/config` - Get current configuration
- `POST /api/config/cache/clear` - Clear data cache

### Example API Request

```bash
curl -X GET http://localhost:8080/api/analysis/ticker/THYAO
```

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Target price increase threshold
stock.analysis.target.percent=0  # 0=4.9%, 1=9.9%, 2=14.9%, -1=2.9%

# LSTM Configuration
lstm.sequence.length=20
lstm.units.layer1=32
lstm.units.layer2=32
lstm.dropout.rate=0.3

# XGBoost Configuration
xgboost.max.depth=4
xgboost.learning.rate=0.1

# Scheduler
scheduler.enabled=true
scheduler.cron.expression=0 0 9 * * MON-FRI  # 9 AM weekdays
```

## Model Training

Models are trained automatically during analysis. Training data includes:
- Historical OHLCV data (1 year)
- Technical indicators (RSI, EMA, MACD, Bollinger Bands)
- Target variable (price increase threshold)

### LSTM Model
- Architecture: 2 LSTM layers (32 units each) + Dense output
- Input: Normalized [Close, Volume] sequences
- Output: Binary classification (price increase probability)

### XGBoost Model
- Features: RSI, EMA20, EMA50, MACD, Bollinger Bands, Volume
- Adaptive estimators based on data size
- Binary classification with logistic objective

## Data Flow

1. **Data Fetching**: Yahoo Finance API → Cache → StockData models
2. **Feature Engineering**: Calculate technical indicators
3. **Screening**: Quick analysis to filter promising stocks
4. **Model Training**: Train LSTM and XGBoost on historical data
5. **Prediction**: Generate ensemble predictions
6. **Results**: Return PredictionResult with probabilities

## Performance

- **Screening**: ~100 stocks in 30-60 seconds
- **Detailed Analysis**: ~10 stocks in 2-5 minutes
- **Memory Usage**: ~500MB-2GB depending on concurrent analyses

## Caching

- **Memory Cache**: Recent data (1 hour expiration)
- **Disk Cache**: JSON files in `cache/` directory
- **Model Cache**: Trained models in `models/` directory

## Logging

Logs are written to:
- Console: INFO level
- File: `logs/borsatahmin.log` (DEBUG level)
- Rolling policy: Daily rotation, 30-day retention

## Disclaimer

This system is for educational and research purposes only. It does not provide financial advice. Always conduct your own research and consult with financial professionals before making investment decisions.

## License

MIT License

## Author

Converted from Python to Java with enhanced features and modular architecture.
