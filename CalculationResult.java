package backend.calculator;

public record CalculationResult(
    String cropName,
    double totalCost,
    double expectedRevenue,
    double expectedProfit,
    double costPerUnit,
    double breakEvenPrice
) { }
