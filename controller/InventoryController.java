package controller;

import backend.inventory.InventoryItem;
import backend.inventory.ItemType;
import backend.transaction.BuySellService;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The glue between the Inventory screens and BuySellService.
 * No JavaFX. Turns typed text into numbers and exceptions into messages.
 */
public final class InventoryController {

    /** A read-only copy of an item, so the screen can never change the real one. */
    public record ItemRow(
            String name,
            ItemType type,
            int quantity,
            int startingQuantity,
            double price,
            String unit) {

        public String selectionKey() { return name + " [" + type + "]"; }

        public String describe() {
            return String.format(
                    "%s  (%s)%nIn stock: %d %s%nStarted at: %d%nPrice per unit: ₱%.2f",
                    name, type, quantity, unit, startingQuantity, price);
        }
    }

    /** What the screen shows after the user presses a button. */
    public record Result(boolean success, String message, List<String> alerts) {
        public Result(boolean success, String message) { this(success, message, List.of()); }
    }

    private final BuySellService service;

    public InventoryController(BuySellService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service is required.");
        }

        this.service = service;
    }

    // ----- reads for the screen -----

    public List<ItemRow> items() {
        return rows(service.getAllItems());
    }

    public List<ItemRow> crops() {
        return rowsOfType(ItemType.CROP);
    }

    public List<ItemRow> materials() {
        return rowsOfType(ItemType.MATERIAL);
    }

    public Optional<ItemRow> find(String itemName) {
        try {
            return items().stream().filter(row -> row.selectionKey().equals(itemName)).findFirst();
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public List<backend.calculator.CropBudget> budgets(String crop) {
        return crop == null ? List.of() : service.getBudgetsForCrop(crop);
    }

    public Result harvest(String crop, String quantityText) {
        try {
            service.harvestCrop(crop, parseQuantity(quantityText));
            return new Result(true, "Harvest recorded and crop stock updated.");
        } catch (IllegalArgumentException | IllegalStateException e) { return new Result(false, e.getMessage()); }
    }

    public Result useMaterial(String material, String quantityText, backend.calculator.CropBudget budget) {
        try {
            service.useMaterialForCrop(material, parseQuantity(quantityText), budget);
            var item = service.getInventoryItem(material, ItemType.MATERIAL);
            List<String> alerts = item.getCurrentQuantity() <= 10
                    ? List.of(item.getName() + " is running low: " + item.getCurrentQuantity() + " " + item.getUnit() + " left.") : List.of();
            return new Result(true, "Material stock reduced and crop budget updated.", alerts);
        } catch (IllegalArgumentException | IllegalStateException e) { return new Result(false, e.getMessage()); }
    }

    // ----- actions -----

    public Result addCrop(String name, String quantityText, String priceText,
                          String unit) {
        try {
            int quantity = parseQuantity(quantityText);
            double price = parsePrice(priceText);

            service.addCrop(name, quantity, unit, price);

            return new Result(true, "Added " + name.trim()
                    + " with " + quantity + " " + unit + " in stock at ₱"
                    + String.format("%.2f", price) + " each.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return new Result(false, e.getMessage());
        }
    }

    public Result addMaterial(String name, String quantityText, String priceText, String unit) {
        try {
            int quantity = parseQuantity(quantityText);
            double price = parsePrice(priceText);

            service.addMaterial(name, quantity, unit, price);

            return new Result(true, "Added material " + name.trim()
                    + " with " + quantity + " " + unit + " in stock at ₱"
                    + String.format("%.2f", price) + " each.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return new Result(false, e.getMessage());
        }
    }

    public Result updatePrice(String name, String priceText) {
        try {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Please choose an item.");
            }

            double price = parsePrice(priceText);

            ItemRow selected = find(name).orElseThrow(() -> new IllegalArgumentException("Choose an item."));
            service.updatePrice(selected.name(), selected.type(), price);

            return new Result(true, name + " is now priced at ₱"
                    + String.format("%.2f", price) + " per unit.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return new Result(false, e.getMessage());
        }
    }

    public Result delete(String name) {
        try {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Please choose an item.");
            }

            ItemRow selected = find(name).orElseThrow(() -> new IllegalArgumentException("Choose an item."));
            service.deleteItem(selected.name(), selected.type());

            return new Result(true, "Archived " + name.trim() + ".");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return new Result(false, e.getMessage());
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

    // ----- helpers -----

    private List<ItemRow> rows(List<InventoryItem> source) {
        List<ItemRow> rows = new ArrayList<>();

        for (InventoryItem item : source) {
            rows.add(toRow(item));
        }

        return rows;
    }

    private List<ItemRow> rowsOfType(ItemType type) {
        List<ItemRow> rows = new ArrayList<>();

        for (InventoryItem item : service.getAllItems()) {
            if (item.getType() == type) {
                rows.add(toRow(item));
            }
        }

        return rows;
    }

    private static ItemRow toRow(InventoryItem item) {
        return new ItemRow(item.getName(), item.getType(),
                           item.getCurrentQuantity(), item.getStartingQuantity(),
                           item.getPrice(), item.getUnit());
    }
}
