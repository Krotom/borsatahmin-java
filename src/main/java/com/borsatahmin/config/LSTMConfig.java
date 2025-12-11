package com.borsatahmin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * LSTM model configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "lstm")
public class LSTMConfig {

    private SequenceConfig sequence = new SequenceConfig();
    private UnitsConfig units = new UnitsConfig();
    private DropoutConfig dropout = new DropoutConfig();
    private EpochsConfig epochs = new EpochsConfig();
    private BatchConfig batch = new BatchConfig();

    @Data
    public static class SequenceConfig {
        private int length = 20;
    }

    @Data
    public static class UnitsConfig {
        private int layer1 = 32;
        private int layer2 = 32;
    }

    @Data
    public static class DropoutConfig {
        private double rate = 0.3;
    }

    @Data
    public static class EpochsConfig {
        private int min = 5;
        private int max = 15;
    }

    @Data
    public static class BatchConfig {
        private int size = 16;
    }
}
