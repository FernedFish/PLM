package controller;

import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.transaction.BuySellService;
import backend.transaction.StockTransaction;
import backend.transaction.TransactionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * The glue between the Buy & Sell screen and BuySellService.
 *
 * It contains NO JavaFX code, so it can be tested without opening a window.
 * Its job: turn the text the user typed into numbers, call the backend,
 * and turn any exception into a message the screen can show.
 */
public final class BuySellController {

    /** A read-only copy of an inventory item, so the screen can never change the real one. */
    public record ItemRow(String name, ItemType type, int quantity, double price) {}

    /** What the screen shows after the user presses BUY or SELL. */
    public record Result(boolean success, String message, List<String> alerts) {}

    private final BuySellService service;
    private final List<String> pendingAlerts = new ArrayList<>();

    public BuySellController(BuySellService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service is required.");
        }

        this.service = service;
    }

    /** Receives alerts from the observer while a transaction is being processed. */
    public void collectAlert(String message) {
        pendingAlerts.add(message);
    }

    // ----- reads for the screen -----

    public List<ItemRow> items() {
        List<ItemRow> rows = new ArrayList<>();

        for (InventoryItem item : service.getAllItems()) {
            // Materials live in the same inventory, but you only trade crops here.
            if (item.getType() == ItemType.CROP) {
                rows.add(toRow(item));
            }
        }

        return rows;
    }

    public Optional<ItemRow> find(String itemName) {
        try {
            return Optional.of(toRow(service.getInventoryItem(itemName)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** Newest transaction first. StockTransaction is an immutable record, so it is safe to share. */
    public List<StockTransaction> history() {
        List<StockTransaction> copy = new ArrayList<>(service.getTransactions());
        Collections.reverse(copy);
        return copy;
    }

    // ----- actions -----

    public Result buy(String itemName, String quantityText, String priceText) {
        return submit(TransactionType.BUY, itemName, quantityText, priceText);
    }

    public Result sell(String itemName, String quantityText, String priceText) {
        return submit(TransactionType.SELL, itemName, quantityText, priceText);
    }

    private Result submit(TransactionType type, String itemName,
                          String quantityText, String priceText) {

        pendingAlerts.clear();   // only keep alerts caused by THIS action

        try {
            if (itemName == null || itemName.isBlank()) {
                throw new IllegalArgumentException("Please choose an item.");
            }

            int quantity = parseQuantity(quantityText);
            double price = parsePrice(priceText);

            StockTransaction txn = (type == TransactionType.BUY)
                    ? service.buy(itemName, quantity, price)
                    : service.sell(itemName, quantity, price);

            int left = service.getInventoryItem(itemName).getCurrentQuantity();
            String verb = (type == TransactionType.BUY) ? "Bought" : "Sold";

            String message = String.format(
                    "%s %d x %s at ₱%.2f each (₱%.2f total). Stock left: %d.",
                    verb, txn.quantity(), txn.cropName(),
                    txn.unitPrice(), txn.getTotalAmount(), left);

            return new Result(true, message, List.copyOf(pendingAlerts));

        } catch (IllegalArgumentException | IllegalStateException e) {
            // The backend already writes readable messages, e.g. "Not enough Rice in stock."
            return new Result(false, e.getMessage(), List.of());
        }
    }

    // ----- turning text into numbers -----

    private static int parseQuantity(String text) {
        try {
            return Integer.parseInt(clean(text));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number.");
        }
    }

    private static double parsePrice(String text) {
        try {
            double value = Double.parseDouble(clean(text));

            // "NaN" and "Infinity" parse fine but would pass the backend's "< 0" check.
            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }

            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a valid number.");
        }
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim().replace(",", "");
    }

    private static ItemRow toRow(InventoryItem item) {
        return new ItemRow(item.getName(), item.getType(),
                           item.getCurrentQuantity(), item.getPrice());
    }
}
