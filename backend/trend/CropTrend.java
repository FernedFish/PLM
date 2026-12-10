package backend.trend;

import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.quarter.QuarterPeriod;
import backend.transaction.StockTransaction;
import backend.transaction.TransactionType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Crop trend analysis. Returns data now instead of printing it, so any
 * screen (or test) can use the results.
 */
public final class CropTrend {

    public record CropReport(
            String name,
            int sold,
            int totalAvailable,
            double ratio,
            double revenue) {

        public String status() {
            return ratio >= 70 ? "DOING WELL"
                 : ratio >= 40 ? "MODERATE"
                 : "DOING POORLY";
        }
    }

    public record QuarterRow(QuarterPeriod period, Map<String, Integer> soldByCrop) {}

    /**
     * @param year null = all time, otherwise only that year's transactions.
     */
    public static List<CropReport> analyze(List<InventoryItem> inventory,
                                           List<StockTransaction> transactions,
                                           Integer year) {

        List<InventoryItem> crops = inventory.stream()
                .filter(i -> i.getType() == ItemType.CROP)
                .toList();

        Map<String, Integer> sold = new HashMap<>();
        Map<String, Integer> bought = new HashMap<>();
        Map<String, Double> revenue = new HashMap<>();

        for (StockTransaction t : transactions) {
            if (year != null && t.recordedAt().getYear() != year) {
                continue;
            }

            String key = t.cropName().toLowerCase();

            if (t.type() == TransactionType.SELL) {
                sold.merge(key, t.quantity(), Integer::sum);
                revenue.merge(key, t.getTotalAmount(), Double::sum);
            } else {
                bought.merge(key, t.quantity(), Integer::sum);
            }
        }

        List<CropReport> reports = new ArrayList<>();

        for (InventoryItem crop : crops) {
            String key = crop.getName().toLowerCase();
            int soldQty = sold.getOrDefault(key, 0);
            int boughtQty = bought.getOrDefault(key, 0);
            int available = crop.getStartingQuantity() + boughtQty;

            double ratio = available == 0
                    ? 0.0
                    : ((double) soldQty / available) * 100.0;

            reports.add(new CropReport(crop.getName(), soldQty, available, ratio,
                    revenue.getOrDefault(key, 0.0)));
        }

        reports.sort(Comparator.comparingDouble(CropReport::ratio).reversed());

        return reports;
    }

    /** Sales grouped by YEAR + QUARTER, so 2025-Q1 and 2026-Q1 never merge. */
    public static List<QuarterRow> quarterlySales(List<StockTransaction> transactions) {

        Map<QuarterPeriod, Map<String, Integer>> grouped = new TreeMap<>(
                Comparator.comparingInt(QuarterPeriod::year)
                          .thenComparing(QuarterPeriod::quarter));

        for (StockTransaction t : transactions) {
            if (t.type() != TransactionType.SELL) {
                continue;
            }

            QuarterPeriod period = QuarterPeriod.from(t.recordedAt().toLocalDate());

            grouped.computeIfAbsent(period, k -> new LinkedHashMap<>())
                   .merge(t.cropName(), t.quantity(), Integer::sum);
        }

        List<QuarterRow> rows = new ArrayList<>();

        for (Map.Entry<QuarterPeriod, Map<String, Integer>> entry : grouped.entrySet()) {
            rows.add(new QuarterRow(entry.getKey(), entry.getValue()));
        }

        return rows;
    }

    /** Best quarter per crop (highest quantity sold). */
    public static Map<String, QuarterPeriod> bestQuarterPerCrop(List<StockTransaction> transactions) {

        Map<String, QuarterPeriod> best = new LinkedHashMap<>();
        Map<String, Integer> bestQty = new HashMap<>();

        for (QuarterRow row : quarterlySales(transactions)) {
            for (Map.Entry<String, Integer> entry : row.soldByCrop().entrySet()) {

                if (entry.getValue() > bestQty.getOrDefault(entry.getKey(), -1)) {
                    bestQty.put(entry.getKey(), entry.getValue());
                    best.put(entry.getKey(), row.period());
                }
            }
        }

        return best;
    }

    /** Every crop that appears in the quarterly rows, alphabetically. */
    public static List<String> allCrops(List<QuarterRow> rows) {
        return rows.stream()
                .flatMap(row -> row.soldByCrop().keySet().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
