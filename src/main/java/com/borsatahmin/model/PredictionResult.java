package com.borsatahmin.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Represents the prediction result for a stock
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResult {

    private String ticker;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private double currentPrice;
    private double lstmProbability;
    private double xgboostProbability;
    private double ensembleProbability;

    // Screening metrics
    private Integer screeningScore;
    private Double volumeRatio;
    private Double momentum5d;
    private Double rsi;
    private Boolean aboveEma;

    /**
     * Get the final probability (ensemble)
     */
    public double getFinalProbability() {
        return ensembleProbability;
    }

    /**
     * Get prediction confidence level
     */
    public String getConfidenceLevel() {
        if (ensembleProbability >= 0.30) {
            return "HIGH";
        } else if (ensembleProbability >= 0.10) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    /**
     * Get emoji representation
     */
    public String getEmoji() {
        if (ensembleProbability >= 0.30) {
            return "🚀";
        } else if (ensembleProbability >= 0.10) {
            return "📈";
        } else {
            return "📉";
        }
    }
}
