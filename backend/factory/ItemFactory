package backend.factory;

import backend.inventory.InventoryItem;
import backend.inventory.ItemDescriptor;
import backend.inventory.ItemType;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ItemFactory {
    private final Map<String, InventoryItem> registry = new LinkedHashMap<>();

    public InventoryItem createCrop(String cropName, int startingQuantity) {
        return create(new ItemDescriptor(cropName, ItemType.CROP), startingQuantity);
    }

    public InventoryItem createMaterial(String materialName, int startingQuantity) {
        return create(new ItemDescriptor(materialName, ItemType.Material), startingQuantity);
    }

    public InventoryItem create(ItemDescriptor descriptor, int startingQuantity) {
        if (descriptor == null) {
            throw new IllegalArgumentException("Item descriptor is required.");
        }
        String key = descriptor.name().trim().toLowerCase();
        if (registry.containsKey(key)) {
            throw new IllegalArgumentException("Item already exists: " + descriptor.name());
        }
        InventoryItem item = new InventoryItem(descriptor.name(), startingQuantity);
        registry.put(key, item);
        return item;
    }
    public boolean exists(String name) {
        return registry.containsKey(name.trim().toLowerCase());
    }
}
