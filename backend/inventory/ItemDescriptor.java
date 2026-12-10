package backend.inventory;

public record ItemDescriptor(String name, ItemType type) {
    public ItemDescriptor {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Item type is required.");
        }
    }
}
