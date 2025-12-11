package com.borsatahmin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Feature engineering configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "features")
public class FeatureConfig {

    private RsiConfig rsi = new RsiConfig();
    private EmaConfig ema = new EmaConfig();
    private BollingerConfig bollinger = new BollingerConfig();

    @Data
    public static class RsiConfig {
        private int window = 14;
    }

    @Data
    public static class EmaConfig {
        private int shortWindow = 20;
        private int longWindow = 50;
    }

    @Data
    public static class BollingerConfig {
        private int window = 20;
        private int std = 2;
    }
}
