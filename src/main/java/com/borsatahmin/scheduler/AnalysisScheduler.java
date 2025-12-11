package com.borsatahmin.scheduler;

import com.borsatahmin.model.AnalysisReport;
import com.borsatahmin.service.StockAnalyzer;
import com.borsatahmin.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Automated scheduler for periodic stock analysis
 */
@Slf4j
@Component
public class AnalysisScheduler {

    private final StockAnalyzer stockAnalyzer;
    private final boolean schedulerEnabled;
    private final Path reportsDirectory;

    public AnalysisScheduler(StockAnalyzer stockAnalyzer,
                            @Value("${scheduler.enabled:true}") boolean schedulerEnabled) {
        this.stockAnalyzer = stockAnalyzer;
        this.schedulerEnabled = schedulerEnabled;
        this.reportsDirectory = Paths.get("reports");

        try {
            java.nio.file.Files.createDirectories(reportsDirectory);
        } catch (Exception e) {
            log.error("Failed to create reports directory", e);
        }
    }

    /**
     * Scheduled analysis task
     * Default: Run at 9:00 AM on weekdays
     */
    @Scheduled(cron = "${scheduler.cron.expression:0 0 9 * * MON-FRI}")
    public void runScheduledAnalysis() {
        if (!schedulerEnabled) {
            log.debug("Scheduler is disabled");
            return;
        }

        log.info("Starting scheduled stock analysis");

        try {
            List<String> tickers = getDefaultTickers();
            AnalysisReport report = stockAnalyzer.analyzeMultipleTickers(tickers);

            // Save report
            saveReport(report);

            log.info("Scheduled analysis completed successfully");
            log.info("Analyzed: {}, Successful: {}, Time: {}s",
                    report.getStocksAnalyzed(),
                    report.getSuccessfulPredictions(),
                    report.getExecutionTimeSeconds());

        } catch (Exception e) {
            log.error("Scheduled analysis failed", e);
        }
    }

    /**
     * Manual trigger for analysis
     */
    public AnalysisReport runManualAnalysis(List<String> tickers) {
        log.info("Starting manual stock analysis for {} tickers", tickers.size());

        try {
            AnalysisReport report = stockAnalyzer.analyzeMultipleTickers(tickers);
            saveReport(report);
            return report;
        } catch (Exception e) {
            log.error("Manual analysis failed", e);
            throw new RuntimeException("Analysis failed: " + e.getMessage());
        }
    }

    /**
     * Save analysis report to file
     */
    private void saveReport(AnalysisReport report) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "analysis_report_" + timestamp + ".json";
            Path reportPath = reportsDirectory.resolve(filename);

            JsonUtil.writeToFile(report, reportPath);
            log.info("Report saved to: {}", reportPath);
        } catch (Exception e) {
            log.error("Failed to save report", e);
        }
    }

    /**
     * Get default ticker list
     */
    private List<String> getDefaultTickers() {
        return Arrays.asList(
                "THYAO.IS", "AKBNK.IS", "GARAN.IS", "ISCTR.IS", "KCHOL.IS", "SAHOL.IS",
                "TCELL.IS", "TUPRS.IS", "BIMAS.IS", "ASELS.IS", "HALKB.IS", "VAKBN.IS",
                "SISE.IS", "PETKM.IS", "KOZAL.IS", "KOZAA.IS", "EREGL.IS", "ARCLK.IS",
                "TOASO.IS", "PGSUS.IS", "MGROS.IS", "TAVHL.IS", "OYAKC.IS", "DOHOL.IS",
                "YKBNK.IS", "TTKOM.IS", "OTKAR.IS", "FROTO.IS", "SOKM.IS", "ULKER.IS"
        );
    }
}
