package com.borsatahmin.service;

import com.borsatahmin.config.AppConfig;
import com.borsatahmin.config.ScreeningConfig;
import com.borsatahmin.ml.LSTMModel;
import com.borsatahmin.ml.XGBoostModel;
import com.borsatahmin.model.*;
import com.borsatahmin.util.DataNormalizer;
import lombok.extern.slf4j.Slf4j;
import ml.dmlc.xgboost4j.java.XGBoostError;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Main analyzer engine for stock prediction with multi-model ensemble
 */
@Slf4j
@Service
public class StockAnalyzer {

    private final DataService dataService;
    private final FeatureEngineeringService featureService;
    private final SequenceBuilder sequenceBuilder;
    private final ModelManager modelManager;
    private final AppConfig appConfig;
    private final ScreeningConfig screeningConfig;
    private final LSTMModel lstmModelPrototype;
    private final XGBoostModel xgBoostModelPrototype;

    private final ExecutorService executorService;

    public StockAnalyzer(DataService dataService,
                         FeatureEngineeringService featureService,
                         SequenceBuilder sequenceBuilder,
                         ModelManager modelManager,
                         AppConfig appConfig,
                         ScreeningConfig screeningConfig,
                         LSTMModel lstmModelPrototype,
                         XGBoostModel xgBoostModelPrototype) {
        this.dataService = dataService;
        this.featureService = featureService;
        this.sequenceBuilder = sequenceBuilder;
        this.modelManager = modelManager;
        this.appConfig = appConfig;
        this.screeningConfig = screeningConfig;
        this.lstmModelPrototype = lstmModelPrototype;
        this.xgBoostModelPrototype = xgBoostModelPrototype;

        // Create thread pool for parallel processing
        this.executorService = Executors.newFixedThreadPool(appConfig.getMaxWorkers());
    }

    /**
     * Analyze multiple tickers with two-stage screening
     */
    public AnalysisReport analyzeMultipleTickers(List<String> tickers) {
        long startTime = System.currentTimeMillis();
        log.info("Starting analysis for {} tickers", tickers.size());

        AnalysisReport.AnalysisReportBuilder reportBuilder = AnalysisReport.builder()
                .timestamp(LocalDateTime.now())
                .totalStocksScanned(tickers.size());

        try {
            // Stage 1: Quick screening
            log.info("Stage 1: Quick screening");
            List<ScreeningResult> screeningResults = quickScreenTickers(tickers);
            reportBuilder.screeningResults(screeningResults);

            // Select promising candidates
            List<String> promisingTickers = selectPromisingTickers(screeningResults);
            log.info("Selected {} promising tickers for detailed analysis", promisingTickers.size());
            reportBuilder.stocksAnalyzed(promisingTickers.size());

            // Stage 2: Detailed analysis
            log.info("Stage 2: Detailed analysis");
            List<PredictionResult> predictionResults = detailedAnalysis(promisingTickers, screeningResults);
            reportBuilder.predictionResults(predictionResults);
            reportBuilder.successfulPredictions(predictionResults.size());

            reportBuilder.status("SUCCESS");

        } catch (Exception e) {
            log.error("Analysis failed", e);
            reportBuilder.status("FAILED");
            reportBuilder.errorMessage(e.getMessage());
        }

        long endTime = System.currentTimeMillis();
        reportBuilder.executionTimeMs(endTime - startTime);

        AnalysisReport report = reportBuilder.build();
        log.info("Analysis completed in {} seconds", report.getExecutionTimeSeconds());

        return report;
    }

    /**
     * Quick screening of tickers
     */
    private List<ScreeningResult> quickScreenTickers(List<String> tickers) {
        List<Future<ScreeningResult>> futures = new ArrayList<>();

        // Submit screening tasks
        for (String ticker : tickers) {
            futures.add(executorService.submit(() -> quickScreenTicker(ticker)));
        }

        // Collect results
        List<ScreeningResult> results = new ArrayList<>();
        for (Future<ScreeningResult> future : futures) {
            try {
                ScreeningResult result = future.get(30, TimeUnit.SECONDS);
                if (result != null) {
                    results.add(result);
                }
            } catch (Exception e) {
                log.warn("Screening task failed: {}", e.getMessage());
            }
        }

        // Sort by score
        results.sort(Comparator.comparingInt(ScreeningResult::getScore).reversed());

        return results;
    }

