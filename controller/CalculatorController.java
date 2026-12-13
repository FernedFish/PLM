package controller;

import src.calculator.CalculationResult;
import src.calculator.CostCalculator;
import src.calculator.CropBudget;
import src.calculator.ProfitStrategy;
import src.calculator.RetailProfitStrategy;
import src.calculator.WholeSaleProfitStrategy;

import java.util.List;
import src.transaction.BuySellService;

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
        return draft.getMaterials().stream().map(m -> service.getInventoryItem(m.name(), src.inventory.ItemType.MATERIAL))
                .filter(i -> i.getCurrentQuantity() <= 10).map(i -> i.getName() + " is running low: " + i.getCurrentQuantity() + " " + i.getUnit() + " left.").distinct().toList();
    }
    public void clearDraft() { draft = null; }
    public List<src.inventory.InventoryItem> crops() {
        return service.getAllItems().stream().filter(i -> i.getType() == src.inventory.ItemType.CROP).toList();
    }
    public List<src.inventory.InventoryItem> materials() {
        return service.getAllItems().stream().filter(i -> i.getType() == src.inventory.ItemType.MATERIAL).toList();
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
            service.getInventoryItem(budget.getCropName(), src.inventory.ItemType.CROP);

            for (Material material : materials) {
                var item = service.getInventoryItem(material.name(), src.inventory.ItemType.MATERIAL);
                if (material.quantity() != Math.rint(material.quantity()) || material.quantity() > Integer.MAX_VALUE)
                    throw new IllegalArgumentException("Material quantity must be a whole number.");
                budget.addMaterial(item, material.quantity());
            }

            budget.setLaborCost(NumberParser.money(laborText, "Labor cost"));
            budget.setWaterCost(NumberParser.money(waterText, "Water cost"));
            budget.setOtherCost(NumberParser.money(otherText, "Other cost"));
            budget.setExpectedYield(NumberParser.positiveNumber(yieldText, "Expected yield"));
            budget.setRetailPrice(NumberParser.positiveNumber(retailText, "Retail price"));
            budget.setWholesalePrice(NumberParser.positiveNumber(wholesaleText, "Wholesale price"));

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

}
