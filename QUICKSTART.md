# Quick Start Guide

## Prerequisites

1. **Java 17 or higher**
   ```bash
   java -version
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **Minimum 4GB RAM** (for model training)

## Installation

### Step 1: Build the Project

```bash
mvn clean install
```

Or on Windows:
```bash
build.bat
```

This will:
- Download all dependencies
- Compile the source code
- Run tests (if any)
- Create executable JAR

## Running the Application

### Option 1: REST API Mode

Start the Spring Boot REST API server:

```bash
mvn spring-boot:run
```

Or on Windows:
```bash
run-api.bat
```

The API will be available at: `http://localhost:8080/api`

### Option 2: JavaFX UI Mode

Start the desktop application:

```bash
mvn javafx:run
```

Or on Windows:
```bash
run-ui.bat
```

## Using the REST API

### 1. Analyze a Single Stock

```bash
curl http://localhost:8080/api/analysis/ticker/THYAO
```

Response:
```json
{
  "ticker": "THYAO.IS",
  "timestamp": "2024-01-15 10:30:00",
  "currentPrice": 245.50,
  "lstmProbability": 0.35,
  "xgboostProbability": 0.42,
  "ensembleProbability": 0.385,
  "confidenceLevel": "HIGH"
}
```

### 2. Analyze Multiple Stocks

```bash
curl -X POST http://localhost:8080/api/analysis/tickers \
  -H "Content-Type: application/json" \
  -d '["THYAO", "AKBNK", "GARAN"]'
```

### 3. Analyze All BIST Stocks

```bash
curl http://localhost:8080/api/analysis/bist
```

### 4. Get Configuration

```bash
curl http://localhost:8080/api/config
```

### 5. Clear Cache

```bash
curl -X POST http://localhost:8080/api/config/cache/clear
```

## Using the JavaFX UI

1. **Enter Tickers**: Type ticker symbols (comma-separated) in the input field
   - Example: `THYAO, AKBNK, GARAN`

2. **Analyze**: Click "Analyze" button to start analysis

3. **Quick BIST Analysis**: Click "Analyze BIST" for predefined stock list

4. **View Results**: Results appear in the table with:
   - Ticker symbol
   - Current price
   - LSTM probability
   - XGBoost probability
   - Ensemble probability
   - Confidence level

5. **Monitor Progress**: Watch the progress bar and log area

## Configuration

Edit `src/main/resources/application.properties`:

### Change Target Threshold

```properties
# 0 = 4.9%, 1 = 9.9%, 2 = 14.9%, -1 = 2.9%
stock.analysis.target.percent=0
```

### Adjust LSTM Parameters

```properties
lstm.sequence.length=20
lstm.units.layer1=32
lstm.units.layer2=32
lstm.dropout.rate=0.3
lstm.epochs.min=5
lstm.epochs.max=15
```

### Adjust XGBoost Parameters

```properties
xgboost.max.depth=4
xgboost.learning.rate=0.1
xgboost.n.estimators.min=30
xgboost.n.estimators.max=80
```

### Configure Scheduler

```properties
scheduler.enabled=true
# Run at 9:00 AM on weekdays
scheduler.cron.expression=0 0 9 * * MON-FRI
```

### Adjust Performance

```properties
# Number of parallel workers
stock.analysis.max.workers=8

# Cache expiration
stock.analysis.cache.max.age.hours=1
```

## Understanding Results

### Probability Values
- **0.0 - 0.1**: Low probability (📉)
- **0.1 - 0.3**: Medium probability (📈)
- **0.3 - 1.0**: High probability (🚀)

### Confidence Levels
- **LOW**: Ensemble probability < 10%
- **MEDIUM**: Ensemble probability 10-30%
- **HIGH**: Ensemble probability > 30%

### Screening Score
- **0-1**: Poor technical indicators
- **2**: Acceptable
- **3**: Good
- **4**: Excellent (all indicators positive)

## First Run Example

### Using REST API

1. Start the server:
   ```bash
   mvn spring-boot:run
   ```

2. Wait for "Application started successfully" message

3. Test with a single stock:
   ```bash
   curl http://localhost:8080/api/analysis/ticker/THYAO
   ```

4. Expected output: JSON with prediction results

### Using JavaFX UI

1. Start the UI:
   ```bash
   mvn javafx:run
   ```

2. Enter: `THYAO, AKBNK, GARAN`

3. Click "Analyze"

4. Wait for results (1-2 minutes)

5. View predictions in the table

## Troubleshooting

### Issue: Out of Memory Error

**Solution**: Increase JVM heap size
```bash
export MAVEN_OPTS="-Xmx4g"
mvn spring-boot:run
```

### Issue: Connection Timeout

**Solution**: Check internet connection (Yahoo Finance API requires internet)

### Issue: No Data Available

**Solution**:
- Verify ticker symbol is correct (must end with .IS for BIST)
- Check if market is open
- Try a different ticker

### Issue: Slow Performance

**Solution**: Reduce number of workers
```properties
stock.analysis.max.workers=4
```

### Issue: Cache Issues

**Solution**: Clear cache manually
```bash
rm -rf cache/
rm -rf models/
```

Or via API:
```bash
curl -X POST http://localhost:8080/api/config/cache/clear
```

## Directory Structure After First Run

```
borsatahmin-java/
├── cache/              # Cached stock data (JSON files)
├── models/             # Trained ML models
├── reports/            # Analysis reports (from scheduler)
├── logs/               # Application logs
│   └── borsatahmin.log
└── ...
```

## Performance Tips

1. **Use Screening**: Let the system filter stocks before detailed analysis
2. **Adjust Workers**: More workers = faster but more memory
3. **Cache Data**: Reuse cached data within 1 hour
4. **Limit Stocks**: Analyze 10-30 stocks at a time for best performance
5. **Monitor Memory**: Watch logs for memory usage

## Next Steps

1. **Customize Configuration**: Adjust parameters for your needs
2. **Set Up Scheduler**: Enable automated daily analysis
3. **Explore API**: Try different endpoints
4. **Review Logs**: Check `logs/borsatahmin.log` for details
5. **Analyze Results**: Compare LSTM vs XGBoost predictions

## Support

For issues or questions:
1. Check logs in `logs/borsatahmin.log`
2. Review `README.md` for detailed documentation
3. Check `PROJECT_STRUCTURE.md` for architecture details

## Example Workflow

### Daily Analysis Routine

1. **Morning**: Automated scheduler runs at 9 AM
2. **Review**: Check `reports/` directory for latest analysis
3. **Manual**: Run specific stocks via UI or API
4. **Monitor**: Track predictions vs actual performance
5. **Adjust**: Fine-tune configuration based on results

### Custom Analysis

1. Select stocks of interest
2. Run analysis via UI or API
3. Review ensemble probability
4. Check screening metrics (RSI, volume, momentum)
5. Make informed decisions

## Important Notes

⚠️ **Disclaimer**: This system is for educational purposes only. Not financial advice.

✅ **Best Practices**:
- Always verify predictions with fundamental analysis
- Use as one tool among many
- Don't rely solely on automated predictions
- Understand the limitations of ML models
- Keep configuration backed up

🔧 **Maintenance**:
- Clear cache weekly: `rm -rf cache/`
- Review logs regularly
- Update dependencies monthly
- Backup trained models if needed

Happy analyzing! 📊🚀
