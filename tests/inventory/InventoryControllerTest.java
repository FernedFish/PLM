package tests.inventory;

import controller.InventoryController;
import org.junit.jupiter.api.Test;
import src.inventory.ItemType;
import src.transaction.BuySellService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryControllerTest {
    @Test
    void invalidInputsLeaveInventoryUnchanged() {
        var service = new BuySellService();
        var inventory = new InventoryController(service);

        assertFalse(inventory.addCrop("Rice", "0", "10", "kg").success());
        assertFalse(inventory.addCrop("Rice", "10", "abc", "kg").success());
        assertFalse(inventory.addMaterial("Seeds", "-1", "5", "piece").success());
        assertTrue(service.getAllItems().isEmpty());
    }

    @Test
    void cropAndMaterialCanShareAName() {
        var service = new BuySellService();
        var inventory = new InventoryController(service);

        assertTrue(inventory.addCrop("Rice", "10", "30", "kg").success());
        assertTrue(inventory.addMaterial("Rice", "4", "2", "kg").success());

        assertEquals(10, service.getInventoryItem("Rice", ItemType.CROP).getCurrentQuantity());
        assertEquals(4, service.getInventoryItem("Rice", ItemType.MATERIAL).getCurrentQuantity());
    }
}
