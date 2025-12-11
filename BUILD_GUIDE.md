# Build and Deployment Guide

## Prerequisites Check

### 1. Verify Java Installation
```bash
java -version
```
Expected output: `java version "17.0.x"` or higher

If not installed, download from: https://adoptium.net/

### 2. Verify Maven Installation
```bash
mvn -version
```
Expected output: `Apache Maven 3.6.x` or higher

If not installed, download from: https://maven.apache.org/download.cgi

### 3. Set JAVA_HOME (if needed)
```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

# Linux/Mac
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export PATH=$JAVA_HOME/bin:$PATH
```

## Initial Build

### Step 1: Clean and Install Dependencies
```bash
mvn clean install
```

This will:
- Download all Maven dependencies (~500MB first time)
- Compile all Java source files
- Run tests (if any)
- Create executable JAR file

**Expected Duration**: 5-10 minutes (first time)

### Step 2: Verify Build Success
Look for:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX:XX min
```

### Step 3: Check Generated Files
```bash
ls target/
```

You should see:
- `borsatahmin-java-1.0.0.jar` - Executable JAR
- `classes/` - Compiled classes
- `generated-sources/` - Generated code

## Running the Application

### Option 1: REST API Server

#### Using Maven
```bash
mvn spring-boot:run
```

#### Using JAR
```bash
java -jar target/borsatahmin-java-1.0.0.jar
```

#### With Custom Memory Settings
```bash
java -Xmx4g -jar target/borsatahmin-java-1.0.0.jar
```

**Access**: http://localhost:8080/api

### Option 2: JavaFX Desktop UI

#### Using Maven
```bash
mvn javafx:run
```

#### Using JAR (requires JavaFX modules)
```bash
java --module-path /path/to/javafx-sdk/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/borsatahmin-java-1.0.0.jar
```

### Option 3: Both API and UI
Start API in one terminal, UI in another.

## Configuration

### Edit Configuration File
```bash
# Open in your editor
notepad src/main/resources/application.properties
# or
vim src/main/resources/application.properties
```

### Key Settings to Review

#### Server Configuration
```properties
server.port=8080
server.servlet.context-path=/api
```

#### Analysis Configuration
```properties
# Target threshold: -1=2.9%, 0=4.9%, 1=9.9%, 2=14.9%
stock.analysis.target.percent=0

# Number of parallel workers
stock.analysis.max.workers=8

# Cache expiration in hours
stock.analysis.cache.max.age.hours=1
```

#### LSTM Configuration
```properties
lstm.sequence.length=20
lstm.units.layer1=32
lstm.units.layer2=32
lstm.dropout.rate=0.3
lstm.epochs.min=5
lstm.epochs.max=15
lstm.batch.size=16
```

#### XGBoost Configuration
```properties
xgboost.n.estimators.min=30
xgboost.n.estimators.max=80
xgboost.learning.rate=0.1
xgboost.max.depth=4
```

#### Scheduler Configuration
```properties
scheduler.enabled=true
# Cron: second minute hour day month weekday
scheduler.cron.expression=0 0 9 * * MON-FRI
```

### Rebuild After Configuration Changes
```bash
mvn clean package
```

## IntelliJ IDEA Setup

### 1. Import Project
- File → Open → Select `pom.xml`
- Choose "Open as Project"
- Wait for Maven import to complete

### 2. Enable Annotation Processing
- File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
- Check "Enable annotation processing"
- Apply and OK

### 3. Install Lombok Plugin
- File → Settings → Plugins
- Search for "Lombok"
- Install and restart

### 4. Set SDK
- File → Project Structure → Project
- Set Project SDK to Java 17
- Set Language level to 17

### 5. Run Configurations

#### REST API Configuration
- Run → Edit Configurations → Add New → Spring Boot
- Main class: `com.borsatahmin.BorsaTahminApplication`
- VM options: `-Xmx4g`
- Name: "Borsa Tahmin API"

#### JavaFX UI Configuration
- Run → Edit Configurations → Add New → Application
- Main class: `com.borsatahmin.ui.MainApplication`
- VM options: `-Xmx4g --add-modules javafx.controls,javafx.fxml`
- Name: "Borsa Tahmin UI"

## Testing the Build

### 1. Health Check
```bash
curl http://localhost:8080/api/analysis/health
```
Expected: `Stock Analysis API is running`

### 2. Configuration Check
```bash
curl http://localhost:8080/api/config
```
Expected: JSON with configuration values

### 3. Single Stock Analysis
```bash
curl http://localhost:8080/api/analysis/ticker/THYAO
```
Expected: JSON with prediction results

### 4. Batch Analysis
```bash
curl -X POST http://localhost:8080/api/analysis/tickers \
  -H "Content-Type: application/json" \
  -d '["THYAO", "AKBNK", "GARAN"]'
```

## Troubleshooting

### Issue: Maven Build Fails

#### Problem: Dependencies not downloading
```
[ERROR] Failed to execute goal on project borsatahmin-java
```

**Solution**:
```bash
# Clear Maven cache
rm -rf ~/.m2/repository
# or on Windows
rmdir /s /q %USERPROFILE%\.m2\repository

