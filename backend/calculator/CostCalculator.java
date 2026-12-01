package backend.calculator;

/** Calculates the proposal's cost-per-unit and break-even figures. */
public final class CostCalculator {
    public CalculationResult calculate(CropBudget budget, double sellingPrice, int expectedYield) {
        if (budget == null) {
            throw new IllegalArgumentException("Crop budget is required.");
        }
        if (sellingPrice < 0) {
            throw new IllegalArgumentException("Selling price cannot be negative.");
        }
        if (expectedYield < 0) {
            throw new IllegalArgumentException("Expected yield cannot be negative.");
        }

        double costPerUnit = budget.totalCost() / budget.maximumInventory();
        double expectedRevenue = sellingPrice * expectedYield;
        double expectedProfit = expectedRevenue - budget.totalCost();
        double breakEvenPrice = costPerUnit;
        double breakEvenYield = sellingPrice == 0 
                                ? Double.POSITIVE_INFINITY 
                                : budget.totalCost() / sellingPrice;

        return new CalculationResult(
            budget.cropName(), 
            budget.totalCost(), 
            expectedRevenue, 
            expectedProfit,
            costPerUnit, 
            costPerUnit, 
            breakEvenYield
        );
    }
}
