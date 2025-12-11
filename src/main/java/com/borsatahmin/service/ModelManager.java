package com.borsatahmin.service;

import com.borsatahmin.ml.LSTMModel;
import com.borsatahmin.ml.XGBoostModel;
import com.borsatahmin.util.DataNormalizer;
import com.borsatahmin.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import ml.dmlc.xgboost4j.java.XGBoostError;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Service for managing model persistence and lifecycle
 */
@Slf4j
@Service
public class ModelManager {

    private final Path modelDirectory;

    public ModelManager() {
        this.modelDirectory = Paths.get("models");
        try {
            Files.createDirectories(modelDirectory);
        } catch (IOException e) {
            log.error("Failed to create model directory", e);
        }
    }

    /**
     * Save LSTM model for a ticker
     */
    public boolean saveLSTMModel(String ticker, LSTMModel model) {
        try {
            File modelFile = getModelFile(ticker, "lstm");
            model.save(modelFile);
            log.info("Saved LSTM model for {}", ticker);
            return true;
        } catch (IOException e) {
            log.error("Failed to save LSTM model for {}: {}", ticker, e.getMessage());
            return false;
        }
    }

    /**
     * Load LSTM model for a ticker
     */
    public boolean loadLSTMModel(String ticker, LSTMModel model) {
        try {
            File modelFile = getModelFile(ticker, "lstm");
            if (!modelFile.exists()) {
                log.debug("No saved LSTM model found for {}", ticker);
                return false;
            }

            model.load(modelFile);
            log.info("Loaded LSTM model for {}", ticker);
            return true;
        } catch (IOException e) {
            log.error("Failed to load LSTM model for {}: {}", ticker, e.getMessage());
            return false;
        }
    }

    /**
     * Save XGBoost model for a ticker
     */
    public boolean saveXGBoostModel(String ticker, XGBoostModel model) {
        try {
            File modelFile = getModelFile(ticker, "xgboost");
            model.save(modelFile);
            log.info("Saved XGBoost model for {}", ticker);
            return true;
        } catch (XGBoostError | IOException e) {
            log.error("Failed to save XGBoost model for {}: {}", ticker, e.getMessage());
            return false;
        }
    }

    /**
     * Load XGBoost model for a ticker
     */
    public boolean loadXGBoostModel(String ticker, XGBoostModel model) {
        try {
            File modelFile = getModelFile(ticker, "xgboost");
            if (!modelFile.exists()) {
                log.debug("No saved XGBoost model found for {}", ticker);
                return false;
            }

            model.load(modelFile);
            log.info("Loaded XGBoost model for {}", ticker);
            return true;
        } catch (XGBoostError e) {
            log.error("Failed to load XGBoost model for {}: {}", ticker, e.getMessage());
            return false;
        }
    }

    /**
     * Save data normalizer for a ticker
     */
    public boolean saveNormalizer(String ticker, DataNormalizer normalizer) {
        try {
            File normalizerFile = getModelFile(ticker, "normalizer.json");
            JsonUtil.writeToFile(normalizer, normalizerFile);
            log.info("Saved normalizer for {}", ticker);
            return true;
        } catch (Exception e) {
            log.error("Failed to save normalizer for {}: {}", ticker, e.getMessage());
            return false;
        }
    }

    /**
     * Load data normalizer for a ticker
     */
    public DataNormalizer loadNormalizer(String ticker) {
        try {
            File normalizerFile = getModelFile(ticker, "normalizer.json");
            if (!normalizerFile.exists()) {
                log.debug("No saved normalizer found for {}", ticker);
                return null;
            }

            DataNormalizer normalizer = JsonUtil.readFromFile(normalizerFile, DataNormalizer.class);
            log.info("Loaded normalizer for {}", ticker);
            return normalizer;
        } catch (Exception e) {
            log.error("Failed to load normalizer for {}: {}", ticker, e.getMessage());
            return null;
        }
    }

    /**
     * Check if models exist for a ticker
     */
    public boolean hasModels(String ticker) {
        File lstmFile = getModelFile(ticker, "lstm");
        File xgboostFile = getModelFile(ticker, "xgboost");
        return lstmFile.exists() && xgboostFile.exists();
    }

    /**
     * Delete models for a ticker
     */
    public boolean deleteModels(String ticker) {
        try {
            File lstmFile = getModelFile(ticker, "lstm");
            File xgboostFile = getModelFile(ticker, "xgboost");
            File normalizerFile = getModelFile(ticker, "normalizer.json");

            boolean deleted = true;
            if (lstmFile.exists()) {
                deleted &= lstmFile.delete();
            }
            if (xgboostFile.exists()) {
                deleted &= xgboostFile.delete();
            }
            if (normalizerFile.exists()) {
                deleted &= normalizerFile.delete();
            }

            if (deleted) {
                log.info("Deleted models for {}", ticker);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Failed to delete models for {}: {}", ticker, e.getMessage());
            return false;
        }
    }

    /**
     * Get model file path
     */
    private File getModelFile(String ticker, String suffix) {
        String cleanTicker = ticker.replace(".IS", "");
        String filename = cleanTicker + "_" + suffix;
        return modelDirectory.resolve(filename).toFile();
    }

    /**
     * Get model directory path
     */
    public Path getModelDirectory() {
        return modelDirectory;
    }

    /**
     * List all saved models
     */
    public String[] listSavedModels() {
        File dir = modelDirectory.toFile();
        if (!dir.exists() || !dir.isDirectory()) {
            return new String[0];
        }

        return dir.list((d, name) -> name.endsWith("_lstm") || name.endsWith("_xgboost"));
    }

    /**
     * Get model age in hours
     */
    public long getModelAgeHours(String ticker) {
        File modelFile = getModelFile(ticker, "lstm");
        if (!modelFile.exists()) {
            return Long.MAX_VALUE;
        }

        long ageMs = System.currentTimeMillis() - modelFile.lastModified();
        return ageMs / (1000 * 60 * 60);
    }

    /**
     * Check if model is stale (older than specified hours)
     */
    public boolean isModelStale(String ticker, int maxAgeHours) {
        return getModelAgeHours(ticker) > maxAgeHours;
    }
}
