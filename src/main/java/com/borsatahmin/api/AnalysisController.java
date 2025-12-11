package com.borsatahmin.api;

import com.borsatahmin.model.AnalysisReport;
import com.borsatahmin.model.PredictionResult;
import com.borsatahmin.service.StockAnalyzer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * REST API controller for stock analysis
 */
@Slf4j
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    private final StockAnalyzer stockAnalyzer;

    public AnalysisController(StockAnalyzer stockAnalyzer) {
        this.stockAnalyzer = stockAnalyzer;
    }

    /**
     * Analyze a single ticker
     */
    @GetMapping("/ticker/{ticker}")
    public ResponseEntity<PredictionResult> analyzeTicker(@PathVariable String ticker) {
        log.info("API request: Analyze ticker {}", ticker);

        // Add .IS suffix if not present
        if (!ticker.endsWith(".IS")) {
            ticker = ticker + ".IS";
        }

        PredictionResult result = stockAnalyzer.analyzeTicker(ticker);

        if (result == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    /**
     * Analyze multiple tickers
     */
    @PostMapping("/tickers")
    public ResponseEntity<AnalysisReport> analyzeTickers(@RequestBody List<String> tickers) {
        log.info("API request: Analyze {} tickers", tickers.size());

        // Add .IS suffix to tickers if not present
        List<String> formattedTickers = tickers.stream()
                .map(t -> t.endsWith(".IS") ? t : t + ".IS")
                .toList();

        AnalysisReport report = stockAnalyzer.analyzeMultipleTickers(formattedTickers);

        return ResponseEntity.ok(report);
    }

    /**
     * Analyze BIST stocks with default list
     */
    @GetMapping("/bist")
    public ResponseEntity<AnalysisReport> analyzeBIST() {
        log.info("API request: Analyze BIST stocks");

        List<String> tickers = getDefaultBISTTickers();
        AnalysisReport report = stockAnalyzer.analyzeMultipleTickers(tickers);

        return ResponseEntity.ok(report);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Stock Analysis API is running");
    }

    /**
     * Get default BIST ticker list
     */
    private List<String> getDefaultBISTTickers() {
        return Arrays.asList(
                // BIST 30 Core Stocks
                "THYAO.IS", "AKBNK.IS", "GARAN.IS", "ISCTR.IS", "KCHOL.IS", "SAHOL.IS",
                "TCELL.IS", "TUPRS.IS", "BIMAS.IS", "ASELS.IS", "HALKB.IS", "VAKBN.IS",
                "SISE.IS", "PETKM.IS", "KOZAL.IS", "KOZAA.IS", "EREGL.IS", "ARCLK.IS",
                "TOASO.IS", "PGSUS.IS", "MGROS.IS", "TAVHL.IS", "OYAKC.IS", "DOHOL.IS",

                // Banking & Finance
                "YKBNK.IS", "TSKB.IS", "ICBCT.IS", "ALBRK.IS", "SKBNK.IS", "KLNMA.IS",

                // Technology & Software
                "TTKOM.IS", "NETAS.IS", "LOGO.IS", "KRONT.IS", "INDES.IS", "ARENA.IS",

                // Industrial & Manufacturing
                "OTKAR.IS", "FROTO.IS", "KARSN.IS", "VESTL.IS", "CEMTS.IS", "AKSA.IS",

                // Energy & Utilities
                "TRGYO.IS", "AKSEN.IS", "AKENR.IS", "ZOREN.IS", "ENKAI.IS", "AYGAZ.IS",

                // Retail & Consumer Goods
                "SOKM.IS", "MAVI.IS", "BIZIM.IS", "CRFSA.IS", "ULKER.IS", "CCOLA.IS",

                // Construction & Real Estate
                "GLYHO.IS", "RYGYO.IS", "VKGYO.IS", "ISGYO.IS", "AVGYO.IS", "EKGYO.IS",

                // Healthcare & Pharmaceuticals
                "SNGYO.IS", "DEVA.IS", "ECILC.IS", "LKMNH.IS", "SELEC.IS", "ALKIM.IS",

                // Transportation & Logistics
                "CLEBI.IS", "DOCO.IS", "GSDHO.IS", "RYSAS.IS",

                // Chemicals & Materials
                "GUBRF.IS", "BRSAN.IS", "BAGFS.IS", "DMSAS.IS", "PRKME.IS",

                // Textiles & Fashion
                "YUNSA.IS", "BRMEN.IS", "DAGI.IS", "HATEK.IS", "KORDS.IS",

                // Food & Beverage
                "AEFES.IS", "BANVT.IS", "KENT.IS", "PINSU.IS", "ERSU.IS",

                // Mining & Metals
                "CMENT.IS", "EGEEN.IS", "ERBOS.IS", "FENER.IS"
        );
    }
}
