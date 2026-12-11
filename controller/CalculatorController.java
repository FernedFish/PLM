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
    public List<String> saveDraft() {
        if (draft == null) throw new IllegalStateException("Calculate a budget first.");
        boolean existing = service.getBudgets().stream().anyMatch(b -> b.getId().equals(draft.getId()));
        service.saveBudgetWithMaterialUse(draft);
        if (existing) return List.of();
        return draft.getMaterials().stream().map(m -> service.getInventoryItem(m.name(), backend.inventory.ItemType.MATERIAL))
                .filter(i -> i.getCurrentQuantity() <= 10).map(i -> i.getName() + " is running low: " + i.getCurrentQuantity() + " " + i.getUnit() + " left.").distinct().toList();
    }
    public void clearDraft() { draft = null; }
    public List<backend.inventory.InventoryItem> crops() {
        return service.getAllItems().stream().filter(i -> i.getType() == backend.inventory.ItemType.CROP).toList();
    }
    public List<backend.inventory.InventoryItem> materials() {
        return service.getAllItems().stream().filter(i -> i.getType() == backend.inventory.ItemType.MATERIAL).toList();
    }

    public List<CropBudget> savedBudgets() {
        return service.getBudgets();
    }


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
            // A budget can only be saved for an existing crop. Check this before
            // showing a successful calculation that cannot be saved.
            service.getInventoryItem(budget.getCropName(), backend.inventory.ItemType.CROP);

            for (Material material : materials) {
                var item = service.getInventoryItem(material.name(), backend.inventory.ItemType.MATERIAL);
                if (material.quantity() != Math.rint(material.quantity()) || material.quantity() > Integer.MAX_VALUE)
                    throw new IllegalArgumentException("Material quantity must be a whole number.");
                budget.addMaterial(item, material.quantity());
            }

            budget.setLaborCost(parseMoney(laborText, "Labor cost"));
            budget.setWaterCost(parseMoney(waterText, "Water cost"));
            budget.setOtherCost(parseMoney(otherText, "Other cost"));
            budget.setExpectedYield(parseYield(yieldText));
            budget.setRetailPrice(parsePositiveNumber(retailText, "Retail price"));
            budget.setWholesalePrice(parsePositiveNumber(wholesaleText, "Wholesale price"));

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
        return parsePositiveNumber(text, "Expected yield");
    }

    private static double parsePositiveNumber(String text, String label) {
        String clean = clean(text);

        if (clean.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }

        double value;
        try {
            value = Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
        if (value <= 0) {
            throw new IllegalArgumentException(label + " must be greater than zero.");
        }
        return value;
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim().replace(",", "");
    }
}
