package src.calculator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import src.quarter.Quarter;
import src.inventory.InventoryItem;
import src.inventory.ItemType;

// Stores the costs and expected yield for growing one crop.
public class CropBudget {

    private final String id;
    private final String cropName;
    private String cropId;

    /** Returns the inventory ID of the crop linked to this budget, if saved. */
    public String getCropId() { return cropId; }
    /** Links this budget to a crop ID and prevents reassignment to another crop. */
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

    /** Creates a budget for a crop and generates a unique budget ID. */
    public CropBudget(String cropName) {
        this(UUID.randomUUID().toString(), cropName);
    }

    /** Creates a budget using an existing ID, such as one loaded from storage. */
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

    /** Returns this budget's stable ID. */
    public String getId() {
        return id;
    }

    /** Returns a detached copy of this budget and its material entries. */
    public CropBudget copy() {
        CropBudget copy = new CropBudget(id, cropName);
        if (cropId != null) copy.bindToCrop(cropId);
        if (q != null) copy.setQ(q);
        copy.setLaborCost(laborCost);
        copy.setWaterCost(waterCost);
        copy.setOtherCost(otherCost);
        if (expectedYield != 0) copy.setExpectedYield(expectedYield);
        copy.setRetailPrice(retailPrice);
        copy.setWholesalePrice(wholesalePrice);
        for (MaterialUsage material : materials) {
            copy.addMaterial(material.name(), material.quantity(), material.unit(), material.unitPrice());
        }
        return copy;
    }

    // quarter

    /** Assigns the quarter covered by this budget. */
    public void setQ(Quarter q) {
        if (q == null) {
            throw new IllegalArgumentException("Quarter is required.");
        }
        this.q = q;
    }

    /** Returns the quarter covered by this budget. */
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

    /** Totals the cost of all materials recorded in this budget. */
    public double getMaterialCost() {
        return materials.stream()
                .mapToDouble(MaterialUsage::getTotalCost)
                .sum();
    }
    public List<MaterialUsage> getMaterials() {
        return List.copyOf(materials);
    }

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

        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    "Expected yield must be greater than zero."
            );
        }

        expectedYield = value;
    }

    // selling prices

    /** Returns the expected per-unit retail selling price. */
    public double getRetailPrice() {
        return retailPrice;
    }

    /** Sets the retail selling price, requiring a nonnegative amount. */
    public void setRetailPrice(double value) {
        retailPrice = requireNonNegative(value, "Retail price");
    }

    /** Returns the expected per-unit wholesale selling price. */
    public double getWholesalePrice() {
        return wholesalePrice;
    }

    /** Sets the wholesale selling price, requiring a nonnegative amount. */
    public void setWholesalePrice(double value) {
        wholesalePrice =
                requireNonNegative(value, "Wholesale price");
    }

    /** Validates a cost or price and returns it unchanged. */
    private static double requireNonNegative(
            double value,
            String label
    ) {

        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    label + " must be a nonnegative finite number."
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

        /** Validates and trims the saved material-use details. */
        public MaterialUsage {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Material name is required.");
            }
            if (!Double.isFinite(quantity) || quantity <= 0) {
                throw new IllegalArgumentException("Material quantity must be greater than zero.");
            }
            if (unit == null || unit.isBlank()) {
                throw new IllegalArgumentException("Material unit is required.");
            }
            if (!Double.isFinite(unitPrice) || unitPrice < 0) {
                throw new IllegalArgumentException("Material price must be a nonnegative finite number.");
            }
            name = name.trim();
            unit = unit.trim();
        }

        /** Calculates the total cost for this material entry. */
        public double getTotalCost() {
            return quantity * unitPrice;
        }
    }
}
