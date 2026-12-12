package src.factory;

import src.inventory.InventoryItem;
import src.inventory.ItemDescriptor;
import src.inventory.ItemType;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class ItemFactory {

    private final Map<String, InventoryItem> registry = new LinkedHashMap<>();

    /** Creates and registers a crop with its supplied unit and starting details. */
    public InventoryItem createCrop(
            String cropName,
            int startingQuantity,
            String unit,
            double price) {

        return create(
                new ItemDescriptor(cropName, ItemType.CROP, unit),
                startingQuantity,
                price
        );
    }

    /** Compatibility overload for callers that track crops by PIECE. */
    public InventoryItem createCrop(
            String cropName,
            int startingQuantity,
            double price) {
        return createCrop(cropName, startingQuantity, "piece", price);
    }

    /** Creates and registers a material with its supplied unit and starting details. */
    public InventoryItem createMaterial(
            String materialName,
            int startingQuantity,
            String unit,
            double price) {

        return create(
                new ItemDescriptor(materialName, ItemType.MATERIAL, unit),
                startingQuantity,
                price
        );
    }

    /** Compatibility overload for count-based(PIECE) supplies. */
    public InventoryItem createMaterial(
            String materialName,
            int startingQuantity,
            double price) {
        return createMaterial(materialName, startingQuantity, "piece", price);
    }

    /** Creates and registers an item described by its type, name, and unit. */
    public InventoryItem create(
            ItemDescriptor descriptor,
            int startingQuantity,
            double price) {

        if (descriptor == null) {
            throw new IllegalArgumentException(
                    "Item descriptor is required."
            );
        }

        // a lookup key for an item's type and name
        String key = keyFor(descriptor.name(), descriptor.type());

        if (registry.containsKey(key)) {
            throw new IllegalArgumentException(
                    "Item already exists: " + descriptor.name()
            );
        }

        // if item doesn't exist, instantiate new item object
        InventoryItem item = new InventoryItem(
                descriptor.name(),
                descriptor.type(),
                startingQuantity,
                descriptor.unit(),
                price
        );

        registry.put(key, item);

        return item;
    }

    /** Adds an existing item to the factory registry, rejecting duplicate names and types. */
    public void register(InventoryItem item) {
        if (item == null) throw new IllegalArgumentException("Item is required.");
        String key = keyFor(item.getName(), item.getType());
        if (registry.containsKey(key)) throw new IllegalArgumentException("Item already exists: " + item.getName());
        registry.put(key, item);
    }

    /** Removes an item from the registry by its name and type. */
    public void remove(String name, ItemType type) {
        registry.remove(keyFor(name, type));
    }

    /** Checks whether any registered item has the given name. */
    public boolean exists(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }

        String normalizedName = name.trim().toLowerCase(Locale.ROOT);
        return registry.values().stream()
                .anyMatch(item -> item.getName().toLowerCase(Locale.ROOT)
                        .equals(normalizedName));
    }

    /** Checks whether a registered item matches both the name and type. */
    public boolean exists(String name, ItemType type) {
        if (name == null || name.isBlank() || type == null) {
            return false;
        }

        return registry.containsKey(keyFor(name, type));
    }

    /** Builds a case-insensitive registry key that includes the item type. */
    private static String keyFor(String name, ItemType type) {
        return type.name() + ":" + name.trim().toLowerCase(Locale.ROOT);
    }
}
