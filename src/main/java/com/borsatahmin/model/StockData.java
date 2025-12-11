package com.borsatahmin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Represents a single day's stock data with technical indicators
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockData {

    private LocalDate date;
    private String ticker;

    // OHLCV data
    private double open;
    private double high;
    private double low;
    private double close;
    private long volume;

    // Technical indicators
    private Double rsi;
    private Double ema20;
    private Double ema50;
    private Double macd;
    private Double bollingerHigh;
    private Double bollingerLow;

    // Target variable (for training)
    private Integer target;

    /**
     * Check if all required technical indicators are present
     */
    public boolean hasAllIndicators() {
        return rsi != null && ema20 != null && ema50 != null &&
               macd != null && bollingerHigh != null && bollingerLow != null;
    }

    /**
     * Get feature array for XGBoost
     */
    public double[] getFeatureArray() {
        return new double[]{
            rsi != null ? rsi : 0.0,
            ema20 != null ? ema20 : 0.0,
            ema50 != null ? ema50 : 0.0,
            macd != null ? macd : 0.0,
            bollingerHigh != null ? bollingerHigh : 0.0,
            bollingerLow != null ? bollingerLow : 0.0,
            volume
        };
    }
}
