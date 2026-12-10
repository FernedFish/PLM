package controller;

import backend.calculator.CalculationResult;
import backend.calculator.CostCalculator;
import backend.calculator.CropBudget;
import backend.calculator.ProfitStrategy;
import backend.calculator.RetailProfitStrategy;
import backend.calculator.WholeSaleProfitStrategy;

import java.util.List;
import backend.transaction.BuySellService;

/**
 * The glue between the Cost Calculator screen and the calculator package.
 * Keeps the last successful calculation as a draft for explicit saving.
 * The screen owns the form; this controller validates it and calculates results.
 */
public final class CalculatorController {
    private final BuySellService service;
    private CropBudget draft;
    public CalculatorController(BuySellService service) { this.service = java.util.Objects.requireNonNull(service); }
    public void saveDraft() {
        if (draft == null) throw new IllegalStateException("Calculate a budget first.");
        service.saveBudget(draft);
    }
    public void clearDraft() { draft = null; }


    /** One material line in the draft budget. */
    public record Material(String name, double quantity, double price) {}

    /** Everything the screen needs to show, or an error message. */
    public record Result(boolean success, String message, CalculationResult value, double expectedYield, double sellingPrice) {}

    public Result calculate(String cropName,
                            List<Material> materials,
                            String laborText,
                            String waterText,
                            String otherText,
                            String yieldText,
                            String retailText,
                            String wholesaleText,
                            boolean useRetail) {
        draft = null;
        try {
            CropBudget budget = new CropBudget(cropName);

            for (Material material : materials) {
                budget.addMaterial(material.name(), material.quantity(), material.price());
            }

            budget.setLaborCost(parseMoney(laborText, "Labor cost"));
            budget.setWaterCost(parseMoney(waterText, "Water cost"));
            budget.setOtherCost(parseMoney(otherText, "Other cost"));
            budget.setExpectedYield(parseYield(yieldText));
            budget.setRetailPrice(parseMoney(retailText, "Retail price"));
            budget.setWholesalePrice(parseMoney(wholesaleText, "Wholesale price"));

            ProfitStrategy strategy = useRetail
                    ? new RetailProfitStrategy()
                    : new WholeSaleProfitStrategy();

            CalculationResult value = new CostCalculator(strategy).calculate(budget);

            draft = budget;
            return new Result(true, null, value, budget.getExpectedYield(), strategy.getSellingPrice(budget));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return new Result(false, e.getMessage(), null, 0, 0);
        }
    }

    // Blank means zero: labor, water and other costs are optional.
    private static double parseMoney(String text, String label) {
        String clean = clean(text);

        if (clean.isEmpty()) {
            return 0;
        }

        try {
            double value = Double.parseDouble(clean);

            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }

            return value;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private static double parseYield(String text) {
        String clean = clean(text);

        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Expected yield is required.");
        }

        try {
            double value = Double.parseDouble(clean);

            if (!Double.isFinite(value) || value <= 0) {
                throw new NumberFormatException();
            }

            return value;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected yield must be greater than zero.");
        }
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim().replace(",", "");
    }
}
