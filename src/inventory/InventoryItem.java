package src.inventory;

import java.util.UUID;

public final class InventoryItem {

    private final String id;
    private final String name;
    private final ItemType type;
    private final String unit;
    private final int startingQuantity;
    private int currentQuantity;
    private double price;

    /** Restores an inventory item with its persisted ID and current stock. */
    public InventoryItem(
            String id,
            String name,
            ItemType type,
            int startingQuantity,
            int currentQuantity,
            String unit,
            double price) {

        checkItem(name, type, startingQuantity, unit, price);

        if (id == null || id.isBlank() || currentQuantity < 0) {
            throw new IllegalArgumentException("Item ID and nonnegative current quantity are required.");
        }
        this.id = id;
        this.name = name.trim();
        this.type = type;
        this.unit = unit.trim();
        this.startingQuantity = startingQuantity;
        this.currentQuantity = currentQuantity;
        this.price = price;
    }

    /** Creates an item with a generated ID and all starting stock available. */
    public InventoryItem(String name, ItemType type, int startingQuantity,
                         String unit, double price) {
        this(UUID.randomUUID().toString(), name, type, startingQuantity,
                startingQuantity, unit, price);
    }

    /** Keeps existing callers working with a count-based(PIECE) unit. */
    public InventoryItem(
            String name,
            ItemType type,
            int startingQuantity,
            double price) {
        this(name, type, startingQuantity, "piece", price);
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public ItemType getType() {
        return type;
    }

    public String getUnit() {
        return unit;
    }

    public int getStartingQuantity() {
        return startingQuantity;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public double getPrice() {
        return price;
    }

    /** Returns a detached copy with the same identity and values. */
    public InventoryItem copy() {
        return new InventoryItem(id, name, type, startingQuantity, currentQuantity, unit, price);
    }

    /** Increases stock by a positive whole-number quantity. */
    public void addStock(int quantity) {
        requirePositiveQuantity(quantity);
        if (quantity > Integer.MAX_VALUE - currentQuantity) throw new IllegalArgumentException("Stock quantity is too large.");
        currentQuantity += quantity;
    }

    /** Decreases stock, rejecting quantities greater than the current stock. */
    public void removeStock(int quantity) {
        requirePositiveQuantity(quantity);

        if (quantity > currentQuantity) {
            throw new IllegalStateException(
                    "Not enough " + name + " in stock.");
        }

        currentQuantity -= quantity;
    }

    /** Updates the per-unit price after validating it is nonnegative. */
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Price must be a nonnegative finite number.");
        }

        this.price = price;
    }

    /** Rejects stock changes that are zero or negative. */
    private static void requirePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }
    }

    /** Helper method that validates the required item fields and initial values. */
    private static void checkItem(
            String name,
            ItemType type,
            int startingQuantity,
            String unit,
            double price) {
        
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Item name is required.");
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Item type is required.");
        }

        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException(
                    "Item unit is required.");
        }

        if (startingQuantity < 0) {
            throw new IllegalArgumentException(
                    "Starting quantity cannot be negative.");
        }

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Price must be a nonnegative finite number.");
        }
    }
}
