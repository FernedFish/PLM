package backend.calculator;

public record CalculationResult (
    String cropName,
    double totalCost,
    double expectedRevenue,
    double expectedProfit,
    double costPerUnit,
    double breakEvenPrice,
    double breakEvenYield
) {
    public CalculationResult {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        if (totalCost < 0) {
            throw new IllegalArgumentException("Total cost cannot be negative.");
        }
        if (breakEvenPrice < 0) {
            throw new IllegalArgumentException("Break-even price cannot be negative.");
        }
        if (breakEvenYield < 0) {
            throw new IllegalArgumentException("Break-even yield cannot be negative.");
        }
    }
}
