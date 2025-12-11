package com.borsatahmin.ml;

import com.borsatahmin.config.LSTMConfig;
import com.borsatahmin.model.LSTMSequence;
import lombok.extern.slf4j.Slf4j;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.LSTM;
import org.deeplearning4j.nn.conf.layers.RnnOutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

/**
 * LSTM model for time-series stock prediction
 */
@Slf4j
@Component
public class LSTMModel {

    private final LSTMConfig lstmConfig;
    private MultiLayerNetwork model;

    public LSTMModel(LSTMConfig lstmConfig) {
        this.lstmConfig = lstmConfig;
    }

    public LSTMConfig getLstmConfig() {
        return lstmConfig;
    }

    /**
     * Build LSTM model architecture
     */
    public void buildModel(int sequenceLength, int numFeatures) {
        log.info("Building LSTM model with sequence length: {}, features: {}", sequenceLength, numFeatures);

        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
                .seed(42)
                .weightInit(WeightInit.XAVIER)
                .updater(new Adam(0.001))
                .list()
                .layer(0, new LSTM.Builder()
                        .nIn(numFeatures)
                        .nOut(lstmConfig.getUnits().getLayer1())
                        .activation(Activation.TANH)
                        .dropOut(lstmConfig.getDropout().getRate())
                        .build())
                .layer(1, new LSTM.Builder()
                        .nIn(lstmConfig.getUnits().getLayer1())
                        .nOut(lstmConfig.getUnits().getLayer2())
                        .activation(Activation.TANH)
                        .dropOut(lstmConfig.getDropout().getRate())
                        .build())
                .layer(2, new RnnOutputLayer.Builder(LossFunctions.LossFunction.XENT)
                        .nIn(lstmConfig.getUnits().getLayer2())
                        .nOut(1)
                        .activation(Activation.SIGMOID)
                        .build())
                .build();

        model = new MultiLayerNetwork(conf);
        model.init();

        log.info("LSTM model built successfully");
    }

    /**
     * Train the LSTM model
     */
    public void train(LSTMSequence trainData, int epochs) {
        if (model == null) {
            throw new IllegalStateException("Model must be built before training");
        }

        log.info("Training LSTM model for {} epochs", epochs);

        INDArray features = trainData.getFeatures();
        INDArray labels = trainData.getLabels();

        // Reshape labels for RNN output
        INDArray reshapedLabels = labels.reshape(labels.size(0), 1, 1);

        for (int i = 0; i < epochs; i++) {
            model.fit(features, reshapedLabels);

            if ((i + 1) % 5 == 0) {
                double score = model.score();
                log.debug("Epoch {}/{}, Score: {}", i + 1, epochs, score);
            }
        }

        log.info("LSTM training completed");
    }

    /**
     * Make prediction
     */
    public double predict(INDArray input) {
        if (model == null) {
            throw new IllegalStateException("Model must be built and trained before prediction");
        }

        INDArray output = model.output(input);

        // Get the last time step output
        int lastTimeStep = (int) output.size(1) - 1;
        double prediction = output.getDouble(0, lastTimeStep, 0);

        return prediction;
    }

    /**
     * Evaluate model on test data
     */
    public double evaluate(LSTMSequence testData) {
        if (model == null) {
            throw new IllegalStateException("Model must be built and trained before evaluation");
        }

        INDArray features = testData.getFeatures();
        INDArray labels = testData.getLabels();

        int correct = 0;
        int total = testData.getNumSamples();

        for (int i = 0; i < total; i++) {
            INDArray sample = features.getRow(i).reshape(1, testData.getSequenceLength(), testData.getNumFeatures());
            double prediction = predict(sample);
            double actual = labels.getDouble(i);

            if ((prediction >= 0.5 && actual >= 0.5) || (prediction < 0.5 && actual < 0.5)) {
                correct++;
            }
        }

        double accuracy = (double) correct / total;
        log.info("LSTM model accuracy: {:.2f}%", accuracy * 100);

        return accuracy;
    }

    /**
     * Save model to file
     */
    public void save(File file) throws IOException {
        if (model == null) {
            throw new IllegalStateException("Model must be built before saving");
        }

        // Create parent directories if needed
        file.getParentFile().mkdirs();

        model.save(file);
        log.info("LSTM model saved to: {}", file.getAbsolutePath());
    }

    /**
     * Load model from file
     */
    public void load(File file) throws IOException {
        if (!file.exists()) {
            throw new IOException("Model file does not exist: " + file.getAbsolutePath());
        }

        model = MultiLayerNetwork.load(file, true);
        log.info("LSTM model loaded from: {}", file.getAbsolutePath());
    }

    /**
     * Check if model is trained
     */
    public boolean isTrained() {
        return model != null;
    }

    /**
     * Get model summary
     */
    public String getSummary() {
        if (model == null) {
            return "Model not initialized";
        }
        return model.summary();
    }

    /**
     * Reset model
     */
    public void reset() {
        if (model != null) {
            model.clear();
            model = null;
        }
        log.info("LSTM model reset");
    }
}
