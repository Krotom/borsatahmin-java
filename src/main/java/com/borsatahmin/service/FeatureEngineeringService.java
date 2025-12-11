package com.borsatahmin.service;

import com.borsatahmin.config.FeatureConfig;
import com.borsatahmin.model.StockData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for calculating technical indicators and engineering features
 */
@Slf4j
@Service
public class FeatureEngineeringService {

    private final FeatureConfig featureConfig;

    public FeatureEngineeringService(FeatureConfig featureConfig) {
        this.featureConfig = featureConfig;
    }

    /**
     * Add all technical indicators to stock data
     */
    public List<StockData> addTechnicalIndicators(List<StockData> stockDataList) {
        if (stockDataList == null || stockDataList.isEmpty()) {
            return stockDataList;
        }

        log.debug("Adding technical indicators to {} data points", stockDataList.size());

        // Calculate indicators
        calculateRSI(stockDataList);
        calculateEMA(stockDataList, featureConfig.getEma().getShortWindow(), true);
        calculateEMA(stockDataList, featureConfig.getEma().getLongWindow(), false);
        calculateMACD(stockDataList);
        calculateBollingerBands(stockDataList);

        return stockDataList;
    }

    /**
     * Calculate RSI (Relative Strength Index)
     */
    private void calculateRSI(List<StockData> data) {
        int period = featureConfig.getRsi().getWindow();

        if (data.size() < period + 1) {
            log.warn("Not enough data to calculate RSI");
            return;
        }

        List<Double> gains = new ArrayList<>();
        List<Double> losses = new ArrayList<>();

        // Calculate price changes
        for (int i = 1; i < data.size(); i++) {
            double change = data.get(i).getClose() - data.get(i - 1).getClose();
            gains.add(Math.max(change, 0));
            losses.add(Math.max(-change, 0));
        }

        // Calculate initial average gain and loss
        double avgGain = gains.subList(0, period).stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double avgLoss = losses.subList(0, period).stream().mapToDouble(Double::doubleValue).average().orElse(0);

        // Calculate RSI for each point
        for (int i = period; i < data.size(); i++) {
            if (i > period) {
                avgGain = (avgGain * (period - 1) + gains.get(i - 1)) / period;
                avgLoss = (avgLoss * (period - 1) + losses.get(i - 1)) / period;
            }

            double rs = avgLoss == 0 ? 100 : avgGain / avgLoss;
            double rsi = 100 - (100 / (1 + rs));

            data.get(i).setRsi(rsi);
        }
    }

    /**
     * Calculate EMA (Exponential Moving Average)
     */
    private void calculateEMA(List<StockData> data, int period, boolean isShort) {
        if (data.size() < period) {
            log.warn("Not enough data to calculate EMA");
            return;
        }

        double multiplier = 2.0 / (period + 1);

        // Calculate initial SMA
        double sma = data.subList(0, period).stream()
                .mapToDouble(StockData::getClose)
                .average()
                .orElse(0);

        // Set initial EMA
        if (isShort) {
            data.get(period - 1).setEma20(sma);
        } else {
            data.get(period - 1).setEma50(sma);
        }

        // Calculate EMA for remaining points
        for (int i = period; i < data.size(); i++) {
            double previousEma = isShort ?
                    data.get(i - 1).getEma20() :
                    data.get(i - 1).getEma50();

            double ema = (data.get(i).getClose() - previousEma) * multiplier + previousEma;

            if (isShort) {
                data.get(i).setEma20(ema);
            } else {
                data.get(i).setEma50(ema);
            }
        }
    }

    /**
     * Calculate MACD (Moving Average Convergence Divergence)
     */
    private void calculateMACD(List<StockData> data) {
        int fastPeriod = 12;
        int slowPeriod = 26;

        if (data.size() < slowPeriod) {
            log.warn("Not enough data to calculate MACD");
            return;
        }

        // Calculate fast and slow EMAs
        List<Double> fastEMA = calculateEMAValues(data, fastPeriod);
        List<Double> slowEMA = calculateEMAValues(data, slowPeriod);

        // Calculate MACD line
        for (int i = slowPeriod - 1; i < data.size(); i++) {
            double macd = fastEMA.get(i) - slowEMA.get(i);
            data.get(i).setMacd(macd);
        }
    }

