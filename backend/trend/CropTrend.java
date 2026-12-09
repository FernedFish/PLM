package backend.trend;

import backend.inventory.*;
import backend.quarter.Quarter;
import backend.transaction.StockTransaction;
import backend.transaction.TransactionType;
import java.util.*;
import java.util.stream.Collectors;

public class CropTrend {

    public static void showCropTrend(List<InventoryItem> inventory,
                                     List<StockTransaction> transactions) {

        System.out.println("\n CROP TREND ANALYSIS ");

        /*
        * filters through the inventory for crops
        * if the item = CROP, adds the crop to the list
        * */
        List<InventoryItem> crops = inventory.stream()
                .filter(i -> i.getType() == ItemType.CROP)
                .toList();

        if (crops.isEmpty()) {
            System.out.println("No crops found in inventory to analyze.");
            return;
        }

        Map<String, Integer> soldAll = new HashMap<>();
        Map<String, Integer> harvestedAll = new HashMap<>();
        Map<String, Double> revenueAll = new HashMap<>();

        /*
        * loops through the past transactions,
        * merges to respective hash map based on the type
        **/
        for (StockTransaction t : transactions) {
            String key = t.itemName().toLowerCase();
            if (t.type() == TransactionType.SELL) {
                soldAll.merge(key, t.quantity(), Integer::sum);
                revenueAll.merge(key, t.getTotalAmount(), Double::sum);
            } else if (t.type() == TransactionType.HARVEST) {
                harvestedAll.merge(key, t.quantity(), Integer::sum);
            }
        }


        List<CropReport> reports = new ArrayList<>();
        for (InventoryItem crop : crops) {
            String key = crop.getName().toLowerCase();
            int sold = soldAll.getOrDefault(key, 0);
            int totalAvailable = crop.getStartingQuantity()
                    + harvestedAll.getOrDefault(key, 0);

            double ratio = totalAvailable == 0 ? 0.0
                    : ((double) sold / totalAvailable) * 100.0;

            reports.add(new CropReport(
                    crop.getName(), sold, totalAvailable, ratio,
                    revenueAll.getOrDefault(key, 0.0)
            ));
        }
        reports.sort(Comparator.comparingDouble(CropReport::ratio).reversed());

        /*
        * layout on the all-time performances of
        * different crops
        * */
        System.out.println("\n[ ALL-TIME PERFORMANCE ]");
        System.out.printf("%-15s %-10s %-12s %-10s %-15s%n",
                "Crop", "Sold", "Available", "Ratio", "Revenue");
        System.out.println(" ");

        for (CropReport r : reports) {
            String status = r.ratio() >= 70 ? "DOING WELL"
                    : r.ratio() >= 40 ? "MODERATE"
                    : "DOING POORLY";

            System.out.printf("%-15s %-10d %-12d %-10s %-10s ₱%.2f%n",
                    r.name(), r.sold(), r.totalAvailable(),
                    String.format("%.2f%%", r.ratio()),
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

    private static void printQuarterlyBreakdown(List<StockTransaction> transactions) {
        if (transactions.isEmpty()) return;

        // Use Quarter enum directly — Q1 → Q4 order via ordinal
        Map<Quarter, Map<String, Integer>> soldByQuarter = new TreeMap<>(
                Comparator.comparingInt(Quarter::ordinal)
        );

        for (StockTransaction t : transactions) {
            if (t.type() != TransactionType.SELL) continue;

            int month = t.recordedAt().getMonthValue();
            Quarter q = month <= 3 ? Quarter.Q1
                      : month <= 6 ? Quarter.Q2
                      : month <= 9 ? Quarter.Q3
                      : Quarter.Q4;

            soldByQuarter
                    .computeIfAbsent(q, k -> new HashMap<>())
                    .merge(t.itemName(), t.quantity(), Integer::sum);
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

        for (Map.Entry<Quarter, Map<String, Integer>> entry : soldByQuarter.entrySet()) {
            System.out.printf("%-10s", entry.getKey());
            for (String c : allCrops) {
                int q = entry.getValue().getOrDefault(c, 0);
                System.out.printf(" %-12s", q == 0 ? "-" : q);
            }
            System.out.println();
        }

        System.out.println("\n[ BEST QUARTER PER CROP ]");
        for (String c : allCrops) {
            Quarter bestPeriod = null;
            int bestQty = -1;

            for (Map.Entry<Quarter, Map<String, Integer>> entry : soldByQuarter.entrySet()) {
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
