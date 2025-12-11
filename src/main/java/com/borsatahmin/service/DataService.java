package com.borsatahmin.service;

import com.borsatahmin.config.AppConfig;
import com.borsatahmin.model.StockData;
import com.borsatahmin.util.JsonUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import yahoofinance.Stock;
import yahoofinance.YahooFinance;
import yahoofinance.histquotes.HistoricalQuote;
import yahoofinance.histquotes.Interval;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service for fetching and caching stock data
 */
@Slf4j
@Service
public class DataService {

    private final AppConfig appConfig;
    private final Path cacheDirectory;

    // In-memory cache for recent data
    private final Cache<String, List<StockData>> memoryCache;

    public DataService(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.cacheDirectory = Paths.get("cache");

        // Create cache directory if it doesn't exist
        try {
            Files.createDirectories(cacheDirectory);
        } catch (IOException e) {
            log.error("Failed to create cache directory", e);
        }

        // Initialize in-memory cache with expiration
        this.memoryCache = Caffeine.newBuilder()
                .expireAfterWrite(appConfig.getCache().getMaxAgeHours(), TimeUnit.HOURS)
                .maximumSize(100)
                .build();
    }

    /**
     * Download stock data with caching support
     */
    public List<StockData> downloadStockData(String ticker, String period) {
        String cacheKey = ticker + "_" + period;

        // Try memory cache first
        List<StockData> cachedData = memoryCache.getIfPresent(cacheKey);
        if (cachedData != null) {
            log.debug("Retrieved {} from memory cache", ticker);
            return cachedData;
        }

        // Try disk cache
        cachedData = loadFromDiskCache(ticker, period);
        if (cachedData != null) {
            log.debug("Retrieved {} from disk cache", ticker);
            memoryCache.put(cacheKey, cachedData);
            return cachedData;
        }

        // Download fresh data
        log.info("Downloading fresh data for {}", ticker);
        List<StockData> freshData = downloadFromYahoo(ticker, period);

        if (freshData != null && !freshData.isEmpty()) {
            // Save to both caches
            memoryCache.put(cacheKey, freshData);
            saveToDiskCache(ticker, period, freshData);
        }

        return freshData;
    }

    /**
     * Download data from Yahoo Finance
     */
    private List<StockData> downloadFromYahoo(String ticker, String period) {
        try {
            Calendar from = getCalendarFromPeriod(period);
            Calendar to = Calendar.getInstance();

            Stock stock = YahooFinance.get(ticker, from, to, Interval.DAILY);

            if (stock == null || stock.getHistory() == null) {
                log.warn("No data available for {}", ticker);
                return Collections.emptyList();
            }

            List<HistoricalQuote> history = stock.getHistory();

            return history.stream()
                    .filter(Objects::nonNull)
                    .map(quote -> convertToStockData(ticker, quote))
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(StockData::getDate))
                    .collect(Collectors.toList());

        } catch (IOException e) {
            log.error("Error downloading data for {}: {}", ticker, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Convert HistoricalQuote to StockData
     */
    private StockData convertToStockData(String ticker, HistoricalQuote quote) {
        try {
            return StockData.builder()
                    .ticker(ticker)
                    .date(quote.getDate().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate())
                    .open(quote.getOpen().doubleValue())
                    .high(quote.getHigh().doubleValue())
                    .low(quote.getLow().doubleValue())
                    .close(quote.getClose().doubleValue())
                    .volume(quote.getVolume())
                    .build();
        } catch (Exception e) {
            log.warn("Error converting quote for {}: {}", ticker, e.getMessage());
            return null;
        }
    }

    /**
     * Get Calendar from period string (e.g., "1y", "3mo")
     */
    private Calendar getCalendarFromPeriod(String period) {
        Calendar cal = Calendar.getInstance();

        if (period.endsWith("y")) {
            int years = Integer.parseInt(period.substring(0, period.length() - 1));
            cal.add(Calendar.YEAR, -years);
        } else if (period.endsWith("mo")) {
            int months = Integer.parseInt(period.substring(0, period.length() - 2));
            cal.add(Calendar.MONTH, -months);
        } else if (period.endsWith("d")) {
            int days = Integer.parseInt(period.substring(0, period.length() - 1));
            cal.add(Calendar.DAY_OF_YEAR, -days);
        } else {
            // Default to 1 year
            cal.add(Calendar.YEAR, -1);
        }

        return cal;
    }

    /**
     * Load data from disk cache
     */
    private List<StockData> loadFromDiskCache(String ticker, String period) {
        Path cacheFile = getCacheFilePath(ticker, period);

        if (!Files.exists(cacheFile)) {
            return null;
        }

        try {
            // Check file age
            long fileAge = System.currentTimeMillis() - Files.getLastModifiedTime(cacheFile).toMillis();
            long maxAge = TimeUnit.HOURS.toMillis(appConfig.getCache().getMaxAgeHours());

            if (fileAge > maxAge) {
                log.debug("Cache file for {} is too old, deleting", ticker);
                Files.deleteIfExists(cacheFile);
                return null;
            }

            // Read from cache
            CachedStockData cached = JsonUtil.readFromFile(cacheFile, CachedStockData.class);
            return cached != null ? cached.getData() : null;

        } catch (IOException e) {
            log.warn("Error reading cache file for {}: {}", ticker, e.getMessage());
            return null;
        }
    }

    /**
     * Save data to disk cache
     */
    private void saveToDiskCache(String ticker, String period, List<StockData> data) {
        Path cacheFile = getCacheFilePath(ticker, period);

        CachedStockData cached = new CachedStockData();
        cached.setTicker(ticker);
        cached.setPeriod(period);
        cached.setTimestamp(System.currentTimeMillis());
        cached.setData(data);

        JsonUtil.writeToFile(cached, cacheFile);
    }

    /**
     * Get cache file path
     */
    private Path getCacheFilePath(String ticker, String period) {
        String filename = ticker.replace(".IS", "") + "_" + period + ".json";
        return cacheDirectory.resolve(filename);
    }

    /**
     * Clear all caches
     */
    public void clearCache() {
        memoryCache.invalidateAll();
        log.info("Memory cache cleared");
    }

    /**
     * Clear cache for specific ticker
     */
    public void clearCache(String ticker) {
        memoryCache.asMap().keySet().stream()
                .filter(key -> key.startsWith(ticker))
                .forEach(memoryCache::invalidate);
        log.info("Cache cleared for {}", ticker);
    }

    /**
     * Inner class for cached data structure
     */
    @lombok.Data
    private static class CachedStockData {
        private String ticker;
        private String period;
        private long timestamp;
        private List<StockData> data;
    }
}
