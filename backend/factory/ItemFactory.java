package backend.factory;

import backend.inventory.InventoryItem;
import backend.inventory.ItemDescriptor;
import backend.inventory.ItemType;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ItemFactory {

    private final Map<String, InventoryItem> registry = new LinkedHashMap<>();

    public InventoryItem createCrop(
            String cropName,
            int startingQuantity,
            double price) {

        return create(
                new ItemDescriptor(cropName, ItemType.CROP),
                startingQuantity,
                price
        );
    }

    public InventoryItem createCrop(
            String cropName,
            int startingQuantity,
            double price,
            String unit,
            LocalDate receivedOn) {

        return create(
                new ItemDescriptor(cropName, ItemType.CROP),
                startingQuantity,
                price,
                unit,
                receivedOn
        );
    }

    public InventoryItem createMaterial(
            String materialName,
            int startingQuantity,
            double price) {

        return create(
                new ItemDescriptor(materialName, ItemType.MATERIAL),
                startingQuantity,
                price
        );
    }

    public InventoryItem createMaterial(
            String materialName,
            int startingQuantity,
            double price,
            String unit,
            LocalDate receivedOn) {

        return create(
                new ItemDescriptor(materialName, ItemType.MATERIAL),
                startingQuantity,
                price,
                unit,
                receivedOn
        );
    }

    public InventoryItem create(
            ItemDescriptor descriptor,
            int startingQuantity,
            double price) {

        return create(descriptor, startingQuantity, price, "kg", LocalDate.now());
    }

    public InventoryItem create(
            ItemDescriptor descriptor,
            int startingQuantity,
            double price,
            String unit,
            LocalDate receivedOn) {

        if (descriptor == null) {
            throw new IllegalArgumentException(
                    "Item descriptor is required."
            );
        }

        String key = descriptor.name().trim().toLowerCase();

        if (registry.containsKey(key)) {
            throw new IllegalArgumentException(
                    "Item already exists: " + descriptor.name()
            );
        }

        InventoryItem item = new InventoryItem(
                descriptor.name(),
                descriptor.type(),
                startingQuantity,
                price,
                unit,
                receivedOn
        );

        registry.put(key, item);

        return item;
    }

    // Called when an item is deleted, so the same name can be added again later.
    public void remove(String name) {
        if (name == null || name.isBlank()) {
            return;
        }

        registry.remove(name.trim().toLowerCase());
    }

    public boolean exists(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }

        return registry.containsKey(
                name.trim().toLowerCase()
        );
    }
}
