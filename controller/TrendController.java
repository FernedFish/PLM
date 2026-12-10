package controller;

import backend.quarter.QuarterPeriod;
import backend.trend.CropTrend;
import backend.trend.CropTrend.CropReport;
import backend.trend.CropTrend.QuarterRow;
import backend.transaction.BuySellService;

import java.util.List;
import java.util.Map;

/**
 * Glue between the MARKET TREND screen and CropTrend.
 * No JavaFX, no printing.
 */
public final class TrendController {

    private final BuySellService service;

    public TrendController(BuySellService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service is required.");
        }

        this.service = service;
    }

    /** @param year null = all time. */
    public List<CropReport> reports(Integer year) {
        return CropTrend.analyze(service.getAllItems(), service.getTransactions(), year);
    }

    public List<QuarterRow> quarterly() {
        return CropTrend.quarterlySales(service.getTransactions());
    }

    public Map<String, QuarterPeriod> bestQuarterPerCrop() {
        return CropTrend.bestQuarterPerCrop(service.getTransactions());
    }

    public List<String> cropsInQuarters(List<QuarterRow> rows) {
        return CropTrend.allCrops(rows);
    }
}
