package src.transaction;

import src.calculator.CropBudget;
import src.calculator.CostCalculator;
import src.calculator.RetailProfitStrategy;
import src.factory.ItemFactory;
import src.inventory.InventoryItem;
import src.inventory.ItemType;
import src.observer.StockObserver;
import src.storage.CsvStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.function.Supplier;

public final class BuySellService {

    private final Map<String, InventoryItem> inventory = new LinkedHashMap<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private ItemFactory factory = new ItemFactory();
    private final Map<String, CropBudget> budgets = new LinkedHashMap<>();
    private final CsvStore store;
    private final Map<String, InventoryItem> archived = new LinkedHashMap<>();
    
    // List to hold all active observers
    private final List<StockObserver> observers = new ArrayList<>();

    /** Creates an in-memory service without persistent storage. */
    public BuySellService() {
        this(null);
    }

    /** Creates a service and restores inventory, budgets, and transactions from storage. */
    public BuySellService(CsvStore store) {
        this.store = store;
        if (store != null) {
            for (InventoryItem item : store.loadItems()) {
                factory.register(item);
                if (inventory.putIfAbsent(keyFor(item.getName(), item.getType()), item) != null) {
                    throw new IllegalArgumentException("Duplicate inventory item: " + item.getName());
                }
            }
            for (InventoryItem item : store.loadArchivedItems()) archived.put(item.getId(), item);
            transactions.addAll(store.loadTransactions());

            boolean migrated = false;

            for (CropBudget budget : store.loadBudgets()) {
                if (budget.getCropId() == null) {
                    List<InventoryItem> matches = getReportingItems().stream().filter(i -> i.getType() == ItemType.CROP
                            && i.getName().equalsIgnoreCase(budget.getCropName())).toList();
                    if (matches.size() == 1) {
                        budget.bindToCrop(matches.get(0).getId());
                        migrated = true;
                    }
                }
                budgets.put(budget.getId(), budget);
            }
            if (migrated) {
                store.saveState(new ArrayList<>(inventory.values()), new ArrayList<>(archived.values()),
                        List.copyOf(transactions), new ArrayList<>(budgets.values()));
            }
        }
    }

    /** Registers a listener to receive completed stock transactions. */
    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    /** Adds a crop measured in pieces for callers using the legacy overload. */
    public void addCrop(String cropName, int startingQuantity, double price) {
        addCrop(cropName, startingQuantity, "piece", price);
    }

    /** Adds a count-based farm supply as a material. */
    public void addFarmSupply(String supplyName, int startingQuantity, double unitCost) {
        addMaterial(supplyName, startingQuantity, "piece", unitCost);
    }

