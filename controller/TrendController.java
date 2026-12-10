package controller;

import backend.quarter.QuarterPeriod;
import backend.trend.CropTrend;
import backend.transaction.BuySellService;
import java.util.*;

/** Adapts the backend report into rows for the trend screen. */
public final class TrendController {
    public record CropReport(String name, int sold, int totalAvailable, double ratio, String status, double revenue) {}
    public record QuarterRow(QuarterPeriod period, Map<String, Integer> soldByCrop) {}
    private final BuySellService service;
    public TrendController(BuySellService service) { this.service = Objects.requireNonNull(service); }
    private CropTrend.Report report() { return CropTrend.analyze(service.getReportingItems(), service.getTransactions()); }

    private String displayName(String id, String name) {
        return service.getAllItems().stream().anyMatch(i -> i.getId().equals(id)) ? name : name + " (archived " + id.substring(0, Math.min(8, id.length())) + ")";
    }

    public List<CropReport> reports(Integer year) {
        CropTrend.Report report = report();
        List<CropReport> rows = new ArrayList<>();
        for (var crop : report.crops()) {
            var sales = report.quarters().stream().filter(q -> q.cropId().equals(crop.cropId())
                    && (year == null || q.period().year() == year)).toList();
            int sold = sales.stream().mapToInt(CropTrend.QuarterSales::sold).sum();
            double revenue = sales.stream().mapToDouble(CropTrend.QuarterSales::revenue).sum();
            double ratio = crop.available() == 0 ? 0 : 100.0 * sold / crop.available();
            rows.add(new CropReport(displayName(crop.cropId(), crop.name()), sold, crop.available(), ratio,
                    sold == 0 ? "No sales" : "Sales recorded", revenue));
        }
        rows.sort(Comparator.comparingDouble(CropReport::ratio).reversed().thenComparing(CropReport::name));
        return rows;
    }

    public List<QuarterRow> quarterly(Integer year) {
        Map<QuarterPeriod, Map<String, Integer>> grouped = new TreeMap<>(
                Comparator.comparingInt(QuarterPeriod::year).thenComparing(p -> p.quarter().ordinal()));
        for (var sale : report().quarters()) {
            if (year != null && sale.period().year() != year) continue;
            grouped.computeIfAbsent(sale.period(), p -> new TreeMap<>()).merge(displayName(sale.cropId(), sale.cropName()), sale.sold(), Integer::sum);
        }
        return grouped.entrySet().stream().map(e -> new QuarterRow(e.getKey(), Map.copyOf(e.getValue()))).toList();
    }

    public Map<String, QuarterPeriod> bestQuarterPerCrop(Integer year) {
        Map<String, Integer> highest = new HashMap<>();
        Map<String, QuarterPeriod> best = new TreeMap<>();
        for (var row : quarterly(year)) {
            row.soldByCrop().forEach((crop, sold) -> {
                if (sold > highest.getOrDefault(crop, 0)) {
                    highest.put(crop, sold);
                    best.put(crop, row.period());
                }
            });
        }
        return best;
    }
    public List<String> cropsInQuarters(List<QuarterRow> rows) {
        return rows.stream().flatMap(row -> row.soldByCrop().keySet().stream()).distinct().sorted().toList();
    }
}
