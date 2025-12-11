package com.borsatahmin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Main application configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "stock.analysis")
public class AppConfig {

    private TargetConfig target = new TargetConfig();
    private CacheConfig cache = new CacheConfig();
    private int maxWorkers = 8;

    @Data
    public static class TargetConfig {
        private int percent = 0;

        public double getTargetValue() {
            return switch (percent) {
                case 2 -> 0.149;
                case 1 -> 0.099;
                case -1 -> 0.029;
                default -> 0.049;
            };
        }
    }

    @Data
    public static class CacheConfig {
        private int maxAgeHours = 1;
    }
}
