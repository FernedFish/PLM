package src.calculator;

// Calculates cost to grow, revenue, profit, and break-even price.
public class CostCalculator {

    private final ProfitStrategy strategy;

    /** Creates a calculator that uses the supplied selling-price strategy. */
    public CostCalculator(ProfitStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy is required.");
        }

        this.strategy = strategy;
    }

    // Calculates the total cost of growing the crop.
    public double getTotalCost(CropBudget budget) {
        requireBudget(budget);

        return budget.getMaterialCost()
                + budget.getLaborCost()
                + budget.getWaterCost()
                + budget.getOtherCost();
    }

    // Calculates the break-even selling price per unit.
    public double getBreakEvenPrice(CropBudget budget) {
        requireBudget(budget);

        if (budget.getExpectedYield() <= 0) {
            throw new IllegalStateException(
                    "Expected yield must be greater than zero."
            );
        }

        return getTotalCost(budget)
                / budget.getExpectedYield();
    }

    /** Returns how many crop units must be sold to cover the budget's costs. */
    public double getBreakEvenYield(CropBudget budget) {
        requireBudget(budget);
        double sellingPrice = strategy.getSellingPrice(budget);
        if (!Double.isFinite(sellingPrice) || sellingPrice <= 0) {
            throw new IllegalStateException("Selling price must be greater than zero.");
        }
        return getTotalCost(budget) / sellingPrice;
    }

    // Calculates all results.
    public CalculationResult calculate(CropBudget budget) {
        requireBudget(budget);

        if (budget.getExpectedYield() <= 0) {
            throw new IllegalStateException(
                    "Expected yield must be greater than zero."
            );
        }

        double materialCost = budget.getMaterialCost();

        double totalCost = getTotalCost(budget);

        // Strategy chooses either retail or wholesale price.
        double sellingPrice = strategy.getSellingPrice(budget);
        if (!Double.isFinite(sellingPrice) || sellingPrice <= 0) {
            throw new IllegalStateException("Selling price must be greater than zero.");
        }

        double revenue =
                sellingPrice * budget.getExpectedYield();

        double profit =
                revenue - totalCost;

        double breakEvenPrice =
                getBreakEvenPrice(budget);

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
                getBreakEvenYield(budget)
        );
    }

    /** Rejects calculations that do not have a crop budget. */
    private static void requireBudget(CropBudget budget) {
        if (budget == null) {
            throw new IllegalArgumentException("Crop budget is required.");
        }
    }
}
