package backend.transaction;

import backend.factory.ItemFactory;
import backend.inventory.InventoryItem;
import backend.inventory.ItemType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BuySellService {

    private final Map<String, InventoryItem> inventory = new LinkedHashMap<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private final ItemFactory factory = new ItemFactory();   // ← NEW

    // ---- Creation (now routed through ItemFactory) ----

    public void addCrop(String cropName, int startingQuantity, double price) {
        String key = keyFor(cropName);
        if (inventory.containsKey(key)) {
            throw new IllegalArgumentException("Crop already exists: " + cropName);
        }
        InventoryItem item = factory.createCrop(cropName, startingQuantity, price);
        inventory.put(key, item);
    }

    public void addMaterial(String materialName, int startingQuantity, double price) {
        String key = keyFor(materialName);
        if (inventory.containsKey(key)) {
            throw new IllegalArgumentException("Material already exists: " + materialName);
        }
        InventoryItem item = factory.createMaterial(materialName, startingQuantity, price);
        inventory.put(key, item);
    }

    // ---- Buy / Sell (unchanged logic) ----

    public StockTransaction buy(String cropName, int quantity, double unitPrice) {
        return record(cropName, TransactionType.BUY, quantity, unitPrice);
    }

    public StockTransaction sell(String cropName, int quantity, double unitPrice) {
        return record(cropName, TransactionType.SELL, quantity, unitPrice);
    }

    // ---- Read helpers ----

    public InventoryItem getInventoryItem(String cropName) {
        InventoryItem item = inventory.get(keyFor(cropName));
        if (item == null) {
            throw new IllegalArgumentException("Unknown crop: " + cropName);
        }
        return item;
    }

    public List<InventoryItem> getAllItems() {
        return new ArrayList<>(inventory.values());
    }

    public List<StockTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // ---- Internal ----

    private StockTransaction record(String cropName, TransactionType type,
                                    int quantity, double unitPrice) {
        InventoryItem item = getInventoryItem(cropName);

        if (type == TransactionType.BUY) {
            item.addStock(quantity);
            item.setPrice(unitPrice);   // latest buy price becomes stored price
        } else {
            item.removeStock(quantity);
        }

        StockTransaction txn = new StockTransaction(
                item.getName(),
                type,
                quantity,
                unitPrice,
                LocalDateTime.now()
        );
        transactions.add(txn);
        return txn;
    }

    private static String keyFor(String cropName) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        return cropName.trim().toLowerCase();
    }
}
