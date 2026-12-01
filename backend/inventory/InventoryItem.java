package backend.inventory;


//Mutable stock record for one crop
public final class InventoryItem {
    private final String cropName;
    private final int startingQuantity;
    private int currentQuantity;

    public InventoryItem(String cropName, int startingQuantity) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        if (startingQuantity < 0) {
            throw new IllegalArgumentException("Starting quantity cannot be negative.");
        }
        this.cropName = cropName.trim();
        this.startingQuantity = startingQuantity;
        this.currentQuantity = startingQuantity;
    }

    public String getCropName() { return cropName; }
    public int getStartingQuantity() { return startingQuantity; }
    public int getCurrentQuantity() { return currentQuantity; }

    public void addStock(int quantity) {
        requirePositiveQuantity(quantity);
        currentQuantity += quantity;
    }

    public void removeStock(int quantity) {
        requirePositiveQuantity(quantity);
        if (quantity > currentQuantity) {
            throw new IllegalStateException("Not enough " + cropName + " in stock.");
        }
        currentQuantity -= quantity;
    }

    private static void requirePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
    }
}
