package backend;

import java.io.*;
import java.util.*;

public class Inventory {
    private static final String FILE_PATH = "inventory.csv";
    private static final String HEADER = "cropName,unitPrice,unit,unitQuantity,quarterPeriod";

    private String cropName;
    private int unitPrice;
    private String unit;               
    protected int unitQuantity;
    protected String quarterPeriod;

    public Inventory(String cropName, int unitPrice, String unit, int unitQuantity, String quarterPeriod) {
        this.cropName = cropName;
        this.unitPrice = unitPrice;
        this.unit = unit;
        this.unitQuantity = unitQuantity;
        this.quarterPeriod = quarterPeriod;
    }

    public String getCropName()   { return cropName; }
    public int getUnitPrice()     { return unitPrice; }
    public String getUnit()       { return unit; }
    public int getUnitQuantity()  { return unitQuantity; }
    public String getQuarterPeriod() { return quarterPeriod; }

    public void write() {
        File file = new File(FILE_PATH);
        boolean isNewFile = !file.exists() || file.length() == 0;

        try (PrintWriter out = new PrintWriter(new FileWriter(file, true))) { 
            if (isNewFile) {
                out.println(HEADER);
            }
            out.println(cropName + "," + unitPrice + "," + unit + "," + unitQuantity + "," + quarterPeriod);
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    public static List<Inventory> read() {
        List<Inventory> items = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return items; 
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // skip header row
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split(",");
                if (parts.length != 5) continue; // skip malformed rows

                try {
                    items.add(new Inventory(
                        parts[0].trim(),
                        Integer.parseInt(parts[1].trim()),
                        parts[2].trim(),
                        Integer.parseInt(parts[3].trim()),
                        parts[4].trim()
                    ));
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad row: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return items;
    }

    @Override
    public String toString() {
        return String.format("%-15s %6d per %-4s | Qty: %-5d | %s",
                cropName, unitPrice, unit, unitQuantity, quarterPeriod);
    }
}