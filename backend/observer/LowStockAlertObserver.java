package backend.observer;

import backend.inventory.InventoryItem;
import backend.transaction.StockTransaction;
import backend.transaction.TransactionType;

import java.util.function.Consumer;

public class LowStockAlertObserver implements StockObserver {

    private final int lowStockThreshold;
    private final Consumer<String> alertSink;   // where the alert text goes (console, GUI, ...)

    // Old behaviour: print to the console.
    public LowStockAlertObserver(int lowStockThreshold) {
        this(lowStockThreshold, message -> System.out.println(" [LOW STOCK ALERT] " + message));
    }

    // New: let the caller decide what to do with the message (e.g. show it in the GUI).
    public LowStockAlertObserver(int lowStockThreshold, Consumer<String> alertSink) {
        if (alertSink == null) {
            throw new IllegalArgumentException("Alert sink is required.");
        }

        this.lowStockThreshold = lowStockThreshold;
        this.alertSink = alertSink;
    }

    @Override
    public void onTransaction(StockTransaction transaction, InventoryItem item) {
        // Only care if we just sold something
        if (transaction.type() == TransactionType.SELL) {
            if (item.getCurrentQuantity() <= lowStockThreshold) {
                alertSink.accept(item.getName() + " is running low! Only "
                                 + item.getCurrentQuantity() + " left.");
            }
        }
    }
}
