package view;
import backend.market.MarketPriceService;
import backend.market.MarketPriceService.Quote;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;
public final class MarketPriceView {
    private final MarketPriceService service;
    public MarketPriceView(MarketPriceService service) { this.service = service; }
    public VBox createPanel() {
        Label title = new Label("MARKET PRICES"); title.setStyle("-fx-font-size: 22px;");
        Label note = new Label("Manually recorded observations. These prices do not change your inventory prices."); note.setWrapText(true);
        TableView<Quote> table = new TableView<>(); table.setPrefHeight(240);
        table.getColumns().add(column("Crop",Quote::crop)); table.getColumns().add(column("Unit",Quote::unit));
        table.getColumns().add(column("Price",q -> String.format("₱%.2f",q.price())));
        table.getColumns().add(column("Date",q -> q.date().toString())); table.getColumns().add(column("Market/source",Quote::source));
        TextField crop = new TextField(); crop.setPromptText("Crop name");
        TextField unit = new TextField(); unit.setPromptText("Unit, e.g. kg");
        TextField price = new TextField(); price.setPromptText("Price per unit");
        TextField source = new TextField(); source.setPromptText("Market or source");
        DatePicker date = new DatePicker(LocalDate.now());
        Label status = new Label(); status.setWrapText(true);
        Button save = new Button("SAVE PRICE"); Button clear = new Button("NEW ENTRY"); Button delete = new Button("DELETE SELECTED PRICE");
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
                refresh.run(); clear.fire(); status.setText("Market price saved.");
            } catch (IllegalArgumentException | java.io.UncheckedIOException error) { status.setText(error instanceof NumberFormatException ? "Enter a numeric price." : error.getMessage()); }
        });
        delete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        delete.setOnAction(e -> {
            Quote selected = table.getSelectionModel().getSelectedItem(); if(selected==null)return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,"Delete this market price observation?",ButtonType.YES,ButtonType.NO);
            if(confirm.showAndWait().orElse(ButtonType.NO)!=ButtonType.YES)return;
            try {service.delete(selected.id());refresh.run();clear.fire();status.setText("Price deleted.");}
            catch(java.io.UncheckedIOException error){status.setText("Could not save price changes.");}
        });
        VBox panel = new VBox(12,title,note,table,crop,unit,price,date,source,new HBox(10,save,clear,delete),status);
        panel.setPadding(new Insets(20));return panel;
    }
    private TableColumn<Quote,String> column(String title, Function<Quote,String> value) {
        TableColumn<Quote,String> c = new TableColumn<>(title); c.setPrefWidth(140);
        c.setCellValueFactory(row -> new ReadOnlyStringWrapper(value.apply(row.getValue())));return c;
    }
}
