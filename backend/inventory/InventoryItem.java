package backend.inventory;

import java.time.LocalDate;

public final class InventoryItem {

    private final String name;
    private final ItemType type;
    private final int startingQuantity;
    private int currentQuantity;
    private double price;
    private final String unit;
    private final LocalDate receivedOn;

    public InventoryItem(
            String name,
            ItemType type,
            int startingQuantity,
            double price) {

        this(name, type, startingQuantity, price, "kg", LocalDate.now());
    }

    public InventoryItem(
            String name,
            ItemType type,
            int startingQuantity,
            double price,
            String unit,
            LocalDate receivedOn) {

        checkItem(name, type, startingQuantity, price);

        this.name = name.trim();
        this.type = type;
        this.startingQuantity = startingQuantity;
        this.currentQuantity = startingQuantity;
        this.price = price;
        this.unit = (unit == null || unit.isBlank()) ? "kg" : unit.trim();
        this.receivedOn = receivedOn == null ? LocalDate.now() : receivedOn;
    }

    public String getName() {
        return name;
    }

    public ItemType getType() {
        return type;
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

    public String getUnit() {
        return unit;
    }

    public LocalDate getReceivedOn() {
        return receivedOn;
    }

    public void addStock(int quantity) {
        requirePositiveQuantity(quantity);
        currentQuantity += quantity;
    }

    public void removeStock(int quantity) {
        requirePositiveQuantity(quantity);

        if (quantity > currentQuantity) {
            throw new IllegalStateException(
                    "Not enough " + name + " in stock.");
        }

        currentQuantity -= quantity;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException(
                    "Price cannot be negative.");
        }

        this.price = price;
    }

    private static void requirePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }
    }

    // helper function in validating the components of the CROP
    private static void checkItem(String name, ItemType type, int startingQuantity, double price ) {
        
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Item name is required.");
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Item type is required.");
        }

        if (startingQuantity < 0) {
            throw new IllegalArgumentException(
                    "Starting quantity cannot be negative.");
        }

        if (price < 0) {
            throw new IllegalArgumentException(
                    "Price cannot be negative.");
        }

    }
}
