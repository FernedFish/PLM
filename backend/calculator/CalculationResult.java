package backend.calculator;

public record CalculationResult(

        String cropName,

        double materialCost,

        double laborCost,

        double waterCost,

        double otherCost,

        double totalCost,

        double revenue,

        double profit,

        double breakEvenPrice,

        double expectedYield,

        double sellingPrice,

        double breakEvenYield

) {}
