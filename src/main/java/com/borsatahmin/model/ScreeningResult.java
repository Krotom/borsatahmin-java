package com.borsatahmin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents the quick screening result for a stock
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreeningResult {

    private String ticker;
    private int score;
    private double rsi;
    private double currentPrice;
    private double volumeRatio;
    private double momentum5d;
    private boolean aboveEma;

    /**
     * Check if this stock passes the screening threshold
     */
    public boolean passesThreshold(int minScore) {
        return score >= minScore;
    }

    /**
     * Get status emoji
     */
    public String getStatusEmoji() {
        return score >= 3 ? "🎯" : "📊";
    }
}
