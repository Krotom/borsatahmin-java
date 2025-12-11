package com.borsatahmin.util;

import lombok.Data;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for normalizing and denormalizing data
 * Implements Min-Max scaling
 */
@Data
public class DataNormalizer {

    private final Map<Integer, Double> minValues = new HashMap<>();
    private final Map<Integer, Double> maxValues = new HashMap<>();
    private boolean fitted = false;

    /**
     * Fit the normalizer to the data (calculate min and max for each feature)
     */
    public void fit(double[][] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Data cannot be null or empty");
        }

        int numFeatures = data[0].length;

        // Initialize min and max values
        for (int i = 0; i < numFeatures; i++) {
            minValues.put(i, Double.MAX_VALUE);
            maxValues.put(i, Double.MIN_VALUE);
        }

        // Find min and max for each feature
        for (double[] row : data) {
            for (int i = 0; i < numFeatures; i++) {
                double value = row[i];
                minValues.put(i, Math.min(minValues.get(i), value));
                maxValues.put(i, Math.max(maxValues.get(i), value));
            }
        }

        fitted = true;
    }

    /**
     * Transform data using fitted min-max values
     */
    public double[][] transform(double[][] data) {
        if (!fitted) {
            throw new IllegalStateException("Normalizer must be fitted before transform");
        }

        double[][] normalized = new double[data.length][data[0].length];

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                normalized[i][j] = normalize(data[i][j], j);
            }
        }

        return normalized;
    }

    /**
     * Fit and transform in one step
     */
    public double[][] fitTransform(double[][] data) {
        fit(data);
        return transform(data);
    }

    /**
     * Normalize a single value for a specific feature
     */
    public double normalize(double value, int featureIndex) {
        if (!fitted) {
            throw new IllegalStateException("Normalizer must be fitted before normalize");
        }

        double min = minValues.get(featureIndex);
        double max = maxValues.get(featureIndex);

        // Avoid division by zero
        if (max - min < 1e-10) {
            return 0.5; // Return middle value if no variance
        }

        return (value - min) / (max - min);
    }

    /**
     * Denormalize a single value for a specific feature
     */
    public double denormalize(double normalizedValue, int featureIndex) {
        if (!fitted) {
            throw new IllegalStateException("Normalizer must be fitted before denormalize");
        }

        double min = minValues.get(featureIndex);
        double max = maxValues.get(featureIndex);

        return normalizedValue * (max - min) + min;
    }

    /**
     * Transform INDArray (for ND4J/DL4J)
     */
    public INDArray transform(INDArray data) {
        if (!fitted) {
            throw new IllegalStateException("Normalizer must be fitted before transform");
        }

        INDArray normalized = Nd4j.create(data.shape());
        long[] shape = data.shape();

        for (int i = 0; i < shape[0]; i++) {
            for (int j = 0; j < shape[1]; j++) {
                double value = data.getDouble(i, j);
                normalized.putScalar(new int[]{i, j}, normalize(value, j));
            }
        }

        return normalized;
    }

    /**
     * Inverse transform (denormalize) data
     */
    public double[][] inverseTransform(double[][] normalizedData) {
        if (!fitted) {
            throw new IllegalStateException("Normalizer must be fitted before inverse transform");
        }

        double[][] denormalized = new double[normalizedData.length][normalizedData[0].length];

        for (int i = 0; i < normalizedData.length; i++) {
            for (int j = 0; j < normalizedData[i].length; j++) {
                denormalized[i][j] = denormalize(normalizedData[i][j], j);
            }
        }

        return denormalized;
    }

    /**
     * Reset the normalizer
     */
    public void reset() {
        minValues.clear();
        maxValues.clear();
        fitted = false;
    }

    /**
     * Check if normalizer is fitted
     */
    public boolean isFitted() {
        return fitted;
    }
}
