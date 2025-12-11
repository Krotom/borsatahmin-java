package com.borsatahmin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Stock screening configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "screening")
public class ScreeningConfig {

    private String period = "3mo";
    private int minScore = 2;
    private int maxCandidates = 10;
    private RsiConfig rsi = new RsiConfig();
    private VolumeConfig volume = new VolumeConfig();

    @Data
    public static class RsiConfig {
        private double min = 30.0;
        private double max = 70.0;
    }

    @Data
    public static class VolumeConfig {
        private double ratioThreshold = 1.2;
    }
}
