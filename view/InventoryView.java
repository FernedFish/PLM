package view;

import controller.InventoryController;
import controller.InventoryController.ItemRow;
import controller.InventoryController.Result;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;


import java.util.ArrayList;
import java.util.List;

/**
 * The INVENTORY screens: ADD CROP, ADD MATERIAL, EDIT / UPDATE and DELETE.
 *
 * Same shape as BuySellView: builds JavaFX nodes, reacts to clicks, and lets
 * InventoryController do the real work. The field captions match the original
 * wireframe in DashboardView.
 */
public class InventoryView {

    private static final String BUTTON_STYLE =
            "-fx-background-color: white;" +
            "-fx-border-color: black;" +
            "-fx-font-size: 15px;";

    private static final String DANGER_BUTTON_STYLE =
            "-fx-background-color: #B3261E;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-background-radius: 4;";

    private static final String TITLE_STYLE = "-fx-font-size: 22px;";
    private static final String CAPTION_STYLE = "-fx-font-size: 12px; -fx-font-weight: bold;";
    private static final String HINT_STYLE = "-fx-font-size: 11px; -fx-text-fill: #6B6B6B; -fx-font-style: italic;";
    private static final String OK_STYLE = "-fx-text-fill: #1B7F3B;";
    private static final String BAD_STYLE = "-fx-text-fill: #B3261E;";
    private static final String BOX_STYLE = "-fx-border-color: black; -fx-border-width: 1;";

    private static final List<String> UNITS =
            List.of("kg", "sack", "crate", "ton", "piece", "bundle");

    private final InventoryController controller;

    public InventoryView(InventoryController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller is required.");
        }

