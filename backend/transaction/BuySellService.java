package backend.transaction;

import backend.inventory.InventoryItem;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinates inventory changes and keeps an in-memory audit trail. Replace
 * the collections with repository calls when persistent storage is introduced.
 */
public final class BuySellService {
    private final Map<String, InventoryItem> inventory = new LinkedHashMap<>();
    private final List<StockTransaction> transactions = new ArrayList<>();

    public void addCrop(String cropName, int startingQuantity) {
        String key = keyFor(cropName);
        if (inventory.containsKey(key)) {
            throw new IllegalArgumentException("Crop already exists: " + cropName);
        }
        inventory.put(key, new InventoryItem(cropName, startingQuantity));
    }

    public StockTransaction buy(String cropName, int quantity, double unitPrice) {
        return record(cropName, TransactionType.BUY, quantity, unitPrice);
    }

    public StockTransaction sell(String cropName, int quantity, double unitPrice) {
        return record(cropName, TransactionType.SELL, quantity, unitPrice);
    }

    public InventoryItem getInventoryItem(String cropName) {
        InventoryItem item = inventory.get(keyFor(cropName));
        if (item == null) {
            throw new IllegalArgumentException("Unknown crop: " + cropName);
        }
        return item;
    }

    public List<StockTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    private StockTransaction record(String cropName, TransactionType type, int quantity, double unitPrice) {
        InventoryItem item = getInventoryItem(cropName);
        if (type == TransactionType.BUY) {
            item.addStock(quantity);
        } else {
            item.removeStock(quantity);
        }
        StockTransaction transaction = new StockTransaction(
            item.getCropName(), type, quantity, unitPrice, LocalDateTime.now()
        );
        transactions.add(transaction);
        return transaction;
    }

    private static String keyFor(String cropName) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        return cropName.trim().toLowerCase();
    }
}
