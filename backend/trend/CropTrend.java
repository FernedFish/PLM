package backend.trend;

import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.quarter.QuarterPeriod;
import backend.transaction.StockTransaction;
import backend.transaction.TransactionType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds crop sales data*/
public final class CropTrend {
    private CropTrend() {}

    public record CropPerformance(String cropId, String name, int available,
                                  int sold, double soldPercent, double revenue,
                                  Double estimatedProfit) {}

    public record QuarterSales(QuarterPeriod period, String cropId, String cropName,
                               int sold, double revenue) {}

    public record Report(List<CropPerformance> crops, List<QuarterSales> quarters,
                         String mostSoldCrop, String leastSoldCrop) {}

    private record QuarterKey(QuarterPeriod period, String cropId) {}

    public static Report analyze(List<InventoryItem> inventory,
                                 List<StockTransaction> transactions) {
        if (inventory == null || transactions == null) {
            throw new IllegalArgumentException("Inventory and transactions are required.");
        }
        Map<String, InventoryItem> cropsById = new HashMap<>();
        for (InventoryItem item : inventory) {
            if (item.getType() == ItemType.CROP) cropsById.put(item.getId(), item);
        }
        Map<String, Integer> sold = new HashMap<>();
        Map<String, Integer> harvested = new HashMap<>();
        Map<String, Double> revenue = new HashMap<>();
        Map<String, Double> profit = new HashMap<>();
        Set<String> cropsWithUnknownProfit = new HashSet<>();
        Map<QuarterKey, Integer> quarterlySold = new HashMap<>();
        Map<QuarterKey, Double> quarterlyRevenue = new HashMap<>();

        for (StockTransaction transaction : transactions) {
            String id = transaction.itemId();

            if (!cropsById.containsKey(id)) continue;
            if (transaction.type() == TransactionType.HARVEST) {
                harvested.merge(id, transaction.quantity(), Integer::sum);
            } else if (transaction.type() == TransactionType.SELL) {
                sold.merge(id, transaction.quantity(), Integer::sum);
                revenue.merge(id, transaction.getTotalAmount(), Double::sum);
                if (transaction.netProfit() != null) {
                    profit.merge(id, transaction.netProfit(), Double::sum);
                } else {
                    cropsWithUnknownProfit.add(id);
                }

                QuarterKey key = new QuarterKey(
                        QuarterPeriod.from(transaction.recordedAt().toLocalDate()), id);
                quarterlySold.merge(key, transaction.quantity(), Integer::sum);
                quarterlyRevenue.merge(key, transaction.getTotalAmount(), Double::sum);
            }
        }
        List<CropPerformance> crops = new ArrayList<>();
        for (InventoryItem item : cropsById.values()) {
            int available = item.getStartingQuantity() + harvested.getOrDefault(item.getId(), 0);
            int soldUnits = sold.getOrDefault(item.getId(), 0);
            crops.add(new CropPerformance(item.getId(), item.getName(), available, soldUnits,
                    available == 0 ? 0 : 100.0 * soldUnits / available,
                    revenue.getOrDefault(item.getId(), 0.0),
                    cropsWithUnknownProfit.contains(item.getId())
                            ? null : profit.getOrDefault(item.getId(), 0.0)));
        }
        crops.sort(Comparator.comparingDouble(CropPerformance::soldPercent).reversed()
                .thenComparing(CropPerformance::name));

        List<QuarterSales> quarters = new ArrayList<>();
        for (Map.Entry<QuarterKey, Integer> entry : quarterlySold.entrySet()) {
            QuarterKey key = entry.getKey();
            quarters.add(new QuarterSales(key.period(), key.cropId(), cropsById.get(key.cropId()).getName(),
                    entry.getValue(), quarterlyRevenue.get(key)));
        }
        quarters.sort(Comparator.comparing(QuarterSales::period,
                Comparator.comparingInt(QuarterPeriod::year)
                        .thenComparing(period -> period.quarter().ordinal()))
                .thenComparing(QuarterSales::cropName));

        String most = null;
        String least = null;
        if (crops.size() > 1 && crops.get(0).sold() > 0) {
            CropPerformance first = crops.get(0);
            CropPerformance last = crops.get(crops.size() - 1);
            if (first.soldPercent() > crops.get(1).soldPercent()) most = first.name();
            if (last.soldPercent() < crops.get(crops.size() - 2).soldPercent()) least = last.name();
        }
        return new Report(List.copyOf(crops), List.copyOf(quarters), most, least);
    }
}
