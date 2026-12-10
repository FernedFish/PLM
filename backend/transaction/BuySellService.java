package backend.transaction;

import backend.calculator.CropBudget;
import backend.calculator.CostCalculator;
import backend.calculator.RetailProfitStrategy;
import backend.factory.ItemFactory;
import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.observer.StockObserver;
import backend.storage.CsvStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public final class BuySellService {

    private final Map<String, InventoryItem> inventory = new LinkedHashMap<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private final ItemFactory factory = new ItemFactory();
    private final Map<String, CropBudget> budgets = new LinkedHashMap<>();
    private final CsvStore store;
    
    // List to hold all active observers
    private final List<StockObserver> observers = new ArrayList<>();

    public BuySellService() {
        this(null);
    }

    public BuySellService(CsvStore store) {
        this.store = store;
        if (store != null) {
            for (InventoryItem item : store.loadItems()) {
                factory.register(item);
                if (inventory.putIfAbsent(keyFor(item.getName(), item.getType()), item) != null) {
                    throw new IllegalArgumentException("Duplicate inventory item: " + item.getName());
                }
            }
            transactions.addAll(store.loadTransactions());
            for (CropBudget budget : store.loadBudgets()) {
                budgets.put(budget.getId(), budget);
            }
        }
    }

    // Register an observer (e.g., LowStockAlertObserver)
    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    public void addCrop(String cropName, int startingQuantity, double price) {
        addCrop(cropName, startingQuantity, "piece", price);
    }

    public void addFarmSupply(String supplyName, int startingQuantity, double unitCost) {
        addMaterial(supplyName, startingQuantity, "piece", unitCost);
    }

    public void addCrop(String cropName, int startingQuantity, String unit, double price) {
        addInventoryItem(cropName, ItemType.CROP, startingQuantity, unit, price);
    }

    public void addMaterial(String materialName, int startingQuantity, String unit, double unitCost) {
        addInventoryItem(materialName, ItemType.MATERIAL, startingQuantity, unit, unitCost);
    }

    public void addFarmSupply(String supplyName, int startingQuantity, String unit, double unitCost) {
        addMaterial(supplyName, startingQuantity, unit, unitCost);
    }

    // Delete an item from the inventory completely
    public void deleteItem(String itemName) {
        deleteItem(itemName, getInventoryItem(itemName).getType());
    }

    public void deleteItem(String itemName, ItemType type) {
        InventoryItem item = getInventoryItem(itemName, type);
        String key = keyFor(itemName, type);
        inventory.remove(key);
        factory.remove(item.getName(), type);
        saveItems();
    }

    public void updatePrice(String name, ItemType type, double price) {
        if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException("Price must be a nonnegative number.");
        getInventoryItem(name, type).setPrice(price);
        saveItems();
    }

    public StockTransaction buySupply(String supplyName, int quantity, double unitPrice) {
        return record(supplyName, ItemType.MATERIAL, TransactionType.BUY,
                quantity, unitPrice, null);
    }

    public StockTransaction sellCrop(String cropName, int quantity, double unitPrice) {
        List<CropBudget> matching = budgets.values().stream()
                .filter(budget -> budget.getCropName().equalsIgnoreCase(cropName))
                .toList();
        if (matching.size() != 1) {
            throw new IllegalStateException("Save exactly one crop budget or select one for this sale.");
        }
        return sellCrop(cropName, quantity, unitPrice, matching.get(0));
    }

    public StockTransaction sellCrop(String cropName, int quantity, double unitPrice,
                                     CropBudget budget) {
        if (budget == null || !budget.getCropName().equalsIgnoreCase(cropName)) {
            throw new IllegalArgumentException("A budget for this crop is required.");
        }
        if (!budgets.containsKey(budget.getId())) {
            throw new IllegalStateException("Save the crop budget before recording a sale.");
        }
        if (budget.getExpectedYield() <= 0) {
            throw new IllegalStateException("Expected yield must be greater than zero.");
        }
        if (!Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new IllegalArgumentException("Selling price must be greater than zero.");
        }
        getInventoryItem(cropName, ItemType.CROP);
        double unitCost = new CostCalculator(new RetailProfitStrategy())
                .getBreakEvenPrice(budget);
        double estimatedProfit = quantity * (unitPrice - unitCost);
        String strategyName = Double.compare(unitPrice, budget.getRetailPrice()) == 0
                ? "RETAIL"
                : Double.compare(unitPrice, budget.getWholesalePrice()) == 0
                        ? "WHOLESALE" : "CUSTOM";
        return record(cropName, ItemType.CROP, TransactionType.SELL,
                quantity, unitPrice, null, estimatedProfit, strategyName);
    }

    public StockTransaction harvestCrop(String cropName, int quantity) {
        return record(cropName, ItemType.CROP, TransactionType.HARVEST,
                quantity, 0.0, null);
    }

    public StockTransaction useMaterialForCrop(
            String materialName, int quantity, CropBudget budget) {
        if (budget == null) {
            throw new IllegalArgumentException("Crop budget is required.");
        }
        InventoryItem crop = getInventoryItem(budget.getCropName(), ItemType.CROP);
        InventoryItem material = getInventoryItem(materialName, ItemType.MATERIAL);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (quantity > material.getCurrentQuantity()) {
            throw new IllegalStateException("Not enough " + material.getName() + " in stock.");
        }
        if (!Double.isFinite(material.getPrice()) || material.getPrice() < 0) {
            throw new IllegalArgumentException("Material price must be a nonnegative number.");
        }

        // The budget captures the unit price before the material stock changes.
        budget.addMaterial(material, quantity);
        StockTransaction transaction = record(materialName, ItemType.MATERIAL, TransactionType.USE_MATERIAL,
                quantity, material.getPrice(), crop.getName());
        saveBudget(budget);
        return transaction;
    }

    public InventoryItem getInventoryItem(String itemName) {
        InventoryItem crop = inventory.get(keyFor(itemName, ItemType.CROP));
        InventoryItem material = inventory.get(keyFor(itemName, ItemType.MATERIAL));
        if (crop != null && material != null) {
            throw new IllegalArgumentException("Specify CROP or MATERIAL for: " + itemName);
        }
        InventoryItem item = crop != null ? crop : material;
        if (item == null) {
            throw new IllegalArgumentException("Unknown item: " + itemName);
        }
        return item;
    }

    public InventoryItem getInventoryItem(String itemName, ItemType type) {
        InventoryItem item = inventory.get(keyFor(itemName, type));
        if (item == null) throw new IllegalArgumentException("Unknown " + type + ": " + itemName);
        return item;
    }

    public List<InventoryItem> getAllItems() {
        return new ArrayList<>(inventory.values());
    }

    public List<StockTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public List<CropBudget> getBudgets() {
        return List.copyOf(budgets.values());
    }

    public void saveBudget(CropBudget budget) {
        if (budget == null) throw new IllegalArgumentException("Crop budget is required.");
        getInventoryItem(budget.getCropName(), ItemType.CROP);
        budgets.put(budget.getId(), budget);
        if (store != null) store.saveBudgets(getBudgets());
    }

    private StockTransaction record(String itemName, ItemType requiredItemType,
                                    TransactionType type, int quantity, double unitPrice,
                                    String relatedCropName) {
        return record(itemName, requiredItemType, type, quantity, unitPrice,
                relatedCropName, 0.0, "");
    }

    private StockTransaction record(String itemName, ItemType requiredItemType,
                                    TransactionType type, int quantity, double unitPrice,
                                    String relatedCropName, double profit, String strategyName) {
        InventoryItem item = getInventoryItem(itemName, requiredItemType);
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Unit price must be a nonnegative number.");
        }

        switch (type) {
            case BUY -> {
                item.addStock(quantity);
                item.setPrice(unitPrice);
            }
            case HARVEST -> item.addStock(quantity);
            case SELL, USE_MATERIAL -> item.removeStock(quantity);
        }

        StockTransaction txn = new StockTransaction(
                item.getName(), item.getId(), type, quantity, unitPrice, profit, strategyName,
                LocalDateTime.now(), relatedCropName
        );
        transactions.add(txn);
        saveItems();
        if (store != null) store.saveTransactions(getTransactions());

        // Notify all observers about the transaction
        for (StockObserver observer : observers) {
            observer.onTransaction(txn, item);
        }

        return txn;
    }

    private void addInventoryItem(String name, ItemType type, int startingQuantity,
                                  String unit, double unitPrice) {
        String key = keyFor(name, type);
        if (inventory.containsKey(key)) {
            throw new IllegalArgumentException("Item already exists: " + name);
        }
        InventoryItem item = type == ItemType.CROP
                ? factory.createCrop(name, startingQuantity, unit, unitPrice)
                : factory.createMaterial(name, startingQuantity, unit, unitPrice);
        inventory.put(key, item);
        saveItems();
    }

    private void saveItems() {
        if (store != null) store.saveItems(getAllItems());
    }

    private static String keyFor(String itemName, ItemType type) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (type == null) throw new IllegalArgumentException("Item type is required.");
        return type.name() + ":" + itemName.trim().toLowerCase(Locale.ROOT);
    }
}
