package backend.calculator;

public record CropBudget(String cropName, double totalCost, int maximumInventory) {
    /*
    CropBudget is the input object of the cost calculator. It stores the crop, its total cost and the max inventory
    it can hold to calculate the cost per unit which is its break-even price
    */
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
