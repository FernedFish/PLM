package backend.observer;

import backend.inventory.InventoryItem;
import backend.transaction.StockTransaction;

public class LowStockAlertObserver implements StockObserver {

    private final int lowStockThreshold;

    public LowStockAlertObserver(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    @Override
    public void onTransaction(StockTransaction transaction, InventoryItem item) {
        // Only care if we just sold something
        if (transaction.type() == backend.transaction.TransactionType.SELL) {
            if (item.getCurrentQuantity() <= lowStockThreshold) {
                System.out.println(" [LOW STOCK ALERT] " + item.getName() + 
                                   " is running low! Only " + item.getCurrentQuantity() + " left.");
            }
        }
    }
}
