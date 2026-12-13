package tests.inventory;

import org.junit.jupiter.api.Test;
import src.calculator.CropBudget;
import src.inventory.InventoryItem;
import src.inventory.ItemType;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainValidationTest {
    @Test
    void inventoryRejectsNonFinitePrices() {
        assertThrows(IllegalArgumentException.class,
                () -> new InventoryItem("Rice", ItemType.CROP, 1, "kg", Double.NaN));
        var item = new InventoryItem("Rice", ItemType.CROP, 1, "kg", 10);
        assertThrows(IllegalArgumentException.class, () -> item.setPrice(Double.POSITIVE_INFINITY));
    }

    @Test
    void budgetRejectsNonFiniteCostsYieldAndMaterials() {
        var budget = new CropBudget("Rice");
        assertThrows(IllegalArgumentException.class, () -> budget.setLaborCost(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> budget.setExpectedYield(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class,
                () -> budget.addMaterial("Fertilizer", Double.NaN, "kg", 4));
        assertThrows(IllegalArgumentException.class,
                () -> budget.addMaterial("Fertilizer", 1, "kg", Double.NEGATIVE_INFINITY));
    }
}