    /**
     * Quick screen a single ticker
     */
    private ScreeningResult quickScreenTicker(String ticker) {
        try {
            log.debug("Quick screening: {}", ticker);

            // Download recent data
            List<StockData> data = dataService.downloadStockData(ticker, screeningConfig.getPeriod());

            if (data == null || data.size() < 20) {
                log.debug("{}: Insufficient data", ticker);
                return null;
            }

            // Add technical indicators
            featureService.addTechnicalIndicators(data);

            // Calculate screening metrics
            double rsi = featureService.calculateRSIForLast(data);
            double volumeRatio = featureService.calculateVolumeRatio(data);
            double momentum5d = featureService.calculateMomentum5d(data);
            boolean aboveEma = featureService.isPriceAboveEMA20(data);
            double currentPrice = data.get(data.size() - 1).getClose();

            // Calculate score
            int score = 0;
            if (rsi >= screeningConfig.getRsi().getMin() && rsi <= screeningConfig.getRsi().getMax()) {
                score++;
            }
            if (aboveEma) {
                score++;
            }
            if (volumeRatio > screeningConfig.getVolume().getRatioThreshold()) {
                score++;
            }
            if (momentum5d > 0) {
                score++;
            }

            return ScreeningResult.builder()
                    .ticker(ticker)
                    .score(score)
                    .rsi(rsi)
                    .currentPrice(currentPrice)
                    .volumeRatio(volumeRatio)
                    .momentum5d(momentum5d)
                    .aboveEma(aboveEma)
                    .build();

        } catch (Exception e) {
            log.warn("Error screening {}: {}", ticker, e.getMessage());
            return null;
        }
    }

    /**
     * Select promising tickers based on screening results
     */
    private List<String> selectPromisingTickers(List<ScreeningResult> screeningResults) {
        // First try score >= 3
        List<ScreeningResult> promising = screeningResults.stream()
                .filter(r -> r.getScore() >= 3)
                .collect(Collectors.toList());

        // If not enough, try score >= 2
        if (promising.size() < 5) {
            promising = screeningResults.stream()
                    .filter(r -> r.getScore() >= screeningConfig.getMinScore())
                    .limit(12)
                    .collect(Collectors.toList());
        }

        // Cap at max candidates
        if (promising.size() > screeningConfig.getMaxCandidates()) {
            promising = promising.subList(0, screeningConfig.getMaxCandidates());
        }

        return promising.stream()
                .map(ScreeningResult::getTicker)
                .collect(Collectors.toList());
    }

    /**
     * Detailed analysis of promising tickers
     */
    private List<PredictionResult> detailedAnalysis(List<String> tickers, List<ScreeningResult> screeningResults) {
        List<PredictionResult> results = new ArrayList<>();

        for (String ticker : tickers) {
            try {
                PredictionResult result = analyzeTicker(ticker);
                if (result != null) {
                    // Add screening info
                    screeningResults.stream()
                            .filter(s -> s.getTicker().equals(ticker))
                            .findFirst()
                            .ifPresent(screening -> {
                                result.setScreeningScore(screening.getScore());
                                result.setVolumeRatio(screening.getVolumeRatio());
                                result.setMomentum5d(screening.getMomentum5d());
                                result.setRsi(screening.getRsi());
                                result.setAboveEma(screening.isAboveEma());
                            });

                    results.add(result);
                }
            } catch (Exception e) {
                log.error("Error analyzing {}: {}", ticker, e.getMessage());
            }
        }

        // Sort by ensemble probability
        results.sort(Comparator.comparingDouble(PredictionResult::getEnsembleProbability).reversed());

        return results;
    }

