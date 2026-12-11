package view;

import backend.transaction.StockTransaction;
import backend.inventory.ItemType;
import backend.calculator.CropBudget;
import backend.transaction.TransactionType;
import controller.BuySellController;
import controller.BuySellController.ItemRow;
import controller.BuySellController.Result;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The BUY, SELL and TRANSACTION HISTORY screens.
 *
 * This class only builds JavaFX nodes and reacts to clicks.
 * All real work is done by BuySellController -> BuySellService.
 */
public class BuySellView {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final BuySellController controller;
    private final Consumer<String> createBudget;

    public BuySellView(BuySellController controller) {
        this(controller, null);
    }

    public BuySellView(BuySellController controller, Consumer<String> createBudget) {
        this.controller = controller;
        this.createBudget = createBudget;
    }

    /** Returns the screen for one action of the BUY & SELL section. */
    public VBox createPanel(String action) {

        switch (action) {

            case "BUY":
                return createTradePanel(TransactionType.BUY);

            case "SELL":
                return createTradePanel(TransactionType.SELL);

            case "TRANSACTION HISTORY":
                return createHistoryPanel();

            default:
                return new VBox(new Label("Unknown action: " + action));
        }
    }

    // BUY / SELL form
    private VBox createTradePanel(TransactionType type) {

        boolean isBuy = (type == TransactionType.BUY);

        ComboBox<String> itemBox = new ComboBox<>();
        itemBox.setPromptText(isBuy ? "Select material" : "Select crop");
        itemBox.setMaxWidth(Double.MAX_VALUE);

        for (ItemRow row : controller.items(isBuy ? ItemType.MATERIAL : ItemType.CROP)) {
            itemBox.getItems().add(row.name());
        }

        ComboBox<CropBudget> budgetBox = new ComboBox<>();
        budgetBox.setPromptText("Optional: select saved crop budget");
        budgetBox.setMaxWidth(Double.MAX_VALUE);
        budgetBox.setVisible(!isBuy);
        budgetBox.setManaged(!isBuy);
        budgetBox.setConverter(new javafx.util.StringConverter<CropBudget>() {
            public String toString(CropBudget b) {
                return b == null ? "" : b.getCropName() + " — yield " + b.getExpectedYield() + " — " + b.getId();
            }
            public CropBudget fromString(String value) { return null; }
        });
        Label stockInfo = new Label("");
        stockInfo.getStyleClass().add("plm-hint");
        stockInfo.managedProperty().bind(stockInfo.textProperty().isNotEmpty());
        stockInfo.visibleProperty().bind(stockInfo.textProperty().isNotEmpty());

        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity (whole number)");

        TextField priceField = new TextField();
        priceField.setPromptText(
            isBuy ? "Buying price per unit" : "Selling price per unit"
        );

        Label status = new Label("");
        status.setWrapText(true);
        Button createBudgetButton = new Button("CREATE CROP BUDGET");
        createBudgetButton.getStyleClass().add("plm-button");
        createBudgetButton.setVisible(false);
        createBudgetButton.setManaged(false);

        // Show the current stock whenever a product is picked
        itemBox.valueProperty().addListener(
            (observable, oldValue, newValue) -> {
                refreshStockInfo(newValue, stockInfo, isBuy);
                if (!isBuy) {
                    budgetBox.getSelectionModel().clearSelection();
                    budgetBox.getItems().setAll(controller.budgets(newValue));
                    if (budgetBox.getItems().size() == 1) budgetBox.getSelectionModel().selectFirst();
                }
            }
        );

        Button submit = new Button(isBuy ? "CONFIRM BUY" : "CONFIRM SELL");
        submit.setPrefHeight(45);
        submit.getStyleClass().add("plm-button");

        submit.setOnAction(event -> {

            Result result = isBuy
                ? controller.buy(itemBox.getValue(),
                                 quantityField.getText(),
                                 priceField.getText())
                : controller.sell(itemBox.getValue(),
                                  quantityField.getText(),
                                  priceField.getText(), budgetBox.getValue());

            status.getStyleClass().removeAll("plm-ok", "plm-bad");
            status.getStyleClass().add(result.success() ? "plm-ok" : "plm-bad");
            status.setText(result.message());

            if (result.success() && result.needsBudget() && createBudget != null) {
                String soldCrop = itemBox.getValue();
                createBudgetButton.setOnAction(e -> createBudget.accept(soldCrop));
                createBudgetButton.setVisible(true);
                createBudgetButton.setManaged(true);
            } else if (result.success()) {
                createBudgetButton.setVisible(false);
                createBudgetButton.setManaged(false);
            }

            if (result.success()) {
                quantityField.clear();
                refreshStockInfo(itemBox.getValue(), stockInfo, isBuy);

                // Observer pattern: low-stock alerts raised during this sale
                if (!result.alerts().isEmpty()) {
                    showAlert(String.join("\n", result.alerts()));
                }
            }
        });

        VBox budgetGroup = fieldGroup("CROP BUDGET (OPTIONAL)", budgetBox);
        budgetGroup.visibleProperty().bind(budgetBox.visibleProperty());
        budgetGroup.managedProperty().bind(budgetBox.managedProperty());

        Label budgetHint = new Label(
            "You can record the first sale now and create its crop budget afterward in Cost Calculator. Profit is unavailable for sales without a budget.");
        budgetHint.setWrapText(true);
        budgetHint.getStyleClass().add("plm-hint");
        budgetHint.setVisible(!isBuy);
        budgetHint.setManaged(!isBuy);

        return panel(
            heading(isBuy ? "BUY" : "SELL"),
            fieldGroup(isBuy ? "MATERIAL" : "CROP", itemBox),
            stockInfo,
            budgetGroup,
            budgetHint,
            fieldGroup("QUANTITY", quantityField),
            fieldGroup(isBuy ? "BUYING PRICE PER UNIT" : "SELLING PRICE PER UNIT", priceField),
            submit,
            status,
            createBudgetButton
        );
    }

