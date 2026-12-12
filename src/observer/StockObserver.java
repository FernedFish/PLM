package src.observer;

import src.inventory.InventoryItem;
import src.transaction.StockTransaction;

public interface StockObserver {
    void onTransaction(StockTransaction transaction, InventoryItem item);
}
