package src.storage;

import src.calculator.CropBudget;
import src.inventory.InventoryItem;
import src.inventory.ItemType;
import src.quarter.Quarter;
import src.transaction.StockTransaction;
import src.transaction.TransactionType;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Saves the project's inventory, transaction history, and budgets. */
public final class CsvStore {
    private static final String ITEMS = "id,type,name,unit,startingQuantity,currentQuantity,price";
    private static final String TRANSACTIONS =
            "id,itemId,itemName,type,quantity,unitPrice,netProfit,pricingStrategy,recordedAt,relatedCropName";
    private static final String BUDGETS =
            "kind,id,cropName,quarter,laborCost,waterCost,otherCost,expectedYield,retailPrice,wholesalePrice,materialName,materialQuantity,materialUnit,materialUnitPrice,cropId";
    private static final String PENDING_STATE = ".pending-state";
    private static final List<String> STATE_FILES = List.of(
            "items.csv", "archived_items.csv", "transactions.csv", "budgets.csv");
    private final Path directory;

    /** Opens the data directory and creates the application's CSV tables if needed. */
    public CsvStore(Path directory) {
        if (directory == null) throw new IllegalArgumentException("Data directory is required.");
        this.directory = directory;
        try {
            Files.createDirectories(directory);
            recoverPendingState();
            initialize("items.csv", ITEMS);
            initialize("archived_items.csv", ITEMS);
            initialize("transactions.csv", TRANSACTIONS);
            initialize("budgets.csv", BUDGETS);
        } catch (IOException error) {
            throw new UncheckedIOException("Could not initialize CSV data.", error);
        }
    }

    /** Loads active inventory items from the items table. */
    public List<InventoryItem> loadItems() { return loadItemsFile("items.csv"); }

    /** Loads archived inventory items for historical reports. */
    public List<InventoryItem> loadArchivedItems() { return loadItemsFile("archived_items.csv"); }

    /** Reads item rows from the named table and turns them into inventory objects. */
    private List<InventoryItem> loadItemsFile(String file) {
        List<InventoryItem> items = new ArrayList<>();
        for (List<String> row : read(file, ITEMS, 7)) {
            items.add(new InventoryItem(row.get(0), row.get(2),
                    ItemType.valueOf(row.get(1)), Integer.parseInt(row.get(4)),
                    Integer.parseInt(row.get(5)), row.get(3), Double.parseDouble(row.get(6))));
        }
        return items;
    }

    /** Loads and reconstructs the saved transaction history. */
    public List<StockTransaction> loadTransactions() {
        List<StockTransaction> transactions = new ArrayList<>();
        for (List<String> row : read("transactions.csv", TRANSACTIONS, 10)) {
            transactions.add(new StockTransaction(row.get(0), row.get(2), row.get(1),
                    TransactionType.valueOf(row.get(3)), Integer.parseInt(row.get(4)),
                    Double.parseDouble(row.get(5)), row.get(6).isBlank() ? null : Double.parseDouble(row.get(6)),
                    row.get(7), LocalDateTime.parse(row.get(8)),
                    row.get(9).isEmpty() ? null : row.get(9)));
        }
        return transactions;
    }

    /** Loads budgets and attaches each saved material row to its budget. */
    public List<CropBudget> loadBudgets() {
        Map<String, CropBudget> budgets = new LinkedHashMap<>();
        List<List<String>> materialRows = new ArrayList<>();
        for (List<String> row : read("budgets.csv", BUDGETS, 15)) {
            if (row.get(0).equals("MATERIAL")) {
                materialRows.add(row);
                continue;
            }
            if (!row.get(0).equals("BUDGET")) throw new IllegalArgumentException("Unknown budget row type.");
            CropBudget budget = new CropBudget(row.get(1), row.get(2));
            if (!row.get(14).isBlank()) budget.bindToCrop(row.get(14));
            if (!row.get(3).isEmpty()) budget.setQ(Quarter.valueOf(row.get(3)));
            budget.setLaborCost(Double.parseDouble(row.get(4)));
            budget.setWaterCost(Double.parseDouble(row.get(5)));
            budget.setOtherCost(Double.parseDouble(row.get(6)));
            if (!row.get(7).isEmpty()) budget.setExpectedYield(Double.parseDouble(row.get(7)));
            budget.setRetailPrice(Double.parseDouble(row.get(8)));
            budget.setWholesalePrice(Double.parseDouble(row.get(9)));
            if (budgets.putIfAbsent(budget.getId(), budget) != null) {
                throw new IllegalArgumentException("Duplicate budget ID: " + budget.getId());
            }
        }
        for (List<String> row : materialRows) {
            CropBudget budget = budgets.get(row.get(1));
            if (budget == null) throw new IllegalArgumentException("Material row has no budget: " + row.get(1));
            budget.addMaterial(row.get(10), Double.parseDouble(row.get(11)),
                    row.get(12), Double.parseDouble(row.get(13)));
        }
        return new ArrayList<>(budgets.values());
    }

