package com.borsatahmin.ml;

import com.borsatahmin.config.XGBoostConfig;
import com.borsatahmin.model.StockData;
import lombok.extern.slf4j.Slf4j;
import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;
import ml.dmlc.xgboost4j.java.XGBoostError;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * XGBoost classifier for stock prediction
 */
@Slf4j
@Component
public class XGBoostModel {

    private final XGBoostConfig xgBoostConfig;
    private Booster booster;

    public XGBoostModel(XGBoostConfig xgBoostConfig) {
        this.xgBoostConfig = xgBoostConfig;
    }

    public XGBoostConfig getXgBoostConfig() {
        return xgBoostConfig;
    }

    /**
     * Train XGBoost model
     */
    public void train(List<StockData> trainData, List<StockData> testData) throws XGBoostError {
        log.info("Training XGBoost model with {} samples", trainData.size());

        // Prepare training data
        DMatrix trainMatrix = createDMatrix(trainData);
        DMatrix testMatrix = testData != null && !testData.isEmpty() ? createDMatrix(testData) : null;

        // Set parameters
        Map<String, Object> params = new HashMap<>();
        params.put("objective", "binary:logistic");
        params.put("eval_metric", "logloss");
        params.put("max_depth", xgBoostConfig.getMaxDepth());
        params.put("eta", xgBoostConfig.getLearningRate());
        params.put("seed", 42);
        params.put("nthread", 1);
        params.put("verbosity", 0);

        // Calculate number of estimators
        int nEstimators = xgBoostConfig.calculateEstimators(trainData.size());
        log.debug("Using {} estimators for XGBoost", nEstimators);

        // Set up watches
        Map<String, DMatrix> watches = new HashMap<>();
        watches.put("train", trainMatrix);
        if (testMatrix != null) {
            watches.put("test", testMatrix);
        }

        // Train model
        booster = XGBoost.train(trainMatrix, params, nEstimators, watches, null, null);

        log.info("XGBoost training completed");

        // Clean up
        trainMatrix.dispose();
        if (testMatrix != null) {
            testMatrix.dispose();
        }
    }

    /**
     * Make prediction
     */
    public double predict(StockData data) throws XGBoostError {
        if (booster == null) {
            throw new IllegalStateException("Model must be trained before prediction");
        }

        // Create feature array
        float[] features = new float[7];
        double[] featureArray = data.getFeatureArray();
        for (int i = 0; i < featureArray.length; i++) {
            features[i] = (float) featureArray[i];
        }

        // Create DMatrix for single prediction
        DMatrix dMatrix = new DMatrix(features, 1, 7);

        // Predict
        float[][] predictions = booster.predict(dMatrix);
        double probability = predictions[0][0];

        // Clean up
        dMatrix.dispose();

        return probability;
    }

    /**
     * Make predictions for multiple samples
     */
    public double[] predict(List<StockData> data) throws XGBoostError {
        if (booster == null) {
            throw new IllegalStateException("Model must be trained before prediction");
        }

        DMatrix dMatrix = createDMatrix(data);
        float[][] predictions = booster.predict(dMatrix);

        double[] results = new double[predictions.length];
        for (int i = 0; i < predictions.length; i++) {
            results[i] = predictions[i][0];
        }

        dMatrix.dispose();
        return results;
    }

    /**
     * Evaluate model accuracy
     */
    public double evaluate(List<StockData> testData) throws XGBoostError {
        if (booster == null) {
            throw new IllegalStateException("Model must be trained before evaluation");
        }

        double[] predictions = predict(testData);
        int correct = 0;

        for (int i = 0; i < testData.size(); i++) {
            double predicted = predictions[i] >= 0.5 ? 1.0 : 0.0;
            double actual = testData.get(i).getTarget() != null ? testData.get(i).getTarget() : 0.0;

            if (predicted == actual) {
                correct++;
            }
        }

        double accuracy = (double) correct / testData.size();
        log.info("XGBoost model accuracy: {:.2f}%", accuracy * 100);

        return accuracy;
    }

    /**
     * Create DMatrix from stock data
     */
    private DMatrix createDMatrix(List<StockData> data) throws XGBoostError {
        int numSamples = data.size();
        int numFeatures = 7;

        float[] features = new float[numSamples * numFeatures];
        float[] labels = new float[numSamples];

        for (int i = 0; i < numSamples; i++) {
            double[] featureArray = data.get(i).getFeatureArray();
            for (int j = 0; j < numFeatures; j++) {
                features[i * numFeatures + j] = (float) featureArray[j];
            }
            labels[i] = data.get(i).getTarget() != null ? data.get(i).getTarget() : 0.0f;
        }

        DMatrix dMatrix = new DMatrix(features, numSamples, numFeatures);
        dMatrix.setLabel(labels);

        return dMatrix;
    }

    /**
     * Save model to file
     */
    public void save(File file) throws XGBoostError, IOException {
        if (booster == null) {
            throw new IllegalStateException("Model must be trained before saving");
        }

        // Create parent directories if needed
        file.getParentFile().mkdirs();

        booster.saveModel(file.getAbsolutePath());
        log.info("XGBoost model saved to: {}", file.getAbsolutePath());
    }

    /**
     * Load model from file
     */
    public void load(File file) throws XGBoostError, IOException {
        if (!file.exists()) {
            throw new IOException("Model file does not exist: " + file.getAbsolutePath());
        }

        booster = XGBoost.loadModel(file.getAbsolutePath());
        log.info("XGBoost model loaded from: {}", file.getAbsolutePath());
    }

    /**
     * Check if model is trained
     */
    public boolean isTrained() {
        return booster != null;
    }

    /**
     * Get feature importance
     */
    public Map<String, Integer> getFeatureImportance() throws XGBoostError {
        if (booster == null) {
            throw new IllegalStateException("Model must be trained before getting feature importance");
        }

        return booster.getFeatureScore(null);
    }

    /**
     * Reset model
     */
    public void reset() {
        if (booster != null) {
            booster = null;
        }
        log.info("XGBoost model reset");
    }
}
