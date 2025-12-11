package com.borsatahmin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.nd4j.linalg.api.ndarray.INDArray;

/**
 * Represents a sequence for LSTM training/prediction
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LSTMSequence {

    private INDArray features;
    private INDArray labels;
    private int sequenceLength;
    private int numFeatures;
    private int numSamples;

    /**
     * Get a single sequence by index
     */
    public INDArray getSequence(int index) {
        if (features == null) {
            throw new IllegalStateException("Features not initialized");
        }
        return features.getRow(index);
    }

    /**
     * Get a single label by index
     */
    public double getLabel(int index) {
        if (labels == null) {
            throw new IllegalStateException("Labels not initialized");
        }
        return labels.getDouble(index);
    }
}