    /** Saves the active inventory items. */
    public void saveItems(List<InventoryItem> items) { saveItemsFile("items.csv", items); }

    /** Saves archived items separately from active inventory. */
    public void saveArchivedItems(List<InventoryItem> items) { saveItemsFile("archived_items.csv", items); }

    /** Converts items into CSV rows and replaces the selected item table. */
    private void saveItemsFile(String file, List<InventoryItem> items) {
        write(file, ITEMS, itemRows(items));
    }

    private static List<List<String>> itemRows(List<InventoryItem> items) {
        List<List<String>> rows = new ArrayList<>();
        for (InventoryItem item : items) {
            rows.add(List.of(item.getId(), item.getType().name(), item.getName(),
                    item.getUnit(), Integer.toString(item.getStartingQuantity()),
                    Integer.toString(item.getCurrentQuantity()), Double.toString(item.getPrice())));
        }
        return rows;
    }

    /** Replaces the persisted transaction history with the supplied records. */
    public void saveTransactions(List<StockTransaction> transactions) {
        write("transactions.csv", TRANSACTIONS, transactionRows(transactions));
    }

    private static List<List<String>> transactionRows(List<StockTransaction> transactions) {
        List<List<String>> rows = new ArrayList<>();
        for (StockTransaction transaction : transactions) {
            rows.add(List.of(transaction.id(), transaction.itemId(), transaction.itemName(),
                    transaction.type().name(), Integer.toString(transaction.quantity()),
                    Double.toString(transaction.unitPrice()),
                    transaction.netProfit() == null ? "" : Double.toString(transaction.netProfit()),
                    transaction.pricingStrategyName(), transaction.recordedAt().toString(),
                    transaction.relatedCropName() == null ? "" : transaction.relatedCropName()));
        }
        return rows;
    }

    /** Writes each budget and its material usage as related CSV rows. */
    public void saveBudgets(List<CropBudget> budgets) {
        write("budgets.csv", BUDGETS, budgetRows(budgets));
    }

    private static List<List<String>> budgetRows(List<CropBudget> budgets) {
        List<List<String>> rows = new ArrayList<>();
        for (CropBudget budget : budgets) {
            rows.add(List.of("BUDGET", budget.getId(), budget.getCropName(),
                    budget.getQ() == null ? "" : budget.getQ().name(),
                    Double.toString(budget.getLaborCost()), Double.toString(budget.getWaterCost()),
                    Double.toString(budget.getOtherCost()),
                    budget.getExpectedYield() == 0 ? "" : Double.toString(budget.getExpectedYield()),
                    Double.toString(budget.getRetailPrice()), Double.toString(budget.getWholesalePrice()),
                    "", "", "", "", budget.getCropId() == null ? "" : budget.getCropId()));
            for (CropBudget.MaterialUsage material : budget.getMaterials()) {
                rows.add(List.of("MATERIAL", budget.getId(), "", "", "", "", "", "", "", "",
                        material.name(), Double.toString(material.quantity()), material.unit(),
                        Double.toString(material.unitPrice()), ""));
            }
        }
        return rows;
    }

    /** Commits all farm tables as one recoverable snapshot. The journal is the commit point. */
    public synchronized void saveState(List<InventoryItem> items, List<InventoryItem> archived,
                                       List<StockTransaction> transactions, List<CropBudget> budgets) {
        Map<String, String> contents = new LinkedHashMap<>();
        
        contents.put("items.csv", render(ITEMS, itemRows(items)));
        contents.put("archived_items.csv", render(ITEMS, itemRows(archived)));
        contents.put("transactions.csv", render(TRANSACTIONS, transactionRows(transactions)));
        contents.put("budgets.csv", render(BUDGETS, budgetRows(budgets)));

        StringBuilder journal = new StringBuilder();
        for (var entry : contents.entrySet()) {
            journal.append(entry.getKey()).append('\t').append(Base64.getEncoder()
                    .encodeToString(entry.getValue().getBytes(StandardCharsets.UTF_8))).append('\n');
        }
        atomicWrite(PENDING_STATE, journal.toString());
        try {
            applyState(contents);
        } catch (UncheckedIOException error) {
            // The journal is durable. A later load or startup will finish the projection.
        }
    }