    /**
     * Analyze a single ticker with LSTM and XGBoost
     */
    public PredictionResult analyzeTicker(String ticker) {
        try {
            log.info("Analyzing ticker: {}", ticker);

            // Download data
            List<StockData> data = dataService.downloadStockData(ticker, "1y");

            if (data == null || data.size() < 100) {
                log.warn("{}: Insufficient data", ticker);
                return null;
            }

            // Add technical indicators
            featureService.addTechnicalIndicators(data);
            featureService.calculateTarget(data, appConfig.getTarget().getTargetValue());

            // Remove incomplete data
            List<StockData> cleanData = featureService.removeIncompleteData(data);

            if (cleanData.size() < 50) {
                log.warn("{}: Insufficient clean data", ticker);
                return null;
            }

            // Train models and predict
            double lstmProb = trainAndPredictLSTM(ticker, cleanData);
            double xgbProb = trainAndPredictXGBoost(ticker, cleanData);

            // Ensemble prediction
            double ensembleProb = (lstmProb + xgbProb) / 2.0;

            // Get current price
            double currentPrice = cleanData.get(cleanData.size() - 1).getClose();

            return PredictionResult.builder()
                    .ticker(ticker)
                    .timestamp(LocalDateTime.now())
                    .currentPrice(currentPrice)
                    .lstmProbability(lstmProb)
                    .xgboostProbability(xgbProb)
                    .ensembleProbability(ensembleProb)
                    .build();

        } catch (Exception e) {
            log.error("Error analyzing {}: {}", ticker, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Train and predict using LSTM
     */
    private double trainAndPredictLSTM(String ticker, List<StockData> data) {
        try {
            // Create new model instance
            LSTMModel model = new LSTMModel(lstmModelPrototype.getLstmConfig());
            DataNormalizer normalizer = new DataNormalizer();

            // Build sequences
            LSTMSequence sequences = sequenceBuilder.buildSequences(data, normalizer);

            if (sequences == null) {
                log.warn("{}: Failed to build LSTM sequences", ticker);
                return 0.01;
            }

            // Check for positive examples
            int positiveExamples = sequenceBuilder.countPositiveExamples(sequences);
            if (positiveExamples == 0) {
                log.warn("{}: No positive examples for LSTM", ticker);
                return 0.01;
            }

            // Split train/test
            LSTMSequence[] split = sequenceBuilder.splitTrainTest(sequences, 0.8);
            LSTMSequence trainSeq = split[0];

            // Build and train model
            model.buildModel(sequences.getSequenceLength(), sequences.getNumFeatures());
            int epochs = sequenceBuilder.calculateAdaptiveEpochs(trainSeq.getNumSamples());
            model.train(trainSeq, epochs);

            // Predict
            INDArray predictionInput = sequenceBuilder.buildPredictionSequence(data, normalizer);
            double prediction = model.predict(predictionInput);

            log.debug("{}: LSTM prediction = {}", ticker, prediction);
            return prediction;

        } catch (Exception e) {
            log.error("{}: LSTM error - {}", ticker, e.getMessage());
            return 0.01;
        }
    }

    /**
     * Train and predict using XGBoost
     */
    private double trainAndPredictXGBoost(String ticker, List<StockData> data) {
        try {
            // Create new model instance
            XGBoostModel model = new XGBoostModel(xgBoostModelPrototype.getXgBoostConfig());

            // Split train/test
            int splitIdx = (int) (data.size() * 0.8);
            List<StockData> trainData = data.subList(0, splitIdx);
            List<StockData> testData = data.subList(splitIdx, data.size());

            // Train model
            model.train(trainData, testData);

            // Predict on last data point
            StockData lastData = data.get(data.size() - 1);
            double prediction = model.predict(lastData);

            log.debug("{}: XGBoost prediction = {}", ticker, prediction);
            return prediction;

        } catch (XGBoostError e) {
            log.error("{}: XGBoost error - {}", ticker, e.getMessage());
            return 0.01;
        }
    }

    /**
     * Shutdown executor service
     */
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }
}