    /**
     * Helper method to calculate EMA values
     */
    private List<Double> calculateEMAValues(List<StockData> data, int period) {
        List<Double> emaValues = new ArrayList<>();
        double multiplier = 2.0 / (period + 1);

        // Initialize with zeros
        for (int i = 0; i < period - 1; i++) {
            emaValues.add(0.0);
        }

        // Calculate initial SMA
        double sma = data.subList(0, period).stream()
                .mapToDouble(StockData::getClose)
                .average()
                .orElse(0);
        emaValues.add(sma);

        // Calculate EMA for remaining points
        for (int i = period; i < data.size(); i++) {
            double ema = (data.get(i).getClose() - emaValues.get(i - 1)) * multiplier + emaValues.get(i - 1);
            emaValues.add(ema);
        }

        return emaValues;
    }

    /**
     * Calculate Bollinger Bands
     */
    private void calculateBollingerBands(List<StockData> data) {
        int period = featureConfig.getBollinger().getWindow();
        int stdMultiplier = featureConfig.getBollinger().getStd();

        if (data.size() < period) {
            log.warn("Not enough data to calculate Bollinger Bands");
            return;
        }

        for (int i = period - 1; i < data.size(); i++) {
            List<Double> window = new ArrayList<>();
            for (int j = i - period + 1; j <= i; j++) {
                window.add(data.get(j).getClose());
            }

            double sma = window.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double variance = window.stream()
                    .mapToDouble(price -> Math.pow(price - sma, 2))
                    .average()
                    .orElse(0);
            double std = Math.sqrt(variance);

            data.get(i).setBollingerHigh(sma + (stdMultiplier * std));
            data.get(i).setBollingerLow(sma - (stdMultiplier * std));
        }
    }

    /**
     * Calculate target variable (price increase threshold)
     */
    public void calculateTarget(List<StockData> data, double targetThreshold) {
        for (int i = 0; i < data.size() - 1; i++) {
            double currentPrice = data.get(i).getClose();
            double nextPrice = data.get(i + 1).getClose();
            double priceChange = (nextPrice - currentPrice) / currentPrice;

            data.get(i).setTarget(priceChange >= targetThreshold ? 1 : 0);
        }

        // Last data point has no target
        if (!data.isEmpty()) {
            data.get(data.size() - 1).setTarget(null);
        }
    }

    /**
     * Remove incomplete data points (missing indicators)
     */
    public List<StockData> removeIncompleteData(List<StockData> data) {
        List<StockData> cleanData = new ArrayList<>();

        for (StockData stockData : data) {
            if (stockData.hasAllIndicators()) {
                cleanData.add(stockData);
            }
        }

        log.debug("Removed {} incomplete data points, {} remaining",
                data.size() - cleanData.size(), cleanData.size());

        return cleanData;
    }

    /**
     * Calculate quick screening metrics
     */
    public double calculateRSIForLast(List<StockData> data) {
        if (data.isEmpty()) return 50.0;
        StockData last = data.get(data.size() - 1);
        return last.getRsi() != null ? last.getRsi() : 50.0;
    }

    public double calculateVolumeRatio(List<StockData> data) {
        if (data.size() < 21) return 1.0;

        long recentVolume = data.get(data.size() - 1).getVolume();
        double avgVolume = data.subList(data.size() - 21, data.size() - 1).stream()
                .mapToLong(StockData::getVolume)
                .average()
                .orElse(1.0);

        return avgVolume > 0 ? recentVolume / avgVolume : 1.0;
    }

    public double calculateMomentum5d(List<StockData> data) {
        if (data.size() < 6) return 0.0;

        double currentPrice = data.get(data.size() - 1).getClose();
        double price5dAgo = data.get(data.size() - 6).getClose();

        return ((currentPrice - price5dAgo) / price5dAgo) * 100.0;
    }

    public boolean isPriceAboveEMA20(List<StockData> data) {
        if (data.isEmpty()) return false;
        StockData last = data.get(data.size() - 1);
        return last.getEma20() != null && last.getClose() > last.getEma20();
    }
}
