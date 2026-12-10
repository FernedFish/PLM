package view;
import backend.market.MarketPriceService;
import backend.market.MarketPriceService.Quote;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.Node;
import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;
public final class MarketPriceView {
    private final MarketPriceService service;
    public MarketPriceView(MarketPriceService service) { this.service = service; }
    public VBox createPanel() {
        Label title = new Label("MARKET PRICES"); title.getStyleClass().add("plm-heading");
        Label note = new Label("Manually recorded observations. These prices do not change your inventory prices."); note.setWrapText(true); note.getStyleClass().add("plm-hint");
        TableView<Quote> table = new TableView<>(); table.setPlaceholder(new Label("No market prices recorded yet.")); table.setPrefHeight(240);
        table.getColumns().add(column("Crop",Quote::crop)); table.getColumns().add(column("Unit",Quote::unit));
        table.getColumns().add(column("Price",q -> String.format("₱%.2f",q.price())));
        table.getColumns().add(column("Date",q -> q.date().toString())); table.getColumns().add(column("Market/source",Quote::source));
        TextField crop = new TextField(); crop.setPromptText("Crop name");
        TextField unit = new TextField(); unit.setPromptText("Unit, e.g. kg");
        TextField price = new TextField(); price.setPromptText("Price per unit");
        TextField source = new TextField(); source.setPromptText("Market or source");
        DatePicker date = new DatePicker(LocalDate.now());
        Label status = new Label(); status.setWrapText(true);
        Button save = new Button("SAVE PRICE"); save.getStyleClass().add("plm-button");
        Button clear = new Button("NEW ENTRY"); clear.getStyleClass().add("plm-button");
        Button delete = new Button("DELETE SELECTED PRICE"); delete.getStyleClass().addAll("plm-button","plm-button-danger");
        Runnable refresh = () -> table.getItems().setAll(service.all()); refresh.run();
        table.getSelectionModel().selectedItemProperty().addListener((o,a,q) -> {
            if(q != null) {crop.setText(q.crop());unit.setText(q.unit());price.setText(Double.toString(q.price()));source.setText(q.source());date.setValue(q.date());}
        });
        clear.setOnAction(e -> { table.getSelectionModel().clearSelection(); crop.clear();unit.clear();price.clear();source.clear();date.setValue(LocalDate.now()); });
        save.setOnAction(e -> {
            try {
                Quote selected = table.getSelectionModel().getSelectedItem();
                service.save(new Quote(selected == null ? UUID.randomUUID().toString() : selected.id(),crop.getText(),unit.getText(),
                        Double.parseDouble(price.getText().trim()),date.getValue(),source.getText()));
                refresh.run(); clear.fire(); markStatus(status, true); status.setText("Market price saved.");
            } catch (IllegalArgumentException | java.io.UncheckedIOException error) {
                markStatus(status, false);
                status.setText(error instanceof NumberFormatException ? "Enter a numeric price." : error.getMessage());
            }
        });
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.setOnAction(e -> {
            Quote selected = table.getSelectionModel().getSelectedItem(); if(selected==null)return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,"Delete this market price observation?",ButtonType.YES,ButtonType.NO);
            if(confirm.showAndWait().orElse(ButtonType.NO)!=ButtonType.YES)return;
            try {service.delete(selected.id());refresh.run();clear.fire();markStatus(status, true);status.setText("Price deleted.");}
            catch(java.io.UncheckedIOException error){markStatus(status, false);status.setText("Could not save price changes.");}
        });
        HBox buttons = new HBox(12, save, clear, delete);
        VBox panel = new VBox(14,title,note,
                field("CROP",crop),
                field("UNIT",unit),
                field("PRICE PER UNIT",price),
                field("MARKET / SOURCE",source),
                field("DATE",date),
                buttons,status,table);
        panel.setPadding(new Insets(26));
        panel.getStyleClass().add("plm-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        return panel;
    }
    private TableColumn<Quote,String> column(String title, Function<Quote,String> value) {
        TableColumn<Quote,String> c = new TableColumn<>(title); c.setPrefWidth(140);
        c.setCellValueFactory(row -> new ReadOnlyStringWrapper(value.apply(row.getValue())));return c;
    }
    private static VBox field(String captionText, Control control) {
        Label caption = new Label(captionText);
        caption.getStyleClass().add("plm-caption");
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(6, caption, control);
    }
    private static void markStatus(Label status, boolean ok) {
        status.getStyleClass().removeAll("plm-ok","plm-bad");
        status.getStyleClass().add(ok ? "plm-ok" : "plm-bad");
    }
}
