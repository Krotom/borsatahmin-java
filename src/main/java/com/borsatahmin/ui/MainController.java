package com.borsatahmin.ui;

import com.borsatahmin.model.AnalysisReport;
import com.borsatahmin.model.PredictionResult;
import com.borsatahmin.scheduler.AnalysisScheduler;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * JavaFX Main Controller
 */
@Slf4j
@Component
public class MainController {

    @FXML private TextField tickerInput;
    @FXML private TextArea logArea;
    @FXML private Button analyzeButton;
    @FXML private Button analyzeBISTButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private TableView<PredictionResult> resultsTable;
    @FXML private TableColumn<PredictionResult, String> tickerColumn;
    @FXML private TableColumn<PredictionResult, String> timestampColumn;
    @FXML private TableColumn<PredictionResult, Double> priceColumn;
    @FXML private TableColumn<PredictionResult, Double> lstmColumn;
    @FXML private TableColumn<PredictionResult, Double> xgboostColumn;
    @FXML private TableColumn<PredictionResult, Double> ensembleColumn;
    @FXML private TableColumn<PredictionResult, String> confidenceColumn;

    private final AnalysisScheduler analysisScheduler;
    private final ObservableList<PredictionResult> results = FXCollections.observableArrayList();

    public MainController(AnalysisScheduler analysisScheduler) {
        this.analysisScheduler = analysisScheduler;
    }

    @FXML
    public void initialize() {
        setupTable();
        log("Application initialized");
        updateStatus("Ready");
    }

    private void setupTable() {
        tickerColumn.setCellValueFactory(new PropertyValueFactory<>("ticker"));
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("currentPrice"));
        lstmColumn.setCellValueFactory(new PropertyValueFactory<>("lstmProbability"));
        xgboostColumn.setCellValueFactory(new PropertyValueFactory<>("xgboostProbability"));
        ensembleColumn.setCellValueFactory(new PropertyValueFactory<>("ensembleProbability"));
        confidenceColumn.setCellValueFactory(new PropertyValueFactory<>("confidenceLevel"));

        // Format timestamp
        timestampColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    PredictionResult result = getTableRow().getItem();
                    setText(result.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                }
            }
        });

        // Format percentages
        formatPercentageColumn(lstmColumn);
        formatPercentageColumn(xgboostColumn);
        formatPercentageColumn(ensembleColumn);

        // Format price
        priceColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f TL", item));
                }
            }
        });

        resultsTable.setItems(results);
    }

    private void formatPercentageColumn(TableColumn<PredictionResult, Double> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f%%", item * 100));
                }
            }
        });
    }

    @FXML
    private void handleAnalyze() {
        String input = tickerInput.getText().trim();
        if (input.isEmpty()) {
            showAlert("Please enter ticker symbols");
            return;
        }

        List<String> tickers = Arrays.stream(input.split("[,\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(t -> t.endsWith(".IS") ? t : t + ".IS")
                .toList();

        runAnalysis(tickers);
    }

    @FXML
    private void handleAnalyzeBIST() {
        List<String> tickers = getDefaultBISTTickers();
        runAnalysis(tickers);
    }

    @FXML
    private void handleClearResults() {
        results.clear();
        logArea.clear();
        log("Results cleared");
    }

    private void runAnalysis(List<String> tickers) {
        analyzeButton.setDisable(true);
        analyzeBISTButton.setDisable(true);
        progressBar.setProgress(-1); // Indeterminate
        updateStatus("Analyzing...");
        log("Starting analysis for " + tickers.size() + " tickers");

        CompletableFuture.runAsync(() -> {
            try {
                AnalysisReport report = analysisScheduler.runManualAnalysis(tickers);

                Platform.runLater(() -> {
                    results.clear();
                    if (report.getPredictionResults() != null) {
                        results.addAll(report.getPredictionResults());
                    }

                    log("Analysis completed!");
                    log("Scanned: " + report.getTotalStocksScanned());
                    log("Analyzed: " + report.getStocksAnalyzed());
                    log("Successful: " + report.getSuccessfulPredictions());
                    log("Time: " + String.format("%.1f", report.getExecutionTimeSeconds()) + "s");

                    updateStatus("Completed - " + report.getSuccessfulPredictions() + " predictions");
                    progressBar.setProgress(1.0);
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    log("Error: " + e.getMessage());
                    showAlert("Analysis failed: " + e.getMessage());
                    updateStatus("Error");
                    progressBar.setProgress(0);
                });
            } finally {
                Platform.runLater(() -> {
                    analyzeButton.setDisable(false);
                    analyzeBISTButton.setDisable(false);
                });
            }
        });
    }

    private void log(String message) {
        Platform.runLater(() -> {
            logArea.appendText(message + "\n");
        });
    }

    private void updateStatus(String status) {
        Platform.runLater(() -> statusLabel.setText("Status: " + status));
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private List<String> getDefaultBISTTickers() {
        return Arrays.asList(
                "THYAO.IS", "AKBNK.IS", "GARAN.IS", "ISCTR.IS", "KCHOL.IS", "SAHOL.IS",
                "TCELL.IS", "TUPRS.IS", "BIMAS.IS", "ASELS.IS", "HALKB.IS", "VAKBN.IS",
                "SISE.IS", "PETKM.IS", "KOZAL.IS", "KOZAA.IS", "EREGL.IS", "ARCLK.IS",
                "TOASO.IS", "PGSUS.IS", "MGROS.IS", "TAVHL.IS", "OYAKC.IS", "DOHOL.IS"
        );
    }
}
