package backend.calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import backend.quarter.Quarter;
import backend.inventory.InventoryItem;
import backend.inventory.ItemType;

// Stores the costs and expected yield for growing one crop.
public class CropBudget {

    private final String id;
    private final String cropName;
    private String cropId;

    public String getCropId() { return cropId; }
    public void bindToCrop(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Crop ID is required.");
        if (cropId != null && !cropId.equals(id)) throw new IllegalArgumentException("Budget belongs to a different crop.");
        cropId = id;
    }

    private final List<MaterialUsage> materials = new ArrayList<>();

    private double laborCost;
    private double waterCost;
    private double otherCost;
    private double expectedYield;

    private double retailPrice;
    private double wholesalePrice;

    private Quarter q;

    public CropBudget(String cropName) {
        this(UUID.randomUUID().toString(), cropName);
    }

    public CropBudget(String id, String cropName) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Budget ID is required.");
        }
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }

        this.id = id;
        this.cropName = cropName.trim();
    }

    public String getId() {
        return id;
    }

    // quarter

    public void setQ(Quarter q) {
        if (q == null) {
            throw new IllegalArgumentException("Quarter is required.");
        }
        this.q = q;
    }

    public Quarter getQ() {
        return q;
    }

    /** Adds an amount of a farm material using its current inventory price and unit. */
    public void addMaterial(InventoryItem material, double quantityUsed) {
        if (material == null) {
            throw new IllegalArgumentException("Material is required.");
        }
        if (material.getType() != ItemType.MATERIAL) {
            throw new IllegalArgumentException("Only materials can be added as growing costs.");
        }

        addMaterial(
                material.getName(),
                quantityUsed,
                material.getUnit(),
                material.getPrice()
        );
    }

    /** quantityUsed and unitPrice must use the material's unit. */
    public void addMaterial(
            String name,
            double quantityUsed,
            String unit,
            double unitPrice) {

        materials.add(new MaterialUsage(name, quantityUsed, unit, unitPrice));
    }

    /** Compatibility overload for materials counted as individual pieces. */
    public void addMaterial(String name, double quantity, double price) {
        addMaterial(name, quantity, "piece", price);
    }

    public double getMaterialCost() {
        return materials.stream()
                .mapToDouble(MaterialUsage::getTotalCost)
                .sum();
    }

    public List<MaterialUsage> getMaterials() {
        return List.copyOf(materials);
    }

    // -crop name

    public String getCropName() {
        return cropName;
    }

    public List<String> getMaterialNames() {
        return materials.stream().map(MaterialUsage::name).toList();
    }

    public List<Double> getMaterialQuantities() {
        return materials.stream().map(MaterialUsage::quantity).toList();
    }

    public List<Double> getMaterialPrices() {
        return materials.stream().map(MaterialUsage::unitPrice).toList();
    }

    public List<String> getMaterialUnits() {
        return materials.stream().map(MaterialUsage::unit).toList();
    }

    // other costs

    public double getLaborCost() {
        return laborCost;
    }

    public void setLaborCost(double value) {
        laborCost = requireNonNegative(value, "Labor cost");
    }

    public double getWaterCost() {
        return waterCost;
    }

    public void setWaterCost(double value) {
        waterCost = requireNonNegative(value, "Water cost");
    }

    public double getOtherCost() {
        return otherCost;
    }

    public void setOtherCost(double value) {
        otherCost = requireNonNegative(value, "Other cost");
    }

    // expected yield

    public double getExpectedYield() {
        return expectedYield;
    }

    public void setExpectedYield(double value) {

        if (value <= 0) {
            throw new IllegalArgumentException(
                    "Expected yield must be greater than zero."
            );
        }

        expectedYield = value;
    }

    // selling prices

    public double getRetailPrice() {
        return retailPrice;
    }

    public void setRetailPrice(double value) {
        retailPrice = requireNonNegative(value, "Retail price");
    }

    public double getWholesalePrice() {
        return wholesalePrice;
    }

    public void setWholesalePrice(double value) {
        wholesalePrice =
                requireNonNegative(value, "Wholesale price");
    }

    // validationz

    private static double requireNonNegative(
            double value,
            String label
    ) {

        if (value < 0) {
            throw new IllegalArgumentException(
                    label + " cannot be negative."
            );
        }

        return value;
    }

    /** A snapshot of how much of one material was assigned to this crop budget. */
    public record MaterialUsage(
            String name,
            double quantity,
            String unit,
            double unitPrice) {

        public MaterialUsage {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Material name is required.");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Material quantity must be greater than zero.");
            }
            if (unit == null || unit.isBlank()) {
                throw new IllegalArgumentException("Material unit is required.");
            }
            if (unitPrice < 0) {
                throw new IllegalArgumentException("Material price cannot be negative.");
            }
            name = name.trim();
            unit = unit.trim();
        }

        public double getTotalCost() {
            return quantity * unitPrice;
        }
    }
}
