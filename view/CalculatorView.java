package view;

import backend.calculator.CalculationResult;
import backend.calculator.CropBudget;
import controller.CalculatorController;
import controller.CalculatorController.Material;
import controller.CalculatorController.Result;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The COST CALCULATOR screen. Builds a crop budget, picks retail or wholesale,
 * and shows the results from CalculatorController.
 *
 * The farmer previews a calculation here, then saves a crop budget.
 */
public class CalculatorView {

    private static final String NO_BUDGET = "No budget selected";

    private final CalculatorController controller;
    private final List<Material> materials = new ArrayList<>();

    public CalculatorView(CalculatorController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller is required.");
        }

        this.controller = controller;
    }

    public VBox createPanel(String action) {
        return createPanel(action, null);
    }

    public VBox createPanel(String action, String selectedCrop) {
        controller.clearDraft();
        return build(selectedCrop);
    }

    private VBox build(String selectedCrop) {

        ComboBox<String> cropName = new ComboBox<>();
        cropName.getItems().setAll(controller.crops().stream().map(i -> i.getName()).toList());
        cropName.setPromptText("Select a crop from Inventory");
        if (selectedCrop != null && cropName.getItems().contains(selectedCrop)) {
            cropName.setValue(selectedCrop);
        }

        ComboBox<String> savedBudgets = new ComboBox<>();
        savedBudgets.setPromptText("Select saved crop budget");
        savedBudgets.setMaxWidth(Double.MAX_VALUE);
        Map<String, CropBudget> budgetByLabel = new LinkedHashMap<>();
        Label savedDetails = new Label();
        savedDetails.setWrapText(true);
        savedDetails.getStyleClass().add("plm-mono");
        savedDetails.setVisible(false);
        savedDetails.setManaged(false);
        savedBudgets.valueProperty().addListener((obs, oldValue, label) -> {
            CropBudget budget = budgetByLabel.get(label);
            boolean show = budget != null;
            savedDetails.setText(show ? formatSavedBudget(budget) : "");
            savedDetails.setVisible(show);
            savedDetails.setManaged(show);
        });
        populateSavedBudgets(savedBudgets, budgetByLabel, controller.savedBudgets());
        VBox savedBudgetBox = new VBox(10, fieldGroup("CHOOSE A SAVED BUDGET", savedBudgets), savedDetails);
        savedBudgetBox.setPadding(new Insets(14));
        savedBudgetBox.getStyleClass().add("plm-inset");

        // --- materials ---
        ComboBox<String> materialName = new ComboBox<>();
        materialName.getItems().setAll(controller.materials().stream().map(i -> i.getName()).toList());
        materialName.setPromptText("Select inventory material");

        TextField materialQuantity = new TextField();
        materialQuantity.setPromptText("Whole units used");

        TextField materialPrice = new TextField();
        materialPrice.setPromptText("Inventory price per unit");
        materialPrice.setEditable(false);
        materialName.valueProperty().addListener((obs, oldValue, newValue) -> {
            materialPrice.setText(controller.materials().stream().filter(i -> i.getName().equals(newValue))
                    .findFirst().map(i -> Double.toString(i.getPrice())).orElse(""));
        });

        String emptyMaterialsMessage = materialName.getItems().isEmpty()
                ? "No materials in Inventory. Add materials there before using them in a budget."
                : "No materials added.";
        Label materialList = new Label(emptyMaterialsMessage);
        materialList.setWrapText(true);
        materialList.getStyleClass().add("plm-mono");

        Button addMaterial = new Button("ADD MATERIAL");
        addMaterial.getStyleClass().add("plm-button");
        addMaterial.setDisable(materialName.getItems().isEmpty());

        Button clearMaterials = new Button("CLEAR MATERIALS");
        clearMaterials.getStyleClass().add("plm-button");

        HBox materialRow = new HBox(10, materialName, materialQuantity, materialPrice);
        HBox.setHgrow(materialName, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(materialQuantity, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(materialPrice, javafx.scene.layout.Priority.ALWAYS);
        materialRow.setMaxWidth(Double.MAX_VALUE);

        VBox materialBox = new VBox(10, materialRow, materialList,
                new HBox(10, addMaterial, clearMaterials));
        materialBox.setPadding(new Insets(14));
        materialBox.getStyleClass().add("plm-inset");

        // --- other costs ---
        TextField labor = new TextField();
        labor.setPromptText("e.g. 1200");

        TextField water = new TextField();
        water.setPromptText("e.g. 500");

        TextField other = new TextField();
        other.setPromptText("e.g. 300");

        // --- yield and prices ---
        TextField expectedYield = new TextField();
        expectedYield.setPromptText("e.g. 500");

        TextField retailPrice = new TextField();
        retailPrice.setPromptText("e.g. 15.00");

        TextField wholesalePrice = new TextField();
        wholesalePrice.setPromptText("e.g. 11.00");

        ToggleGroup priceMode = new ToggleGroup();
        RadioButton retail = new RadioButton("Retail price");
        RadioButton wholesale = new RadioButton("Wholesale price");
        retail.setToggleGroup(priceMode);
        wholesale.setToggleGroup(priceMode);
        retail.setSelected(true);

        HBox priceModeBox = new HBox(20, retail, wholesale);

        // --- output ---
        Label status = new Label("");
        status.setWrapText(true);

        Label results = new Label("");
        results.setWrapText(true);
        results.getStyleClass().add("plm-mono");

        VBox resultsBox = new VBox(results);
        resultsBox.setPadding(new Insets(14));
        resultsBox.setMinHeight(90);
        resultsBox.getStyleClass().add("plm-inset");

        Button calculate = new Button("CALCULATE");
        calculate.setPrefHeight(45);
        calculate.getStyleClass().add("plm-button");

        Button clear = new Button("CLEAR");
        clear.setPrefHeight(45);
        clear.getStyleClass().add("plm-button");

        Button save = new Button("SAVE CROP BUDGET");
        save.getStyleClass().add("plm-button");
        save.setDisable(true);
        cropName.valueProperty().addListener((obs, oldValue, newValue) -> save.setDisable(true));
        for (TextField input : List.of(labor, water, other, expectedYield, retailPrice, wholesalePrice)) {
            input.textProperty().addListener((obs, oldValue, newValue) -> save.setDisable(true));
        }
        priceMode.selectedToggleProperty().addListener((obs, oldValue, newValue) -> save.setDisable(true));
        save.setOnAction(event -> {
            try {
                var alerts = controller.saveDraft();
                if (!alerts.isEmpty()) new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING, String.join("\n",alerts)).show();
                markStatus(status, true);
                status.setText("Crop budget saved. Select it above to view its details. Any listed materials were deducted from stock once.");
                populateSavedBudgets(savedBudgets, budgetByLabel, controller.savedBudgets());
            } catch (IllegalArgumentException | IllegalStateException e) {
                markStatus(status, false);
                status.setText(e.getMessage());
            }
        });
        // --- behaviour ---

        addMaterial.setOnAction(event -> {
            try {
                String name = materialName.getValue();

                if (name == null || name.isBlank()) {
                    throw new IllegalArgumentException("Material name is required.");
                }

                double quantity = parseNumber(materialQuantity.getText(), "Quantity");
                double price = parseNumber(materialPrice.getText(), "Price");

                if (quantity <= 0 || quantity != Math.rint(quantity) || price < 0) {
                    throw new IllegalArgumentException("Use a positive whole quantity and a nonnegative price.");
                }

                save.setDisable(true);
                materials.add(new Material(name.trim(), quantity, price));
                materialList.setText(describeMaterials());

                materialName.getSelectionModel().clearSelection();
                materialQuantity.clear();
                materialPrice.clear();

                markStatus(status, true);
                status.setText("Added " + name.trim() + ".");

            } catch (IllegalArgumentException e) {
                markStatus(status, false);
                status.setText(e.getMessage());
            }
        });

        clearMaterials.setOnAction(event -> {
            save.setDisable(true);
            materials.clear();
            materialList.setText(emptyMaterialsMessage);
        });

        calculate.setOnAction(event -> {
            save.setDisable(true);
            Result result = controller.calculate(
                    cropName.getValue(), materials,
                    labor.getText(), water.getText(), other.getText(),
                    expectedYield.getText(),
                    retailPrice.getText(), wholesalePrice.getText(),
                    retail.isSelected());

            if (!result.success()) {
                markStatus(status, false);
                status.setText(result.message());
                results.setText("");
                return;
            }

            markStatus(status, true);
            status.setText("Calculated using the "
                    + (retail.isSelected() ? "retail" : "wholesale") + " price.");
            results.setText(format(result));
            save.setDisable(false);
        });

        clear.setOnAction(event -> {
            controller.clearDraft();
            cropName.getSelectionModel().clearSelection();
            materialName.getSelectionModel().clearSelection();
            materialQuantity.clear();
            materialPrice.clear();
            labor.clear();
            water.clear();
            other.clear();
            expectedYield.clear();
            retailPrice.clear();
            wholesalePrice.clear();

            materials.clear();
            materialList.setText(emptyMaterialsMessage);
            results.setText("");
            status.setText("");
            retail.setSelected(true);
        });

        return panel(
                heading("COST CALCULATOR"),
                caption("SAVED CROP BUDGETS"),
                savedBudgetBox,
                hint(cropName.getItems().isEmpty()
                    ? "Add a crop in Inventory before creating its budget."
                    : "Choose a crop, preview the calculation, then save its budget."),
                fieldGroup("CROP", cropName),
                caption("MATERIALS — stock is deducted when you save this budget"),
                materialBox,
                caption("OTHER COSTS"),
                fieldGroup("LABOR", labor),
                fieldGroup("WATER", water),
                fieldGroup("OTHER", other),
                caption("YIELD AND SELLING PRICE"),
                fieldGroup("EXPECTED YIELD (total harvest)", expectedYield),
                fieldGroup("RETAIL PRICE PER UNIT", retailPrice),
                fieldGroup("WHOLESALE PRICE PER UNIT", wholesalePrice),
                caption("WHICH PRICE TO USE"),
                priceModeBox,
                new HBox(12, calculate, save, clear),
                hint("Saving deducts the materials listed above once. You can save a budget without materials."),
                status,
                caption("RESULTS"),
                resultsBox
        );
    }

    // ----- helpers -----

    private static void populateSavedBudgets(ComboBox<String> choices,
                                             Map<String, CropBudget> budgetByLabel,
                                             List<CropBudget> budgets) {
        budgetByLabel.clear();
        Map<String, Integer> countByCrop = new LinkedHashMap<>();
        for (CropBudget budget : budgets) {
            int number = countByCrop.merge(budget.getCropName(), 1, Integer::sum);
            budgetByLabel.put(budget.getCropName() + " — Budget " + number, budget);
        }
        choices.getItems().setAll(NO_BUDGET);
        choices.getItems().addAll(budgetByLabel.keySet());
        choices.setValue(NO_BUDGET);
    }

    private static String formatSavedBudget(CropBudget budget) {
        StringBuilder details = new StringBuilder(String.format(
                "Crop: %s%nExpected yield: %.2f%nRetail price per unit: ₱%.2f%nWholesale price per unit: ₱%.2f%n%nMaterials:%n",
                budget.getCropName(), budget.getExpectedYield(),
                budget.getRetailPrice(), budget.getWholesalePrice()));
        if (budget.getMaterials().isEmpty()) {
            details.append("None\n");
        } else {
            for (CropBudget.MaterialUsage material : budget.getMaterials()) {
                details.append(String.format("%s: %.0f %s × ₱%.2f = ₱%.2f%n",
                        material.name(), material.quantity(), material.unit(),
                        material.unitPrice(), material.getTotalCost()));
            }
        }
        double total = budget.getMaterialCost() + budget.getLaborCost()
                + budget.getWaterCost() + budget.getOtherCost();
        details.append(String.format(
                "%nMaterial cost: ₱%.2f%nLabor: ₱%.2f%nWater: ₱%.2f%nOther: ₱%.2f%nTOTAL COST: ₱%.2f",
                budget.getMaterialCost(), budget.getLaborCost(), budget.getWaterCost(),
                budget.getOtherCost(), total));
        return details.toString();
    }

    private String describeMaterials() {
        if (materials.isEmpty()) {
            return "No materials added.";
        }

        StringBuilder text = new StringBuilder();

        for (Material material : materials) {
            text.append(String.format("%s — %.2f x ₱%.2f = ₱%.2f%n",
                    material.name(), material.quantity(), material.price(),
                    material.quantity() * material.price()));
        }

        return text.toString().trim();
    }

    private static String format(Result result) {
        CalculationResult r = result.value();
        return String.format(
                "Crop: %s%n"
              + "Material cost:  ₱%.2f%n"
              + "Labor:          ₱%.2f%n"
              + "Water:          ₱%.2f%n"
              + "Other:          ₱%.2f%n"
              + "TOTAL COST:     ₱%.2f%n%n"
              + "Expected yield: %.2f%n"
              + "Selling price:  ₱%.2f%n"
              + "Revenue:        ₱%.2f%n"
              + "Profit:         ₱%.2f%n%n"
              + "BREAK-EVEN PRICE: ₱%.2f per unit%n"
              + "BREAK-EVEN YIELD: %.2f units",
                r.cropName(),
                r.materialCost(), r.laborCost(), r.waterCost(), r.otherCost(), r.totalCost(),
                result.expectedYield(), result.sellingPrice(), r.revenue(), r.profit(),
                r.breakEvenPrice(), r.breakEvenYield());
    }

    private static double parseNumber(String text, String label) {
        try {
            double value = Double.parseDouble(
                    text == null ? "" : text.trim().replace(",", ""));

            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }

            return value;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private static VBox panel(Node... children) {
        VBox content = new VBox(14);
        content.setPadding(new Insets(26));
        content.getStyleClass().add("plm-card");
        content.getChildren().addAll(children);
        return content;
    }

    private static Label heading(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("plm-heading");
        return label;
    }

    private static Label caption(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("plm-caption");
        return label;
    }

    private static Label hint(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("plm-hint");
        return label;
    }

    private static void markStatus(Label status, boolean ok) {
        status.getStyleClass().removeAll("plm-ok", "plm-bad");
        status.getStyleClass().add(ok ? "plm-ok" : "plm-bad");
    }

    private static VBox fieldGroup(String captionText, Control control) {
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6, caption(captionText), control);
    }
}
