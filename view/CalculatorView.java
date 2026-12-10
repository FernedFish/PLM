package view;

import backend.calculator.CalculationResult;
import controller.CalculatorController;
import controller.CalculatorController.Material;
import controller.CalculatorController.Result;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * The COST CALCULATOR screen. Builds a crop budget, picks retail or wholesale,
 * and shows the results from CalculatorController.
 *
 * The ADD MATERIAL / CALCULATE / CLEAR menu entries all open this same form,
 * because the three steps happen on one screen.
 */
public class CalculatorView {

    private static final String BUTTON_STYLE =
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 15px;";

    private static final String TITLE_STYLE = "-fx-font-size: 22px; -fx-text-fill: black;";
    private static final String CAPTION_STYLE = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: black;";
    private static final String BOX_STYLE = "-fx-border-color: black; -fx-border-width: 1;";
    private static final String OK_STYLE = "-fx-text-fill: #1B7F3B;";
    private static final String BAD_STYLE = "-fx-text-fill: #B3261E;";
    private static final String MONO_STYLE = "-fx-font-family: 'Consolas'; -fx-font-size: 13px;";

    private final CalculatorController controller;
    private final List<Material> materials = new ArrayList<>();

    public CalculatorView(CalculatorController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller is required.");
        }

        this.controller = controller;
    }

    public VBox createPanel(String action) {
        controller.clearDraft();
        return build();
    }

    private VBox build() {

        TextField cropName = new TextField();
        cropName.setPromptText("e.g. Tomato");

        // --- materials ---
        javafx.scene.control.ComboBox<String> materialName = new javafx.scene.control.ComboBox<>();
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

        Label materialList = new Label("No materials added.");
        materialList.setWrapText(true);
        materialList.setStyle(MONO_STYLE);

        Button addMaterial = new Button("ADD MATERIAL");
        addMaterial.setStyle(BUTTON_STYLE);

        Button clearMaterials = new Button("CLEAR MATERIALS");
        clearMaterials.setStyle(BUTTON_STYLE);

        HBox materialRow = new HBox(10, materialName, materialQuantity, materialPrice);
        HBox.setHgrow(materialName, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(materialQuantity, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(materialPrice, javafx.scene.layout.Priority.ALWAYS);
        materialRow.setMaxWidth(Double.MAX_VALUE);

        VBox materialBox = new VBox(10, materialRow, materialList,
                new HBox(10, addMaterial, clearMaterials));
        materialBox.setPadding(new Insets(12));
        materialBox.setStyle(BOX_STYLE);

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
        results.setStyle(MONO_STYLE);

        VBox resultsBox = new VBox(results);
        resultsBox.setPadding(new Insets(12));
        resultsBox.setMinHeight(90);
        resultsBox.setStyle(BOX_STYLE);

        Button calculate = new Button("CALCULATE");
        calculate.setPrefHeight(45);
        calculate.setStyle(BUTTON_STYLE);

        Button clear = new Button("CLEAR");
        clear.setPrefHeight(45);
        clear.setStyle(BUTTON_STYLE);

        Button save = new Button("SAVE BUDGET & USE MATERIALS");
        save.setStyle(BUTTON_STYLE);
        save.setDisable(true);
        for (TextField input : List.of(cropName, labor, water, other, expectedYield, retailPrice, wholesalePrice)) {
            input.textProperty().addListener((obs, oldValue, newValue) -> save.setDisable(true));
        }
        priceMode.selectedToggleProperty().addListener((obs, oldValue, newValue) -> save.setDisable(true));
        save.setOnAction(event -> {
            try {
                var alerts = controller.saveDraft();
                if (!alerts.isEmpty()) new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING, String.join("\n",alerts)).show();
                status.setStyle(OK_STYLE);
                status.setText("Budget saved; listed materials deducted from stock. Repeated saves do not deduct twice.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                status.setStyle(BAD_STYLE);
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

                status.setStyle(OK_STYLE);
                status.setText("Added " + name.trim() + ".");

            } catch (IllegalArgumentException e) {
                status.setStyle(BAD_STYLE);
                status.setText(e.getMessage());
            }
        });

        clearMaterials.setOnAction(event -> {
            save.setDisable(true);
            materials.clear();
            materialList.setText("No materials added.");
        });

        calculate.setOnAction(event -> {
            save.setDisable(true);
            Result result = controller.calculate(
                    cropName.getText(), materials,
                    labor.getText(), water.getText(), other.getText(),
                    expectedYield.getText(),
                    retailPrice.getText(), wholesalePrice.getText(),
                    retail.isSelected());

            if (!result.success()) {
                status.setStyle(BAD_STYLE);
                status.setText(result.message());
                results.setText("");
                return;
            }

            status.setStyle(OK_STYLE);
            status.setText("Calculated using the "
                    + (retail.isSelected() ? "retail" : "wholesale") + " price.");
            results.setText(format(result));
            save.setDisable(false);
        });

        clear.setOnAction(event -> {
            controller.clearDraft();
            cropName.clear();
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
            materialList.setText("No materials added.");
            results.setText("");
            status.setText("");
            retail.setSelected(true);
        });

        return panel(
                heading("COST CALCULATOR"),
                fieldGroup("CROP NAME", cropName),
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
                status,
                caption("RESULTS"),
                resultsBox
        );
    }

    // ----- helpers -----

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
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.getChildren().addAll(children);
        return content;
    }

    private static Label heading(String text) {
        Label label = new Label(text);
        label.setStyle(TITLE_STYLE);
        return label;
    }

    private static Label caption(String text) {
        Label label = new Label(text);
        label.setStyle(CAPTION_STYLE);
        return label;
    }

    private static VBox fieldGroup(String captionText, Control control) {
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6, caption(captionText), control);
    }
}
