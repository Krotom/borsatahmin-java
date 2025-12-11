package com.borsatahmin.service;

import com.borsatahmin.config.LSTMConfig;
import com.borsatahmin.model.LSTMSequence;
import com.borsatahmin.model.StockData;
import com.borsatahmin.util.DataNormalizer;
import lombok.extern.slf4j.Slf4j;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for building sequences for LSTM training and prediction
 */
@Slf4j
@Service
public class SequenceBuilder {

    private final LSTMConfig lstmConfig;

    public SequenceBuilder(LSTMConfig lstmConfig) {
        this.lstmConfig = lstmConfig;
    }

    /**
     * Build LSTM sequences from stock data
     */
    public LSTMSequence buildSequences(List<StockData> data, DataNormalizer normalizer) {
        int sequenceLength = lstmConfig.getSequence().getLength();

        if (data.size() < sequenceLength + 1) {
            log.warn("Not enough data to build sequences. Need at least {}, got {}",
                    sequenceLength + 1, data.size());
            return null;
        }

        // Extract close and volume data
        double[][] rawData = new double[data.size()][2];
        for (int i = 0; i < data.size(); i++) {
            rawData[i][0] = data.get(i).getClose();
            rawData[i][1] = data.get(i).getVolume();
        }

        // Normalize data
        double[][] normalizedData = normalizer.fitTransform(rawData);

        // Build sequences
        List<double[][]> sequences = new ArrayList<>();
        List<Double> labels = new ArrayList<>();

        for (int i = 0; i < normalizedData.length - sequenceLength; i++) {
            double[][] sequence = new double[sequenceLength][2];
            for (int j = 0; j < sequenceLength; j++) {
                sequence[j] = normalizedData[i + j];
            }
            sequences.add(sequence);

            // Get target label
            Integer target = data.get(i + sequenceLength).getTarget();
            labels.add(target != null ? target.doubleValue() : 0.0);
        }

        // Convert to INDArray
        INDArray features = createFeaturesArray(sequences);
        INDArray labelsArray = Nd4j.create(labels.stream().mapToDouble(Double::doubleValue).toArray(),
                new int[]{labels.size(), 1});

        return LSTMSequence.builder()
                .features(features)
                .labels(labelsArray)
                .sequenceLength(sequenceLength)
                .numFeatures(2)
                .numSamples(sequences.size())
                .build();
    }

    /**
     * Build a single sequence for prediction
     */
    public INDArray buildPredictionSequence(List<StockData> data, DataNormalizer normalizer) {
        int sequenceLength = lstmConfig.getSequence().getLength();

        if (data.size() < sequenceLength) {
            log.warn("Not enough data for prediction sequence. Need {}, got {}",
                    sequenceLength, data.size());
            return null;
        }

        // Get last sequenceLength data points
        List<StockData> lastData = data.subList(data.size() - sequenceLength, data.size());

        // Extract close and volume
        double[][] rawData = new double[sequenceLength][2];
        for (int i = 0; i < sequenceLength; i++) {
            rawData[i][0] = lastData.get(i).getClose();
            rawData[i][1] = lastData.get(i).getVolume();
        }

        // Normalize
        double[][] normalizedData = normalizer.transform(rawData);

        // Convert to INDArray with shape [1, sequenceLength, 2]
        INDArray sequence = Nd4j.create(1, sequenceLength, 2);
        for (int i = 0; i < sequenceLength; i++) {
            sequence.putScalar(new int[]{0, i, 0}, normalizedData[i][0]);
            sequence.putScalar(new int[]{0, i, 1}, normalizedData[i][1]);
        }

        return sequence;
    }

    /**
     * Split sequences into train and test sets
     */
    public LSTMSequence[] splitTrainTest(LSTMSequence sequences, double trainRatio) {
        int totalSamples = sequences.getNumSamples();
        int trainSize = (int) (totalSamples * trainRatio);

        INDArray trainFeatures = sequences.getFeatures().get(
                Nd4j.interval(0, trainSize),
                Nd4j.interval(0, sequences.getSequenceLength()),
                Nd4j.interval(0, sequences.getNumFeatures())
        );

        INDArray testFeatures = sequences.getFeatures().get(
                Nd4j.interval(trainSize, totalSamples),
                Nd4j.interval(0, sequences.getSequenceLength()),
                Nd4j.interval(0, sequences.getNumFeatures())
        );

        INDArray trainLabels = sequences.getLabels().get(
                Nd4j.interval(0, trainSize),
                Nd4j.interval(0, 1)
        );

        INDArray testLabels = sequences.getLabels().get(
                Nd4j.interval(trainSize, totalSamples),
                Nd4j.interval(0, 1)
        );

        LSTMSequence trainSeq = LSTMSequence.builder()
                .features(trainFeatures)
                .labels(trainLabels)
                .sequenceLength(sequences.getSequenceLength())
                .numFeatures(sequences.getNumFeatures())
                .numSamples(trainSize)
                .build();

        LSTMSequence testSeq = LSTMSequence.builder()
                .features(testFeatures)
                .labels(testLabels)
                .sequenceLength(sequences.getSequenceLength())
                .numFeatures(sequences.getNumFeatures())
                .numSamples(totalSamples - trainSize)
                .build();

        return new LSTMSequence[]{trainSeq, testSeq};
    }

    /**
     * Create features array from sequences
     */
    private INDArray createFeaturesArray(List<double[][]> sequences) {
        int numSamples = sequences.size();
        int sequenceLength = sequences.get(0).length;
        int numFeatures = sequences.get(0)[0].length;

        INDArray features = Nd4j.create(numSamples, sequenceLength, numFeatures);

        for (int i = 0; i < numSamples; i++) {
            for (int j = 0; j < sequenceLength; j++) {
                for (int k = 0; k < numFeatures; k++) {
                    features.putScalar(new int[]{i, j, k}, sequences.get(i)[j][k]);
                }
            }
        }

        return features;
    }

    /**
     * Count positive examples in labels
     */
    public int countPositiveExamples(LSTMSequence sequences) {
        int count = 0;
        for (int i = 0; i < sequences.getNumSamples(); i++) {
            if (sequences.getLabel(i) > 0.5) {
                count++;
            }
        }
        return count;
    }

    /**
     * Calculate adaptive epochs based on data size
     */
    public int calculateAdaptiveEpochs(int dataSize) {
        int calculated = dataSize / 10;
        int min = lstmConfig.getEpochs().getMin();
        int max = lstmConfig.getEpochs().getMax();
        return Math.min(max, Math.max(min, calculated));
    }
}
