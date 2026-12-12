package src.observer;

import src.inventory.InventoryItem;
import src.transaction.StockTransaction;
import src.transaction.TransactionType;
import java.util.function.Consumer;

public class LowStockAlertObserver implements StockObserver {

    private final int lowStockThreshold;
    private final Consumer<String> alert;

    /** Creates an observer that prints alerts at or below the given stock level. */
    public LowStockAlertObserver(int lowStockThreshold) {
        this(lowStockThreshold, System.out::println);
    }

    /** Creates an observer that sends low-stock messages to the supplied handler. */
    public LowStockAlertObserver(int lowStockThreshold, Consumer<String> alert) {
        if (lowStockThreshold < 0 || alert == null) {
            throw new IllegalArgumentException("A nonnegative threshold and alert handler are required.");
        }
        this.lowStockThreshold = lowStockThreshold;
        this.alert = alert;
    }

    /** Sends an alert when a sale or material use leaves stock at the threshold. */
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
