package backend.transaction;

import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.time.QuarterPeriod;

import java.util.*;

public class CropTrend {

    // Prints: all-time performance, quarterly sales, and next-season recommendation.
    public static void showCropTrend(List<InventoryItem> inventory,
                                     List<StockTransaction> transactions) {

        System.out.println("\n CROP TREND ANALYSIS ");

        List<InventoryItem> crops = inventory.stream()
                .filter(i -> i.getType() == ItemType.CROP)
                .toList();

        if (crops.isEmpty()) {
            System.out.println("No crops found in inventory to analyze.");
            return;
        }

        // Aggregate sold / bought / revenue from the transaction log.
        Map<String, Integer> soldAll = new HashMap<>();
        Map<String, Integer> boughtAll = new HashMap<>();
        Map<String, Double> revenueAll = new HashMap<>();

        for (StockTransaction t : transactions) {
            String key = t.cropName().toLowerCase();
            if (t.type() == TransactionType.SELL) {
                soldAll.merge(key, t.quantity(), Integer::sum);
                revenueAll.merge(key, t.getTotalAmount(), Double::sum);
            } else {
                boughtAll.merge(key, t.quantity(), Integer::sum);
            }
        }

        List<CropReport> reports = new ArrayList<>();
        for (InventoryItem crop : crops) {
            String key = crop.getName().toLowerCase();
            int sold = soldAll.getOrDefault(key, 0);
            int bought = boughtAll.getOrDefault(key, 0);

            // Total units ever held = starting batch + restocks
            int totalAvailable = crop.getStartingQuantity() + bought;

            double ratio = totalAvailable == 0 ? 0.0
                    : ((double) sold / totalAvailable) * 100.0;

            reports.add(new CropReport(
                    crop.getName(), sold, totalAvailable, ratio,
                    revenueAll.getOrDefault(key, 0.0)
            ));
        }
        reports.sort(Comparator.comparingDouble(CropReport::ratio).reversed());

        System.out.println("\n[ ALL-TIME PERFORMANCE ]");
        System.out.printf("%-15s %-10s %-12s %-10s %-15s%n",
                "Crop", "Sold", "Available", "Ratio", "Revenue");
        System.out.println(" ");

        for (CropReport r : reports) {
            String status = r.ratio() >= 70 ? "DOING WELL"
                    : r.ratio() >= 40 ? "MODERATE"
                    : "DOING POORLY";

            System.out.printf("%-15s %-10d %-12d %-9.2f%% %-10s ₱%.2f%n",
                    r.name(), r.sold(), r.totalAvailable(), r.ratio(),
                    status, r.revenue());
        }

        printQuarterlyBreakdown(transactions);

        System.out.println("\n SEASON RECOMMENDATION ");
        CropReport best = reports.get(0);
        CropReport worst = reports.get(reports.size() - 1);

        System.out.printf("INVEST NEXT SEASON: %s (%.1f%% sold, ₱%.2f revenue)%n",
                best.name(), best.ratio(), best.revenue());
        System.out.printf("AVOID / REDUCE:     %s (%.1f%% sold, ₱%.2f revenue)%n",
                worst.name(), worst.ratio(), worst.revenue());
        System.out.println();
    }

    // Groups SELL transactions by quarter and prints a Quarter x Crop grid.
    private static void printQuarterlyBreakdown(List<StockTransaction> transactions) {
        if (transactions.isEmpty()) return;

        // TreeMap keeps quarters in chronological order.
        Map<QuarterPeriod, Map<String, Integer>> soldByQuarter = new TreeMap<>(
                Comparator.comparingInt(QuarterPeriod::year)
                        .thenComparing(QuarterPeriod::quarter)
        );

        for (StockTransaction t : transactions) {
            if (t.type() != TransactionType.SELL) continue;
            QuarterPeriod period = QuarterPeriod.from(t.recordedAt().toLocalDate());
            soldByQuarter
                    .computeIfAbsent(period, k -> new HashMap<>())
                    .merge(t.cropName(), t.quantity(), Integer::sum);
        }

        if (soldByQuarter.isEmpty()) return;

        System.out.println("\n[ QUARTERLY SALES BREAKDOWN ]");

        Set<String> allCrops = soldByQuarter.values().stream()
                .flatMap(m -> m.keySet().stream())
                .collect(Collectors.toCollection(TreeSet::new));

        System.out.printf("%-10s", "Quarter");
        for (String c : allCrops) System.out.printf(" %-12s", c);
        System.out.println();
        System.out.println("-".repeat(10 + allCrops.size() * 13));

        for (Map.Entry<QuarterPeriod, Map<String, Integer>> entry : soldByQuarter.entrySet()) {
            System.out.printf("%-10s", entry.getKey());
            for (String c : allCrops) {
                int q = entry.getValue().getOrDefault(c, 0);
                System.out.printf(" %-12s", q == 0 ? "-" : q);
            }
            System.out.println();
        }

        // Peak quarter per crop
        System.out.println("\n[ BEST QUARTER PER CROP ]");
        for (String c : allCrops) {
            QuarterPeriod bestPeriod = null;
            int bestQty = -1;

            for (Map.Entry<QuarterPeriod, Map<String, Integer>> entry : soldByQuarter.entrySet()) {
                int q = entry.getValue().getOrDefault(c, 0);
                if (q > bestQty) {
                    bestQty = q;
                    bestPeriod = entry.getKey();
                }
            }
            if (bestQty > 0) {
                System.out.printf("  %-12s → %s (%d units sold)%n",
                        c, bestPeriod, bestQty);
            }
        }
    }

    private record CropReport(String name, int sold, int totalAvailable, double ratio, double revenue) {}
}
