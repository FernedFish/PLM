package backend.calculator;

import java.util.ArrayList;
import java.util.List;
import backend.quarter.Quarter;

// Stores the costs and expected yield for growing one crop.
public class CropBudget {
    private final String cropName;
    private final List<String> materialNames = new ArrayList<>();
    private final List<Double> materialQuantities = new ArrayList<>();
    private final List<Double> materialPrices = new ArrayList<>();

    private double laborCost;
    private double waterCost;
    private double otherCost;
    private double expectedYield;
    private Quarter q;

    public CropBudget(String cropName) {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        this.cropName = cropName.trim();
    }

    public void setQ(Quarter q) {
        if (q == null) {
            throw new IllegalArgumentException("Quarter is required.");
        }
        this.q = q;
    }
    
    public Quarter getQ() {
        return q;
    }

    // quantity = amount of material used; price = cost per unit.
    public void addMaterial(String name, double quantity, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Material name is required.");
        }
        if (quantity < 0 || price < 0) {
            throw new IllegalArgumentException("Quantity and price cannot be negative.");
        }

        materialNames.add(name.trim());
        materialQuantities.add(quantity);
        materialPrices.add(price);
    }

    public double getMaterialCost() {
        double total = 0;
        for (int i = 0; i < materialNames.size(); i++) {
            total += materialQuantities.get(i) * materialPrices.get(i);
        }
        return total;
    }

    public String getCropName() { 
        return cropName; 
    }
    
    public List<String> getMaterialNames() { 
        return List.copyOf(materialNames); 
    }
    public List<Double> getMaterialQuantities() { 
        return List.copyOf(materialQuantities); 
    }
    public List<Double> getMaterialPrices() { 
        return List.copyOf(materialPrices); 
    }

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

    public double getExpectedYield() { 
        return expectedYield; 
    }
    
    public void setExpectedYield(double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Expected yield must be greater than zero.");
        }
        expectedYield = value;
    }
    
    private static double requireNonNegative(double value, String label) {
        if (value < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }
}
