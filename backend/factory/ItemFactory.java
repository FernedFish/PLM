package backend.factory;

import backend.inventory.InventoryItem;
import backend.inventory.ItemDescriptor;
import backend.inventory.ItemType;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class ItemFactory {

    private final Map<String, InventoryItem> registry = new LinkedHashMap<>();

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

    /** Compatibility overload for callers that track crops by piece. */
    public InventoryItem createCrop(
            String cropName,
            int startingQuantity,
            double price) {
        return createCrop(cropName, startingQuantity, "piece", price);
    }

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

    /** Compatibility overload for count-based supplies. */
    public InventoryItem createMaterial(
            String materialName,
            int startingQuantity,
            double price) {
        return createMaterial(materialName, startingQuantity, "piece", price);
    }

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

    public void register(InventoryItem item) {
        if (item == null) throw new IllegalArgumentException("Item is required.");
        String key = keyFor(item.getName(), item.getType());
        if (registry.containsKey(key)) throw new IllegalArgumentException("Item already exists: " + item.getName());
        registry.put(key, item);
    }

    public void remove(String name, ItemType type) {
        registry.remove(keyFor(name, type));
    }

    public boolean exists(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }

        String normalizedName = name.trim().toLowerCase(Locale.ROOT);
        return registry.values().stream()
                .anyMatch(item -> item.getName().toLowerCase(Locale.ROOT)
                        .equals(normalizedName));
    }

    public boolean exists(String name, ItemType type) {
        if (name == null || name.isBlank() || type == null) {
            return false;
        }

        return registry.containsKey(keyFor(name, type));
    }

    // returns key-value pair of item and its type
    private static String keyFor(String name, ItemType type) {
        return type.name() + ":" + name.trim().toLowerCase(Locale.ROOT);
    }
}
