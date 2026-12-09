package backend.transaction;

import backend.factory.ItemFactory;
import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.observer.StockObserver;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BuySellService {

    private final Map<String, InventoryItem> inventory = new LinkedHashMap<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private final ItemFactory factory = new ItemFactory();
    
    // List to hold all active observers
    private final List<StockObserver> observers = new ArrayList<>();

    // Register an observer (e.g., LowStockAlertObserver)
    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    public void addCrop(String cropName, int startingQuantity, double price) {
        addInventoryItem(cropName, startingQuantity, price, true);
    }

    public void addFarmSupply(String supplyName, int startingQuantity, double unitCost) {
        addInventoryItem(supplyName, startingQuantity, unitCost, false);
    }

    // Delete an item from the inventory completely
    public void deleteItem(String itemName) {
        String key = keyFor(itemName);
        if (!inventory.containsKey(key)) {
            throw new IllegalArgumentException("Cannot delete. Item not found: " + itemName);
        }
        inventory.remove(key);
        
    }

    public StockTransaction buySupply(String supplyName, int quantity, double unitPrice) {
        return record(supplyName, ItemType.MATERIAL, TransactionType.BUY,
                quantity, unitPrice);
    }

    public StockTransaction sellCrop(String cropName, int quantity, double unitPrice) {
        return record(cropName, ItemType.CROP, TransactionType.SELL,
                quantity, unitPrice);
    }

    public InventoryItem getInventoryItem(String itemName) {
        InventoryItem item = inventory.get(keyFor(itemName));
        if (item == null) {
            throw new IllegalArgumentException("Unknown item: " + itemName);
        }
        return item;
    }

    public List<InventoryItem> getAllItems() {
        return new ArrayList<>(inventory.values());
    }

    public List<StockTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    private StockTransaction record(String itemName, ItemType requiredItemType,
                                    TransactionType type, int quantity, double unitPrice) {
        InventoryItem item = getInventoryItem(itemName);
        if (item.getType() != requiredItemType) {
            throw new IllegalArgumentException(type == TransactionType.BUY
                    ? "Only farm supplies can be purchased through this operation: " + itemName
                    : "Only crops can be sold through this operation: " + itemName);
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }

        if (type == TransactionType.BUY) {
            item.addStock(quantity);
            item.setPrice(unitPrice); 
        } else {
            item.removeStock(quantity);
        }

        StockTransaction txn = new StockTransaction(
                item.getName(), type, quantity, unitPrice, 0.0, "", LocalDateTime.now()
        );
        transactions.add(txn);

        // Notify all observers about the transaction
        for (StockObserver observer : observers) {
            observer.onTransaction(txn, item);
        }

        return txn;
    }

    private void addInventoryItem(String name, int startingQuantity, double unitPrice,
                                  boolean crop) {
        String key = keyFor(name);
        if (inventory.containsKey(key)) {
            throw new IllegalArgumentException("Item already exists: " + name);
        }
        InventoryItem item = crop
                ? factory.createCrop(name, startingQuantity, unitPrice)
                : factory.createMaterial(name, startingQuantity, unitPrice);
        inventory.put(key, item);
    }

    private static String keyFor(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        return itemName.trim().toLowerCase();
    }
}