# Rebuild
mvn clean install -U
```

#### Problem: Compilation errors
```
[ERROR] COMPILATION ERROR
```

**Solution**:
1. Verify Java 17 is installed
2. Check JAVA_HOME is set correctly
3. Enable annotation processing in IDE
4. Install Lombok plugin

### Issue: Application Won't Start

#### Problem: Port already in use
```
Port 8080 was already in use
```

**Solution**:
```properties
# Change port in application.properties
server.port=8081
```

Or kill the process:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

#### Problem: Out of memory
```
java.lang.OutOfMemoryError: Java heap space
```

**Solution**:
```bash
# Increase heap size
java -Xmx4g -jar target/borsatahmin-java-1.0.0.jar
```

Or in `application.properties`:
```properties
stock.analysis.max.workers=4
```

### Issue: JavaFX Won't Start

#### Problem: JavaFX modules not found
```
Error: JavaFX runtime components are missing
```

**Solution**:
```bash
# Use Maven plugin
mvn javafx:run

# Or add modules manually
java --module-path /path/to/javafx-sdk/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/borsatahmin-java-1.0.0.jar
```

### Issue: No Data Retrieved

#### Problem: Yahoo Finance connection fails
```
❌ THYAO: Veri indirme hatası
```

**Solution**:
1. Check internet connection
2. Verify ticker symbol is correct (must end with .IS)
3. Try different ticker
4. Clear cache: `rm -rf cache/`

### Issue: Slow Performance

**Solutions**:
1. Reduce workers:
   ```properties
   stock.analysis.max.workers=4
   ```

2. Reduce screening candidates:
   ```properties
   screening.max.candidates=5
   ```

3. Increase cache duration:
   ```properties
   stock.analysis.cache.max.age.hours=2
   ```

## Production Deployment

### 1. Build Production JAR
```bash
mvn clean package -DskipTests
```

### 2. Create Deployment Package
```bash
mkdir deployment
cp target/borsatahmin-java-1.0.0.jar deployment/
cp src/main/resources/application.properties deployment/
```

### 3. Run in Production
```bash
cd deployment
java -Xmx4g -jar borsatahmin-java-1.0.0.jar \
  --spring.config.location=./application.properties
```

### 4. Run as Background Service

#### Windows (using NSSM)
```bash
nssm install BorsaTahmin "C:\Program Files\Java\jdk-17\bin\java.exe"
nssm set BorsaTahmin AppParameters "-Xmx4g -jar C:\path\to\borsatahmin-java-1.0.0.jar"
nssm start BorsaTahmin
```

#### Linux (using systemd)
Create `/etc/systemd/system/borsatahmin.service`:
```ini
[Unit]
Description=Borsa Tahmin Stock Prediction
After=network.target

[Service]
Type=simple
User=borsatahmin
ExecStart=/usr/bin/java -Xmx4g -jar /opt/borsatahmin/borsatahmin-java-1.0.0.jar
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

Then:
```bash
sudo systemctl daemon-reload
sudo systemctl enable borsatahmin
sudo systemctl start borsatahmin
```

### 5. Monitor Logs
```bash
# Real-time monitoring
tail -f logs/borsatahmin.log

# Search for errors
grep ERROR logs/borsatahmin.log

# View last 100 lines
tail -n 100 logs/borsatahmin.log
```

## Docker Deployment (Optional)

### 1. Create Dockerfile
```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/borsatahmin-java-1.0.0.jar app.jar
COPY src/main/resources/application.properties application.properties
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx4g", "-jar", "app.jar"]
```

### 2. Build Docker Image
```bash
docker build -t borsatahmin:1.0.0 .
```

### 3. Run Container
```bash
docker run -d \
  --name borsatahmin \
  -p 8080:8080 \
  -v $(pwd)/cache:/app/cache \
  -v $(pwd)/models:/app/models \
  -v $(pwd)/logs:/app/logs \
  borsatahmin:1.0.0
```

## Performance Tuning

### JVM Options
```bash
java -Xmx4g \
     -Xms2g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar target/borsatahmin-java-1.0.0.jar
```

### Application Properties
```properties
# Optimize for your hardware
stock.analysis.max.workers=8
thread.pool.core.size=4
thread.pool.max.size=10

# Adjust cache
stock.analysis.cache.max.age.hours=2

# Reduce model complexity if needed
lstm.epochs.max=10
xgboost.n.estimators.max=60
```

## Maintenance

### Daily
- Check logs for errors
- Monitor memory usage
- Review analysis reports

### Weekly
- Clear old cache: `rm -rf cache/*`
- Review model performance
- Update configuration if needed

### Monthly
- Update dependencies: `mvn versions:display-dependency-updates`
- Backup trained models
- Review and optimize performance

## Backup Strategy

### What to Backup
1. Configuration: `application.properties`
2. Trained models: `models/`
3. Analysis reports: `reports/`
4. Logs (optional): `logs/`

### Backup Script
```bash
#!/bin/bash
BACKUP_DIR="backup/$(date +%Y%m%d)"
mkdir -p $BACKUP_DIR
cp src/main/resources/application.properties $BACKUP_DIR/
cp -r models/ $BACKUP_DIR/
cp -r reports/ $BACKUP_DIR/
tar -czf $BACKUP_DIR.tar.gz $BACKUP_DIR
rm -rf $BACKUP_DIR
```

## Getting Help

1. **Check Logs**: `logs/borsatahmin.log`
2. **Review Documentation**: README.md, QUICKSTART.md
3. **Verify Configuration**: application.properties
4. **Test Connectivity**: Try simple API calls
5. **Check Resources**: Monitor CPU/memory usage

## Summary

✅ **Build**: `mvn clean install`
✅ **Run API**: `mvn spring-boot:run`
✅ **Run UI**: `mvn javafx:run`
✅ **Test**: `curl http://localhost:8080/api/analysis/health`
✅ **Monitor**: `tail -f logs/borsatahmin.log`

Your Java stock prediction system is now ready to use! 🚀
