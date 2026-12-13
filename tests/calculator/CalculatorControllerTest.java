package tests.calculator;

import controller.CalculatorController;
import org.junit.jupiter.api.Test;
import src.inventory.ItemType;
import src.transaction.BuySellService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculatorControllerTest {
    @Test
    void previewDoesNotUseMaterialsAndSavingConsumesThemOnce() {
        var service = new BuySellService();
        service.addCrop("Rice", 100, "kg", 30);
        service.addMaterial("Fertilizer", 10, "kg", 4);
        var calculator = new CalculatorController(service);

        var result = calculator.calculate("Rice",
                List.of(new CalculatorController.Material("Fertilizer", 3, 999)),
                "10", "0", "0", "50", "20", "15", true);

        assertTrue(result.success());
        assertEquals(22, result.value().totalCost());
        assertEquals(10, service.getInventoryItem("Fertilizer", ItemType.MATERIAL).getCurrentQuantity());

        calculator.saveDraft();
        calculator.saveDraft();

        assertEquals(7, service.getInventoryItem("Fertilizer", ItemType.MATERIAL).getCurrentQuantity());
        assertEquals(1, service.getBudgets().size());
        assertEquals(1, service.getTransactions().size());
    }

    @Test
    void calculatorRejectsMisplacedCommasInCosts() {
        var service = new BuySellService();
        service.addCrop("Rice", 100, "kg", 30);
        var calculator = new CalculatorController(service);

        var invalid = calculator.calculate("Rice", List.of(),
            "1,2", "", "", "50", "20", "15", true);
        assertFalse(invalid.success());
        assertEquals("Labor cost must be a valid number.", invalid.message());

        var valid = calculator.calculate("Rice", List.of(),
            "1,200", "", "", "50", "20", "15", true);
        assertTrue(valid.success());
    }
}