        this.controller = controller;
    }

    /** Returns the screen for one action of the INVENTORY section. */
    public VBox createPanel(String action) {

        switch (action) {

            case "RECORD HARVEST": return createHarvestPanel();
            case "USE MATERIAL": return createMaterialUsePanel();
            case "ADD CROP":
                return createAddCropPanel();

            case "ADD MATERIAL":
                return createAddMaterialPanel();

            case "EDIT / UPDATE":
                return createEditPanel();

            case "DELETE":
                return createDeletePanel();

            default:
                return new VBox(10, new Label("Unknown action: " + action));
        }
    }

    private VBox createHarvestPanel() {
        ComboBox<String> crop = new ComboBox<>();
        crop.getItems().setAll(controller.crops().stream().map(ItemRow::name).toList());
        crop.setPromptText("Select crop");
        TextField quantity = new TextField(); quantity.setPromptText("Whole units harvested");
        Label status = statusLabel(); Button save = new Button("RECORD HARVEST"); stylePrimary(save);
        save.setOnAction(event -> { Result result = controller.harvest(crop.getValue(),quantity.getText()); show(status,result); if (result.success()) quantity.clear(); });
        return panel(heading("RECORD HARVEST"), fieldGroup("CROP",crop), fieldGroup("QUANTITY IN THE CROP'S INVENTORY UNIT",quantity),save,status);
    }

    private VBox createMaterialUsePanel() {
        ComboBox<String> crop = new ComboBox<>(); crop.setPromptText("Select crop");
        crop.getItems().setAll(controller.crops().stream().map(ItemRow::name).toList());
        ComboBox<String> material = new ComboBox<>(); material.setPromptText("Select material");
        material.getItems().setAll(controller.materials().stream().map(ItemRow::name).toList());
        ComboBox<backend.calculator.CropBudget> budget = new ComboBox<>(); budget.setPromptText("Select saved crop budget");
        budget.setConverter(new javafx.util.StringConverter<>() {
            public String toString(backend.calculator.CropBudget b) { return b == null ? "" : b.getCropName()+" — "+b.getId(); }
            public backend.calculator.CropBudget fromString(String s) { return null; }
        });
        crop.valueProperty().addListener((o,a,b) -> { budget.getItems().setAll(controller.budgets(b)); if(budget.getItems().size()==1) budget.getSelectionModel().selectFirst(); });
        TextField quantity = new TextField(); quantity.setPromptText("Whole units used");
        Label status = statusLabel(); Button save = new Button("USE MATERIAL"); stylePrimary(save);
        save.setOnAction(event -> {
            Result result = controller.useMaterial(material.getValue(),quantity.getText(),budget.getValue()); show(status,result);
            if (result.success()) quantity.clear();
            if (!result.alerts().isEmpty()) new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING,String.join("\n",result.alerts())).show();
        });
        return panel(heading("USE MATERIAL"),hint("Record additional usage here. Materials already saved through the calculator were deducted there."),
                fieldGroup("CROP",crop),fieldGroup("BUDGET",budget),fieldGroup("MATERIAL",material),
                fieldGroup("QUANTITY IN THE MATERIAL'S INVENTORY UNIT",quantity),save,status);
    }

    // ----- ADD CROP -----

    private VBox createAddCropPanel() {

        TextField name = new TextField();
        name.setPromptText("e.g. Rice");

        TextField quantity = new TextField();
        quantity.setPromptText("e.g. 100");

        ComboBox<String> unit = unitBox();



        TextField price = new TextField();
        price.setPromptText("e.g. 25.00");

        Label status = statusLabel();

        Button submit = new Button("ADD CROP");
        stylePrimary(submit);

        submit.setOnAction(event -> {
            Result result = controller.addCrop(
                    name.getText(), quantity.getText(), price.getText(),
                    unit.getValue());

            show(status, result);

            if (result.success()) {
                name.clear();
                quantity.clear();
                price.clear();
                unit.setValue(null);

            }
        });

        return panel(
                heading("ADD CROP"),
                fieldGroup("CROP NAME", name),
                fieldGroup("QUANTITY", quantity),
                fieldGroup("UNIT", unit),
                fieldGroup("PRICE PER UNIT", price),
                submit,
                status
        );
    }

    // ----- ADD MATERIAL -----

    private VBox createAddMaterialPanel() {

        TextField name = new TextField();
        name.setPromptText("e.g. Urea fertilizer");

        TextField quantity = new TextField();
        quantity.setPromptText("e.g. 20");

        ComboBox<String> unit = unitBox();

        TextField price = new TextField();
        price.setPromptText("e.g. 950.00");

        Label status = statusLabel();

        Button submit = new Button("ADD MATERIAL");
        stylePrimary(submit);

        submit.setOnAction(event -> {
            Result result = controller.addMaterial(
                    name.getText(), quantity.getText(), price.getText(),
                    unit.getValue());

            show(status, result);

            if (result.success()) {
                name.clear();
                quantity.clear();
                price.clear();
                unit.setValue(null);
            }
        });

        return panel(
                heading("ADD MATERIAL"),
                fieldGroup("MATERIAL NAME", name),
                fieldGroup("QUANTITY", quantity),
                fieldGroup("UNIT", unit),
                fieldGroup("PRICE", price),
                submit,
                status
        );
    }

    // ----- EDIT / UPDATE -----

    private VBox createEditPanel() {

        ComboBox<String> itemBox = itemBox();

        Label info = new Label("No item selected.");
        info.setWrapText(true);

        TextField price = new TextField();
        price.setPromptText("New price per unit");

        Label status = statusLabel();

        Button update = new Button("UPDATE PRICE");
        stylePrimary(update);
        update.disableProperty().bind(
                itemBox.getSelectionModel().selectedItemProperty().isNull());

        itemBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    info.setText(describe(newValue));
                    price.clear();
                    status.setText("");
                });

        update.setOnAction(event -> {
            String name = itemBox.getValue();

            Result result = controller.updatePrice(name, price.getText());
            show(status, result);

            if (result.success()) {
                info.setText(describe(name));
                price.clear();
            }
        });

        return panel(
                heading("EDIT / UPDATE"),
                fieldGroup("SELECT ITEM", itemBox),
                caption("ITEM INFORMATION"),
                bordered(info),
                caption("UPDATED INFORMATION"),
                fieldGroup("NEW PRICE PER UNIT", price),
                update,
                status,
                hint("Only the price can be changed for now. Use Record Harvest, Use Material, or Buy & Sell to change stock.")
        );
    }

    // ----- DELETE -----

    private VBox createDeletePanel() {

        ComboBox<String> itemBox = itemBox();

        Label info = new Label("No item selected.");
        info.setWrapText(true);

        Label warning = new Label(
                "Archiving an item removes it from active inventory. "
                + "Its history and budgets remain available in reports.");
        warning.setWrapText(true);

        Label status = statusLabel();

        Button confirm = new Button("ARCHIVE ITEM");
        styleDanger(confirm);
        confirm.disableProperty().bind(
                itemBox.getSelectionModel().selectedItemProperty().isNull());

        itemBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    info.setText(describe(newValue));
                    status.setText("");
                });

        confirm.setOnAction(event -> {
            String name = itemBox.getValue();

            Result result = controller.delete(name);
            show(status, result);

            if (result.success()) {
                itemBox.getSelectionModel().clearSelection();
                itemBox.getItems().remove(name);
                info.setText("No item selected.");
            }
        });

        VBox confirmationArea = new VBox(12, warning, confirm);
        confirmationArea.setPadding(new Insets(12));
        confirmationArea.setStyle(BOX_STYLE);

        return panel(
                heading("DELETE"),
                fieldGroup("SELECT ITEM TO DELETE", itemBox),
                caption("ITEM INFORMATION"),
                bordered(info),
                caption("DELETE CONFIRMATION AREA"),
                confirmationArea,
                status
        );
    }

    // ----- helpers -----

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

    private static VBox bordered(Node content) {
        VBox box = new VBox(content);
        box.setPadding(new Insets(12));
        box.setMinHeight(70);
        box.setStyle(BOX_STYLE);
        return box;
    }

    private static Label hint(String text) {
        Label label = new Label(text);
        label.setStyle(HINT_STYLE);
        label.setWrapText(true);
        return label;
    }

    private static Label statusLabel() {
        Label label = new Label("");
        label.setWrapText(true);
        return label;
    }

    private static void show(Label status, Result result) {
        status.setStyle(result.success() ? OK_STYLE : BAD_STYLE);
        status.setText(result.message());
    }

    private static void stylePrimary(Button button) {
        button.setPrefHeight(45);
        button.setStyle(BUTTON_STYLE);
    }

    private static void styleDanger(Button button) {
        button.setPrefHeight(45);
        button.setStyle(DANGER_BUTTON_STYLE);
    }

    private ComboBox<String> unitBox() {
        ComboBox<String> box = new ComboBox<>(FXCollections.observableArrayList(UNITS));
        box.setPromptText("Select unit");
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private ComboBox<String> itemBox() {
        List<String> names = new ArrayList<>();

        for (ItemRow row : controller.items()) {
            names.add(row.selectionKey());
        }

        ComboBox<String> box = new ComboBox<>(FXCollections.observableArrayList(names));
        box.setPromptText("Select item");
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private String describe(String itemName) {
        return controller.find(itemName)
                .map(ItemRow::describe)
                .orElse("No item selected.");
    }
}
