import backend.Inventory;
import backend.quarter.QuarterPeriod;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Get the current quarter, then turn it into a String like "2026-Q4"
        QuarterPeriod current = QuarterPeriod.current();
        String quarter = current.getLabel();
        System.out.println("Current quarter: " + quarter);

        // 2. Pass it to each Inventory object and write it to the CSV
        new Inventory("Rice", 55, "kg", 200, quarter).write();
        new Inventory("Corn", 30, "kg", 150, quarter).write();
        new Inventory("Tomato", 80, "lbs", 40, quarter).write();

        // 3. Read everything back and display it
        List<Inventory> items = Inventory.read();
        for (Inventory item : items) {
            System.out.println(item);
        }
    }
}
