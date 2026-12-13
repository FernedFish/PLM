package tests.transaction;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import src.inventory.ItemType;
import src.storage.CsvStore;
import src.transaction.BuySellService;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