    private void recoverPendingState() throws IOException {
        Path journal = directory.resolve(PENDING_STATE);
        if (!Files.exists(journal)) return;
        List<String> lines = Files.readAllLines(journal, StandardCharsets.UTF_8);
        if (lines.size() != STATE_FILES.size()) throw new IOException("Invalid pending farm state.");
        Map<String, String> contents = new LinkedHashMap<>();
        for (int index = 0; index < lines.size(); index++) {
            String[] parts = lines.get(index).split("\\t", 2);
            if (parts.length != 2 || !parts[0].equals(STATE_FILES.get(index))) {
                throw new IOException("Invalid pending farm state.");
            }
            try {
                contents.put(parts[0], new String(Base64.getDecoder().decode(parts[1]), StandardCharsets.UTF_8));
            } catch (IllegalArgumentException error) {
                throw new IOException("Invalid pending farm state.", error);
            }
        }
        applyState(contents);
    }

    private void applyState(Map<String, String> contents) {
        for (var entry : contents.entrySet()) atomicWrite(entry.getKey(), entry.getValue());
        try {
            Files.deleteIfExists(directory.resolve(PENDING_STATE));
        } catch (IOException error) {
            // Replaying the same committed snapshot on startup is safe.
        }
    }

    /** Loads a generic CSV table, creating it with the expected header when absent. */
    public synchronized List<List<String>> loadTable(String file, String header, int columns) {
        try { initialize(file, header); }
        catch (IOException error) { throw new UncheckedIOException(error); }
        return read(file, header, columns);
    }

    /** Saves rows in a generic CSV table using the supplied header. */
    public synchronized void saveTable(String file, String header, List<List<String>> rows) {
        write(file, header, rows);
    }

    /** Creates a table file with its header when it is missing or empty. */
    private void initialize(String file, String header) throws IOException {
        Path path = directory.resolve(file);
        if (!Files.exists(path) || Files.size(path) == 0) {
            Files.writeString(path, header + System.lineSeparator(), StandardCharsets.UTF_8);
        }
    }

    /** Reads and validates a table's header, row widths, and legacy budget format. */
    private List<List<String>> read(String file, String header, int columns) {
        try {
            recoverPendingState();
            List<String> lines = Files.readAllLines(directory.resolve(file), StandardCharsets.UTF_8);
            boolean legacyBudget = file.equals("budgets.csv") && !lines.isEmpty()
                    && lines.get(0).equals(header.replace(",cropId", ""));
            if (lines.isEmpty() || (!lines.get(0).equals(header) && !legacyBudget)) {
                throw new IllegalArgumentException("Unexpected header in " + file);
            }
            List<List<String>> rows = new ArrayList<>();
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                List<String> row = parse(lines.get(index));
                if (legacyBudget && row.size() == columns - 1) row.add("");
                if (row.size() != columns) throw new IllegalArgumentException(
                        "Wrong number of columns in " + file + " line " + (index + 1));
                rows.add(row);
            }
            return rows;
        } catch (IOException error) {
            throw new UncheckedIOException("Could not read " + file, error);
        }
    }

    /** Writes rows as escaped CSV and atomically replaces the destination when possible. */
    private void write(String file, String header, List<List<String>> rows) {
        atomicWrite(file, render(header, rows));
    }

    private static String render(String header, List<List<String>> rows) {
        StringBuilder content = new StringBuilder(header).append(System.lineSeparator());
        for (List<String> row : rows) {
            for (int index = 0; index < row.size(); index++) {
                if (index > 0) content.append(',');
                String value = row.get(index);
                if (value.contains("\n") || value.contains("\r")) {
                    throw new IllegalArgumentException("CSV fields cannot contain line breaks.");
                }
                content.append('"').append(value.replace("\"", "\"\"")).append('"');
            }
            content.append(System.lineSeparator());
        }
        return content.toString();
    }

    private void atomicWrite(String file, String content) {
        Path target = directory.resolve(file);
        Path temporary = null;
        try {
            temporary = Files.createTempFile(directory, file, ".tmp");
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException error) {
            throw new UncheckedIOException("Could not save " + file, error);
        } finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { /* A failed temporary-file cleanup does not change the saved data. */ }
            }
        }
    }

    /** Splits one CSV row while respecting quoted commas and escaped quotes. */
    private static List<String> parse(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (character == '"') {
                if (quoted && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(character);
            }
        }
        if (quoted) throw new IllegalArgumentException("Unclosed quoted CSV field.");
        fields.add(field.toString());
        return fields;
    }
}
