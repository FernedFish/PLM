package backend.inventory;

public final class InventoryItem {

    private final String name;
    private final ItemType type;
    private final String unit;
    private final int startingQuantity;
    private int currentQuantity;
    private double price;

    public InventoryItem(
            String name,
            ItemType type,
            int startingQuantity,
            String unit,
            double price) {

        checkItem(name, type, startingQuantity, unit, price);

        this.name = name.trim();
        this.type = type;
        this.unit = unit.trim();
        this.startingQuantity = startingQuantity;
        this.currentQuantity = startingQuantity;
        this.price = price;
    }

    /** Keeps existing callers working with a count-based unit. */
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

        if (price < 0) {
            throw new IllegalArgumentException(
                    "Price cannot be negative.");
        }

    }
}
