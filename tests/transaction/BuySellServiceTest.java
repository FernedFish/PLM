package tests.transaction;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import src.calculator.CropBudget;
import src.inventory.ItemType;
import src.storage.CsvStore;
import src.transaction.BuySellService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuySellServiceTest {
    @TempDir
    Path dataDirectory;

    @Test
    void saleWithoutBudgetPersistsStockAndLeavesProfitUnknown() {
        var service = new BuySellService(new CsvStore(dataDirectory));
        service.addCrop("Rice", 10, "kg", 30);

        var sale = service.sellCrop("Rice", 2, 20);

        assertEquals(8, service.getInventoryItem("Rice", ItemType.CROP).getCurrentQuantity());
        assertEquals(40, sale.getTotalAmount());
        assertNull(sale.netProfit());

        var reloaded = new BuySellService(new CsvStore(dataDirectory));
        assertEquals(8, reloaded.getInventoryItem("Rice", ItemType.CROP).getCurrentQuantity());
        assertEquals(1, reloaded.getTransactions().size());
        assertNull(reloaded.getTransactions().get(0).netProfit());
    }

    @Test
    void rejectedSaleDoesNotChangeStockOrHistory() {
        var service = new BuySellService();
        service.addCrop("Rice", 10, "kg", 30);

        assertThrows(IllegalStateException.class, () -> service.sellCrop("Rice", 11, 20));

        assertEquals(10, service.getInventoryItem("Rice", ItemType.CROP).getCurrentQuantity());
        assertEquals(0, service.getTransactions().size());
    }

    @Test
    void archivedCropStillAppearsInSalesReportAfterReload() {
        var service = new BuySellService(new CsvStore(dataDirectory));
        service.addCrop("Corn", 12, "kg", 10);
        service.sellCrop("Corn", 3, 15);
        service.deleteItem("Corn", ItemType.CROP);

        var reloaded = new BuySellService(new CsvStore(dataDirectory));
        var report = src.trend.CropTrend.analyze(
                reloaded.getReportingItems(), reloaded.getTransactions());

        assertEquals(3, report.crops().get(0).sold());
        assertEquals(45, report.crops().get(0).revenue());
    }

    @Test
    void failedBudgetSaveKeepsStockAndBudgetUnchanged() throws IOException {
        var service = new BuySellService(new CsvStore(dataDirectory));
        service.addCrop("Rice", 10, "kg", 30);
        service.addMaterial("Fertilizer", 5, "kg", 4);
        var budget = new CropBudget("Rice");
        budget.addMaterial(service.getInventoryItem("Fertilizer", ItemType.MATERIAL), 2);

        Path blockedJournal = Files.createDirectory(dataDirectory.resolve(".pending-state"));
        try {
            assertThrows(UncheckedIOException.class, () -> service.saveBudgetWithMaterialUse(budget));
        } finally {
            Files.delete(blockedJournal);
        }

        assertTrue(service.getBudgets().isEmpty());
        assertTrue(service.getTransactions().isEmpty());
        assertEquals(5, service.getInventoryItem("Fertilizer", ItemType.MATERIAL).getCurrentQuantity());

        var reloaded = new BuySellService(new CsvStore(dataDirectory));
        assertTrue(reloaded.getBudgets().isEmpty());
        assertTrue(reloaded.getTransactions().isEmpty());
        assertEquals(5, reloaded.getInventoryItem("Fertilizer", ItemType.MATERIAL).getCurrentQuantity());
    }

    @Test
    void returnedItemsAndBudgetsCannotChangeSavedState() {
        var service = new BuySellService();
        service.addCrop("Rice", 10, "kg", 30);
        var returnedItem = service.getInventoryItem("Rice", ItemType.CROP);
        returnedItem.removeStock(3);
        returnedItem.setPrice(99);

        var budget = new CropBudget("Rice");
        budget.setLaborCost(10);
        budget.setExpectedYield(10);
        budget.setRetailPrice(20);
        budget.setWholesalePrice(15);
        service.saveBudget(budget);
        budget.setLaborCost(100);
        var returnedBudget = service.getBudgetsForCrop("Rice").get(0);
        returnedBudget.setLaborCost(200);

        assertEquals(10, service.getInventoryItem("Rice", ItemType.CROP).getCurrentQuantity());
        assertEquals(30, service.getInventoryItem("Rice", ItemType.CROP).getPrice());
        assertEquals(10, service.getBudgets().get(0).getLaborCost());
        assertEquals(19, service.sellCrop("Rice", 1, 20, returnedBudget).netProfit());
    }

    @Test
    void interruptedCsvProjectionIsReplayedOnStartup() throws IOException {
        var service = new BuySellService(new CsvStore(dataDirectory));
        service.addCrop("Rice", 10, "kg", 30);
        service.addMaterial("Fertilizer", 5, "kg", 4);
        var budget = new CropBudget("Rice");
        budget.addMaterial(service.getInventoryItem("Fertilizer", ItemType.MATERIAL), 2);
        service.saveBudgetWithMaterialUse(budget);

        List<String> files = List.of("items.csv", "archived_items.csv", "transactions.csv", "budgets.csv");
        StringBuilder journal = new StringBuilder();
        for (String file : files) {
            String content = Files.readString(dataDirectory.resolve(file));
            journal.append(file).append('\t').append(Base64.getEncoder()
                    .encodeToString(content.getBytes(StandardCharsets.UTF_8))).append('\n');
        }
        Files.writeString(dataDirectory.resolve(".pending-state"), journal);
        Files.writeString(dataDirectory.resolve("items.csv"), "interrupted write");
        Files.writeString(dataDirectory.resolve("transactions.csv"), "interrupted write");

        var reloaded = new BuySellService(new CsvStore(dataDirectory));
        assertEquals(3, reloaded.getInventoryItem("Fertilizer", ItemType.MATERIAL).getCurrentQuantity());
        assertEquals(1, reloaded.getBudgets().size());
        assertEquals(1, reloaded.getTransactions().size());
        assertTrue(Files.notExists(dataDirectory.resolve(".pending-state")));
    }

    @Test
    void materialUseUpdatesSavedBudgetAndStockTogether() {
        var service = new BuySellService(new CsvStore(dataDirectory));
        service.addCrop("Rice", 10, "kg", 30);
        service.addMaterial("Fertilizer", 5, "kg", 4);
        service.saveBudget(new CropBudget("Rice"));
        var selectedBudget = service.getBudgetsForCrop("Rice").get(0);

        service.useMaterialForCrop("Fertilizer", 2, selectedBudget);

        var reloaded = new BuySellService(new CsvStore(dataDirectory));
        assertEquals(3, reloaded.getInventoryItem("Fertilizer", ItemType.MATERIAL).getCurrentQuantity());
        assertEquals(8, reloaded.getBudgetsForCrop("Rice").get(0).getMaterialCost());
        assertEquals(1, reloaded.getTransactions().size());
    }
}
