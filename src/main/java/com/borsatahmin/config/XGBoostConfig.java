package com.borsatahmin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * XGBoost model configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "xgboost")
public class XGBoostConfig {

    private NEstimatorsConfig nEstimators = new NEstimatorsConfig();
    private double learningRate = 0.1;
    private int maxDepth = 4;

    @Data
    public static class NEstimatorsConfig {
        private int min = 30;
        private int max = 80;
    }

    public int calculateEstimators(int dataSize) {
        int calculated = dataSize / 5;
        return Math.min(nEstimators.max, Math.max(nEstimators.min, calculated));
    }
}
