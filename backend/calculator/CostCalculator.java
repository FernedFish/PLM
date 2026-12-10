package backend.calculator;

// Calculates cost to grow, revenue, profit, break-even price and break-even yield.
public class CostCalculator {

    private final ProfitStrategy strategy;

    public CostCalculator(ProfitStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy is required.");
        }

        this.strategy = strategy;
    }

    // Calculates the total cost of growing the crop.
    public double getTotalCost(CropBudget budget) {

        return budget.getMaterialCost()
                + budget.getLaborCost()
                + budget.getWaterCost()
                + budget.getOtherCost();
    }

    // Calculates the break-even selling price per unit.
    public double getBreakEvenPrice(CropBudget budget) {

        if (budget.getExpectedYield() <= 0) {
            throw new IllegalStateException(
                    "Expected yield must be greater than zero."
            );
        }

        return getTotalCost(budget)
                / budget.getExpectedYield();
    }

    // How many units must be sold at the chosen price to cover the total cost.
    public double getBreakEvenYield(CropBudget budget) {

        double sellingPrice = strategy.getSellingPrice(budget);

        if (sellingPrice <= 0) {
            return 0;
        }

        return getTotalCost(budget) / sellingPrice;
    }

    // Calculates all results.
    public CalculationResult calculate(CropBudget budget) {

        if (budget == null) {
            throw new IllegalArgumentException(
                    "Crop budget is required."
            );
        }

        if (budget.getExpectedYield() <= 0) {
            throw new IllegalStateException(
                    "Expected yield must be greater than zero."
            );
        }

        double materialCost = budget.getMaterialCost();

        double totalCost = getTotalCost(budget);

        double expectedYield = budget.getExpectedYield();

        // Strategy chooses either retail or wholesale price.
        double sellingPrice = strategy.getSellingPrice(budget);

        double revenue = sellingPrice * expectedYield;

        double profit = revenue - totalCost;

        double breakEvenPrice = getBreakEvenPrice(budget);

        double breakEvenYield = getBreakEvenYield(budget);

        return new CalculationResult(
                budget.getCropName(),
                materialCost,
                budget.getLaborCost(),
                budget.getWaterCost(),
                budget.getOtherCost(),
                totalCost,
                revenue,
                profit,
                breakEvenPrice,
                expectedYield,
                sellingPrice,
                breakEvenYield
        );
    }
}
