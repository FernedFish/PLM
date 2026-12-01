package backend.calculator;

public record CropBudget(String cropName, double totalCost, int maximumInventory) {
    public CropBudget {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        if (totalCost < 0) {
            throw new IllegalArgumentException("Total cost cannot be negative.");
        }
        if (maximumInventory <= 0) {
            throw new IllegalArgumentException("Maximum inventory must be greater than zero.");
        }
    }
}
