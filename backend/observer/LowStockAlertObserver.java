package backend.observer;

import backend.inventory.InventoryItem;
import backend.transaction.StockTransaction;
import backend.transaction.TransactionType;
import java.util.function.Consumer;

public class LowStockAlertObserver implements StockObserver {

    private final int lowStockThreshold;
    private final Consumer<String> alert;

    public LowStockAlertObserver(int lowStockThreshold) {
        this(lowStockThreshold, System.out::println);
    }

    public LowStockAlertObserver(int lowStockThreshold, Consumer<String> alert) {
        if (lowStockThreshold < 0 || alert == null) {
            throw new IllegalArgumentException("A nonnegative threshold and alert handler are required.");
        }
        this.lowStockThreshold = lowStockThreshold;
        this.alert = alert;
    }

    @Override
    public void onTransaction(StockTransaction transaction, InventoryItem item) {
        if ((transaction.type() == TransactionType.SELL
                || transaction.type() == TransactionType.USE_MATERIAL)
                && item.getCurrentQuantity() <= lowStockThreshold) {
            alert.accept(item.getName() + " is running low: "
                    + item.getCurrentQuantity() + " " + item.getUnit() + " left.");
        }
    }
}
