package com.borsatahmin.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a complete analysis report
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisReport {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private int totalStocksScanned;
    private int stocksAnalyzed;
    private int successfulPredictions;

    private List<ScreeningResult> screeningResults;
    private List<PredictionResult> predictionResults;

    private long executionTimeMs;
    private String status;
    private String errorMessage;

    /**
     * Get success rate
     */
    public double getSuccessRate() {
        if (stocksAnalyzed == 0) return 0.0;
        return (double) successfulPredictions / stocksAnalyzed * 100.0;
    }

    /**
     * Get execution time in seconds
     */
    public double getExecutionTimeSeconds() {
        return executionTimeMs / 1000.0;
    }
}