    /** Adds a crop with its starting quantity, measurement unit, and unit price. */
    public void addCrop(String cropName, int startingQuantity, String unit, double price) {
        if (startingQuantity <= 0) {
            throw new IllegalArgumentException("Crop quantity must be greater than zero.");
        }
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException("Crop price must be greater than zero.");
        }
        addInventoryItem(cropName, ItemType.CROP, startingQuantity, unit, price);
    }

    /** Adds a farm material with its starting quantity, unit, and unit cost. */
    public void addMaterial(String materialName, int startingQuantity, String unit, double unitCost) {
        if (startingQuantity <= 0) {
            throw new IllegalArgumentException("Material quantity must be greater than zero.");
        }
        if (!Double.isFinite(unitCost) || unitCost <= 0) {
            throw new IllegalArgumentException("Material price must be greater than zero.");
        }
        addInventoryItem(materialName, ItemType.MATERIAL, startingQuantity, unit, unitCost);
    }

    /** Adds a farm supply as a material while preserving the supplied measurement unit. */
    public void addFarmSupply(String supplyName, int startingQuantity, String unit, double unitCost) {
        addMaterial(supplyName, startingQuantity, unit, unitCost);
    }

    // Delete an item from the inventory completely
    public void deleteItem(String itemName) {
        deleteItem(itemName, getInventoryItem(itemName).getType());
    }

    /** Archives and removes the selected item from active inventory. */
    public void deleteItem(String itemName, ItemType type) {
        commit(() -> {
            InventoryItem item = findItem(itemName, type);
            archived.put(item.getId(), item);
            inventory.remove(keyFor(itemName, type));
            factory.remove(item.getName(), type);
            return null;
        });
    }

    /** Changes an item's unit price and persists the updated inventory. */
    public void updatePrice(String name, ItemType type, double price) {
        if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException
        ("Price must be a nonnegative number.");
        commit(() -> {
            findItem(name, type).setPrice(price);
            return null;
        });
    }

    /** Records a material purchase and adds the purchased stock. */
    public StockTransaction buySupply(String supplyName, int quantity, double unitPrice) {
        if (!Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new IllegalArgumentException("Buying price must be greater than zero.");
        }
        return record(supplyName, ItemType.MATERIAL, TransactionType.BUY,
                quantity, unitPrice, null);
    }

    /** Records a crop sale, using its only saved budget when the choice is unambiguous. */
    public StockTransaction sellCrop(String cropName, int quantity, double unitPrice) {
        String cropId = getInventoryItem(cropName, ItemType.CROP).getId();

        List<CropBudget> matching = budgets.values().stream()
                .filter(budget -> cropId.equals(budget.getCropId()))
                .toList();
        return sellCrop(cropName, quantity, unitPrice,
                matching.size() == 1 ? matching.get(0) : null);
    }

    /** Records a crop sale and estimates profit when a matching saved budget is provided. */
    public StockTransaction sellCrop(String cropName, int quantity, double unitPrice,
                                     CropBudget budget) {
        if (!Double.isFinite(unitPrice) || unitPrice <= 0) {
            throw new IllegalArgumentException("Selling price must be greater than zero.");
        }
        InventoryItem crop = getInventoryItem(cropName, ItemType.CROP);
        if (budget == null) {
            return record(cropName, ItemType.CROP, TransactionType.SELL,
                    quantity, unitPrice, null, null, "UNBUDGETED");
        }
        if (!crop.getId().equals(budget.getCropId())) {
            throw new IllegalArgumentException("Select a budget for this crop.");
        }
        CropBudget savedBudget = budgets.get(budget.getId());
        if (savedBudget == null || !crop.getId().equals(savedBudget.getCropId())) {
            throw new IllegalStateException("Save the crop budget before recording a sale.");
        }
        if (savedBudget.getExpectedYield() <= 0) {
            throw new IllegalStateException("Expected yield must be greater than zero.");
        }
        double unitCost = new CostCalculator(new RetailProfitStrategy())
                .getBreakEvenPrice(savedBudget);
        double estimatedProfit = quantity * (unitPrice - unitCost);
        String strategyName = Double.compare(unitPrice, savedBudget.getRetailPrice()) == 0
                ? "RETAIL"
                : Double.compare(unitPrice, savedBudget.getWholesalePrice()) == 0
                        ? "WHOLESALE" : "CUSTOM";
        return record(cropName, ItemType.CROP, TransactionType.SELL,
                quantity, unitPrice, null, estimatedProfit, strategyName);
    }

    /** Records a harvest and adds the harvested crop quantity to stock. */
    public StockTransaction harvestCrop(String cropName, int quantity) {
        return record(cropName, ItemType.CROP, TransactionType.HARVEST,
                quantity, 0.0, null);
    }

    /** Adds material cost to a saved crop budget and records the stock usage. */
    public StockTransaction useMaterialForCrop(
            String materialName, int quantity, CropBudget budget) {
        if (budget == null) {
            throw new IllegalArgumentException("Crop budget is required.");
        }
        InventoryItem crop = findItem(budget.getCropName(), ItemType.CROP);
        CropBudget savedBudget = budgets.get(budget.getId());

        if (!crop.getId().equals(budget.getCropId()) || savedBudget == null
                || !crop.getId().equals(savedBudget.getCropId())) {
            throw new IllegalArgumentException("Select a saved budget for this crop.");
        }

        InventoryItem material = findItem(materialName, ItemType.MATERIAL);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");

        }

        if (quantity > material.getCurrentQuantity()) {
            throw new IllegalStateException("Not enough " + material.getName() + " in stock.");
        }

        if (!Double.isFinite(material.getPrice()) || material.getPrice() < 0) {
            throw new IllegalArgumentException("Material price must be a nonnegative number.");
        }

        StockTransaction transaction = commit(() -> {
            savedBudget.addMaterial(material, quantity);
            return recordInternal(materialName, ItemType.MATERIAL, TransactionType.USE_MATERIAL,
                    quantity, material.getPrice(), crop.getName(), 0.0, "");
        });
        budget.addMaterial(material.copy(), quantity);
        notifyObservers(transaction);
        return transaction;
    }

    /** Finds an item by name, requiring a type when crop and material names collide. */
    public InventoryItem getInventoryItem(String itemName) {
        return findItem(itemName).copy();
    }

    private InventoryItem findItem(String itemName) {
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

    /** Finds an active inventory item by its name and type. */
    public InventoryItem getInventoryItem(String itemName, ItemType type) {
        return findItem(itemName, type).copy();
    }

    private InventoryItem findItem(String itemName, ItemType type) {
        InventoryItem item = inventory.get(keyFor(itemName, type));
        if (item == null) throw new IllegalArgumentException("Unknown " + type + ": " + itemName);
        return item;
    }

    /** Returns a new list containing active inventory items. */
    public List<InventoryItem> getAllItems() {
        return inventory.values().stream().map(InventoryItem::copy).toList();
    }

    /** Returns active and archived items for reports that include historical records. */
    public List<InventoryItem> getReportingItems() {
        Map<String, InventoryItem> items = new LinkedHashMap<>(archived);
        for (InventoryItem item : inventory.values()) items.put(item.getId(), item);
        return items.values().stream().map(InventoryItem::copy).toList();
    }

    /** Returns the saved budgets linked to the named crop. */
    public List<CropBudget> getBudgetsForCrop(String name) {
        String id = getInventoryItem(name, ItemType.CROP).getId();
        return budgets.values().stream().filter(b -> id.equals(b.getCropId()))
                .map(CropBudget::copy).toList();
    }

    /** Returns a read-only view of the transaction history. */
    public List<StockTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Returns an immutable snapshot of all saved budgets. */
    public List<CropBudget> getBudgets() {
        return budgets.values().stream().map(CropBudget::copy).toList();
    }

    /** Save a new calculated budget and consume its inventory materials once. */
    public void saveBudgetWithMaterialUse(CropBudget budget) {
        if (budget == null) throw new IllegalArgumentException("Crop budget is required.");
        if (budgets.containsKey(budget.getId())) return;
        InventoryItem crop = findItem(budget.getCropName(), ItemType.CROP);
        CropBudget savedBudget = budget.copy();
        savedBudget.bindToCrop(crop.getId());
        Map<String, Integer> quantities = new LinkedHashMap<>();

        for (CropBudget.MaterialUsage usage : savedBudget.getMaterials()) {
            InventoryItem material = findItem(usage.name(), ItemType.MATERIAL);
            if (usage.quantity() != Math.rint(usage.quantity()) || usage.quantity() > Integer.MAX_VALUE)
                throw new IllegalArgumentException("Material usage must be a whole number.");
            if (!material.getUnit().equals(usage.unit()) || Double.compare(material.getPrice(), usage.unitPrice()) != 0)
                throw new IllegalStateException("Material price or unit changed. Recalculate the budget.");
            try { quantities.merge(material.getName(), (int) usage.quantity(), Math::addExact); }
            catch (ArithmeticException error) { throw new IllegalArgumentException("Combined material quantity is too large."); }
        }
        for (var entry : quantities.entrySet()) {
            if (entry.getValue() > findItem(entry.getKey(), ItemType.MATERIAL).getCurrentQuantity())
                throw new IllegalStateException("Not enough " + entry.getKey() + " in stock.");
        }
        List<StockTransaction> recorded = commit(() -> {
            budgets.put(savedBudget.getId(), savedBudget);
            List<StockTransaction> entries = new ArrayList<>();
            for (var entry : quantities.entrySet()) {
                InventoryItem material = findItem(entry.getKey(), ItemType.MATERIAL);
                entries.add(recordInternal(material.getName(), ItemType.MATERIAL, TransactionType.USE_MATERIAL,
                        entry.getValue(), material.getPrice(), crop.getName(), 0.0, ""));
            }
            return entries;
        });
        budget.bindToCrop(crop.getId());
        recorded.forEach(this::notifyObservers);
    }

    /** Binds a budget to its crop and saves it for later sales and reports. */
    public void saveBudget(CropBudget budget) {
        if (budget == null) throw new IllegalArgumentException("Crop budget is required.");

        String cropId = findItem(budget.getCropName(), ItemType.CROP).getId();
        CropBudget savedBudget = budget.copy();
        savedBudget.bindToCrop(cropId);
        
        commit(() -> {
            budgets.put(savedBudget.getId(), savedBudget);
            return null;
        });
        budget.bindToCrop(cropId);
    }

    /** Records a stock operation that has no profit estimate or pricing label. */
    private StockTransaction record(String itemName, ItemType requiredItemType,
                                    TransactionType type, int quantity, double unitPrice,
                                    String relatedCropName) {
        return record(itemName, requiredItemType, type, quantity, unitPrice,
                relatedCropName, 0.0, "");
    }

    /** Applies a stock operation, persists it, and notifies transaction observers. */
    private StockTransaction record(String itemName, ItemType requiredItemType,
                                    TransactionType type, int quantity, double unitPrice,
                                    String relatedCropName, Double profit, String strategyName) {
        StockTransaction transaction = commit(() -> recordInternal(itemName, requiredItemType,
                type, quantity, unitPrice, relatedCropName, profit, strategyName));
        notifyObservers(transaction);
        return transaction;
    }

    private StockTransaction recordInternal(String itemName, ItemType requiredItemType,
                                            TransactionType type, int quantity, double unitPrice,
                                            String relatedCropName, Double profit, String strategyName) {
        InventoryItem item = findItem(itemName, requiredItemType);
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
        return txn;
    }

    /** Creates a unique inventory item, registers it, and saves active inventory. */
    private void addInventoryItem(String name, ItemType type, int startingQuantity,
                                  String unit, double unitPrice) {
        commit(() -> {
            String key = keyFor(name, type);
            if (inventory.containsKey(key)) {
                throw new IllegalArgumentException("Item already exists: " + name);
            }
            InventoryItem item = type == ItemType.CROP
                    ? factory.createCrop(name, startingQuantity, unit, unitPrice)
                    : factory.createMaterial(name, startingQuantity, unit, unitPrice);
            inventory.put(key, item);
            return null;
        });
    }

    private record StateSnapshot(Map<String, InventoryItem> inventory,
                                 Map<String, InventoryItem> archived,
                                 Map<String, CropBudget> budgets,
                                 List<StockTransaction> transactions) {}

    private StateSnapshot snapshot() {
        Map<String, InventoryItem> inventoryCopy = new LinkedHashMap<>();
        inventory.forEach((key, item) -> inventoryCopy.put(key, item.copy()));
        Map<String, InventoryItem> archivedCopy = new LinkedHashMap<>();
        archived.forEach((key, item) -> archivedCopy.put(key, item.copy()));
        Map<String, CropBudget> budgetCopy = new LinkedHashMap<>();
        budgets.forEach((key, budget) -> budgetCopy.put(key, budget.copy()));
        return new StateSnapshot(inventoryCopy, archivedCopy, budgetCopy, List.copyOf(transactions));
    }

    private void restore(StateSnapshot previous) {
        inventory.clear();
        inventory.putAll(previous.inventory());
        archived.clear();
        archived.putAll(previous.archived());
        budgets.clear();
        budgets.putAll(previous.budgets());
        transactions.clear();
        transactions.addAll(previous.transactions());
        factory = new ItemFactory();
        inventory.values().forEach(factory::register);
    }

    private <T> T commit(Supplier<T> change) {
        StateSnapshot previous = snapshot();
        try {
            T result = change.get();
            if (store != null) {
                store.saveState(new ArrayList<>(inventory.values()), new ArrayList<>(archived.values()),
                        List.copyOf(transactions), new ArrayList<>(budgets.values()));
            }
            return result;
        } catch (RuntimeException error) {
            restore(previous);
            throw error;
        }
    }

    private void notifyObservers(StockTransaction transaction) {
        InventoryItem item = findItem(transaction.itemName(),
                transaction.type() == TransactionType.USE_MATERIAL || transaction.type() == TransactionType.BUY
                        ? ItemType.MATERIAL : ItemType.CROP);
        for (StockObserver observer : observers) {
            try {
                observer.onTransaction(transaction, item.copy());
            } catch (RuntimeException error) {
                System.err.println("Stock alert failed: " + error.getMessage());
            }
        }
    }

    /** Builds a case-insensitive lookup key from an item's name and type. */
    private static String keyFor(String itemName, ItemType type) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (type == null) throw new IllegalArgumentException("Item type is required.");
        return type.name() + ":" + itemName.trim().toLowerCase(Locale.ROOT);
    }
}
