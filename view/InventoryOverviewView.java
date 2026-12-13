package view;

import controller.InventoryController;
import controller.InventoryController.ItemRow;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Builds the inventory summary on the dashboard's home page. */
final class InventoryOverviewView {
    private final InventoryController inventory;
    private final BiConsumer<Node, Integer> entrance;

    InventoryOverviewView(InventoryController inventory, BiConsumer<Node, Integer> entrance) {
        this.inventory = inventory;
        this.entrance = entrance;
    }

    VBox createPanel() {
        Label title = new Label("INVENTORY OVERVIEW");
        title.getStyleClass().add("dashboard-overview-title");
        Label subtitle = new Label("Your crops and farm materials at a glance.");
        subtitle.getStyleClass().add("dashboard-overview-subtitle");

        Rectangle accent = new Rectangle(65, 3);
        accent.setFill(Color.web("#4BBE76"));

        VBox heading = new VBox(8, title, subtitle, accent);
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox cropInventory = createTableCard(
            "CROP INVENTORY TABLE", inventory.crops(),
            List.of("Crop", "Starting Quantity", "Current Quantity", "Unit"),
            List.of(ItemRow::name, row -> Integer.toString(row.startingQuantity()),
                row -> Integer.toString(row.quantity()), ItemRow::unit));

        VBox materialInventory = createTableCard(
            "FARM MATERIALS TABLE", inventory.materials(),
            List.of("Material", "Quantity", "Unit", "Cost"),
            List.of(ItemRow::name, row -> Integer.toString(row.quantity()),
                ItemRow::unit, row -> String.format("₱%.2f", row.price())));

        VBox.setVgrow(cropInventory, Priority.ALWAYS);
        VBox.setVgrow(materialInventory, Priority.ALWAYS);

        VBox content = new VBox(22, heading, cropInventory, materialInventory);
        content.setAlignment(Pos.TOP_LEFT);

        entrance.accept(heading, 160);
        entrance.accept(cropInventory, 260);
        entrance.accept(materialInventory, 360);
        return content;
    }

    private static VBox createTableCard(String titleText, List<ItemRow> rows,
                                        List<String> headings,
                                        List<Function<ItemRow, String>> values) {
        Circle dot = new Circle(4);
        dot.setFill(Color.web("#55C47D"));
        dot.setEffect(new DropShadow(12, Color.web("#25A85A")));

        Label title = new Label(titleText);
        title.getStyleClass().add("dashboard-table-title");
        HBox titleRow = new HBox(10, dot, title);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        TableView<ItemRow> body = new TableView<>();
        body.setPlaceholder(new Label("No items yet. Add them through Inventory."));
        body.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        body.setPrefHeight(210);
        for (int i = 0; i < headings.size(); i++) {
            Function<ItemRow, String> value = values.get(i);
            TableColumn<ItemRow, String> column = new TableColumn<>(headings.get(i));
            column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
            body.getColumns().add(column);
        }
        body.getItems().setAll(rows);
        body.getStyleClass().add("dashboard-table");
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox card = new VBox(16, titleRow, body);
        card.setPadding(new Insets(24));
        card.setMinHeight(170);
        card.getStyleClass().add("dashboard-card");
        card.setEffect(new DropShadow(35, 0, 15, Color.rgb(0, 0, 0, 0.4)));
        return card;
    }
}