    // Transaction history table
    private VBox createHistoryPanel() {

        TableView<StockTransaction> table = new TableView<>();
        table.setPlaceholder(new Label("No transactions yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.getColumns().add(column("Date",
            t -> t.recordedAt().format(TIME_FORMAT), 150));
        table.getColumns().add(column("Item",
            t -> t.itemName(), 150));
        table.getColumns().add(column("Type",
            t -> t.type().toString(), 80));
        table.getColumns().add(column("Quantity",
            t -> String.valueOf(t.quantity()), 90));
        table.getColumns().add(column("Unit price",
            t -> String.format("₱%.2f", t.unitPrice()), 110));
        table.getColumns().add(column("Total",
            t -> String.format("₱%.2f", t.getTotalAmount()), 120));
        table.getColumns().add(column("Estimated profit",
            t -> t.type() != TransactionType.SELL ? "—"
                : t.netProfit() == null ? "Unavailable"
                : String.format("₱%.2f", t.netProfit()), 150));

        table.setItems(FXCollections.observableArrayList(controller.history()));

        VBox.setVgrow(table, Priority.ALWAYS);

        VBox content = panel(heading("TRANSACTION HISTORY"), table);
        VBox.setVgrow(table, Priority.ALWAYS);

        return content;
    }

    // ----- layout helpers -----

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

    private static VBox fieldGroup(String captionText, Control control) {
        Label caption = new Label(captionText);
        caption.getStyleClass().add("plm-caption");

        control.setMaxWidth(Double.MAX_VALUE);

        return new VBox(6, caption, control);
    }

    // One text column of the history table
    private static TableColumn<StockTransaction, String> column(
        String title,
        Function<StockTransaction, String> text,
        double width
    ) {

        TableColumn<StockTransaction, String> column = new TableColumn<>(title);

        column.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(text.apply(cell.getValue()))
        );
        column.setPrefWidth(width);

        return column;
    }

    private void refreshStockInfo(String itemName, Label stockInfo, boolean isBuy) {

        stockInfo.setText(
            controller.find(itemName, isBuy ? ItemType.MATERIAL : ItemType.CROP)
                .map(row -> String.format(
                    "In stock: %d   |   Price on record: ₱%.2f",
                    row.quantity(), row.price()))
                .orElse("")
        );
    }

    private void showAlert(String text) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Low stock");
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}
