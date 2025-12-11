package com.borsatahmin.api;

import com.borsatahmin.config.AppConfig;
import com.borsatahmin.config.LSTMConfig;
import com.borsatahmin.config.XGBoostConfig;
import com.borsatahmin.service.DataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API controller for configuration management
 */
@Slf4j
@RestController
@RequestMapping("/config")
public class ConfigController {

    private final AppConfig appConfig;
    private final LSTMConfig lstmConfig;
    private final XGBoostConfig xgBoostConfig;
    private final DataService dataService;

    public ConfigController(AppConfig appConfig,
                           LSTMConfig lstmConfig,
                           XGBoostConfig xgBoostConfig,
                           DataService dataService) {
        this.appConfig = appConfig;
        this.lstmConfig = lstmConfig;
        this.xgBoostConfig = xgBoostConfig;
        this.dataService = dataService;
    }

    /**
     * Get current configuration
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("targetPercent", appConfig.getTarget().getPercent());
        config.put("targetValue", appConfig.getTarget().getTargetValue());
        config.put("maxWorkers", appConfig.getMaxWorkers());
        config.put("cacheMaxAgeHours", appConfig.getCache().getMaxAgeHours());
        config.put("lstmSequenceLength", lstmConfig.getSequence().getLength());
        config.put("lstmUnitsLayer1", lstmConfig.getUnits().getLayer1());
        config.put("lstmUnitsLayer2", lstmConfig.getUnits().getLayer2());
        config.put("xgboostMaxDepth", xgBoostConfig.getMaxDepth());
        config.put("xgboostLearningRate", xgBoostConfig.getLearningRate());

        return ResponseEntity.ok(config);
    }

    /**
     * Clear data cache
     */
    @PostMapping("/cache/clear")
    public ResponseEntity<String> clearCache() {
        log.info("API request: Clear cache");
        dataService.clearCache();
        return ResponseEntity.ok("Cache cleared successfully");
    }

    /**
     * Clear cache for specific ticker
     */
    @PostMapping("/cache/clear/{ticker}")
    public ResponseEntity<String> clearCacheTicker(@PathVariable String ticker) {
        log.info("API request: Clear cache for {}", ticker);
        dataService.clearCache(ticker);
        return ResponseEntity.ok("Cache cleared for " + ticker);
    }
}
