package backend.inventory;

public record ItemDescriptor(String name, ItemType type, String unit) {
    public ItemDescriptor {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Item type is required.");
        }
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Item unit is required.");
        }
        name = name.trim();
        unit = unit.trim();
    }

    /** Keeps existing callers working; new items should pass their real unit. */
    public ItemDescriptor(String name, ItemType type) {
        this(name, type, "piece");
    }
}
