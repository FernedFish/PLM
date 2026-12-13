package view;

import controller.TrendController;
import controller.TrendController.CropReport;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import src.market.MarketPriceService;
import src.market.MarketPriceService.Quote;

import java.util.List;
import java.util.function.Function;

/** Builds the combined sales and market preview shown from the dashboard menu. */
final class TrendOverviewView {
    private final TrendController trends;
    private final MarketPriceService market;
    private final Runnable showFullTrend;
    private final Runnable showMarketPrices;

    TrendOverviewView(TrendController trends, MarketPriceService market,
                      Runnable showFullTrend, Runnable showMarketPrices) {
        this.trends = trends;
        this.market = market;
        this.showFullTrend = showFullTrend;
        this.showMarketPrices = showMarketPrices;
    }

    VBox createPanel() {
        Label title = new Label("CROP TRENDS & MARKET PRICES");
        title.getStyleClass().add("plm-heading");
        Label subtitle = new Label("A quick look at sales performance and recent market observations.");
        subtitle.getStyleClass().add("plm-hint");

        VBox trendPreview = createTrendPreview();
        VBox marketPreview = createMarketPreview();
        HBox previews = new HBox(20, trendPreview, marketPreview);
        HBox.setHgrow(trendPreview, Priority.ALWAYS);
        HBox.setHgrow(marketPreview, Priority.ALWAYS);
        trendPreview.setMaxWidth(Double.MAX_VALUE);
        marketPreview.setMaxWidth(Double.MAX_VALUE);

        VBox content = new VBox(18, title, subtitle, previews);
        content.setPadding(new Insets(24));
        content.getStyleClass().add("plm-card");
        VBox.setVgrow(previews, Priority.ALWAYS);
        return content;
    }

    private VBox createTrendPreview() {
        Label title = new Label("SALES TREND");
        title.getStyleClass().add("plm-caption");
        Label chartTitle = new Label("TOP CROPS BY UNITS SOLD");
        chartTitle.getStyleClass().add("plm-hint");
        BarChart<String, Number> chart = new BarChart<>(new CategoryAxis(), new NumberAxis());
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(220);
        chart.setMinHeight(180);
        chart.setTitle(null);

        List<CropReport> reports = trends.reports(null);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        reports.stream()
            .sorted((a, b) -> Integer.compare(b.sold(), a.sold()))
            .limit(5)
            .forEach(report -> series.getData().add(
                new XYChart.Data<>(report.name(), report.sold())));
        chart.getData().setAll(series);

        TableView<CropReport> table = new TableView<>();
        table.setPlaceholder(new Label("Record crop sales to see the trend."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(170);
        table.setMinHeight(130);
        table.getColumns().add(previewColumn("Crop", CropReport::name));
        table.getColumns().add(previewColumn("Sold", r -> Integer.toString(r.sold())));
        table.getColumns().add(previewColumn("Sold share", r -> String.format("%.1f%%", r.ratio())));
        table.getItems().setAll(reports.stream().limit(5).toList());

        Button fullTrend = new Button("VIEW FULL TREND →");
        fullTrend.getStyleClass().add("plm-button");
        HBox action = new HBox(fullTrend);
        action.setAlignment(Pos.CENTER_RIGHT);
        fullTrend.setOnAction(event -> showFullTrend.run());

        VBox card = new VBox(12, title, chartTitle, chart, table, action);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("plm-inset");
        VBox.setVgrow(chart, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private VBox createMarketPreview() {
        Label title = new Label("LATEST 10 MARKET PRICE OBSERVATIONS");
        title.getStyleClass().add("plm-caption");
        TableView<Quote> table = new TableView<>();
        table.setPlaceholder(new Label("No market observations yet."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(330);
        table.getColumns().add(previewColumn("Crop", Quote::crop));
        table.getColumns().add(previewColumn("Price", q -> String.format("₱%.2f / %s", q.price(), q.unit())));
        table.getColumns().add(previewColumn("Date", q -> q.date().toString()));
        table.getItems().setAll(market.all().stream().limit(10).toList());

        Button record = new Button("＋ RECORD OBSERVATION");
        record.getStyleClass().add("plm-button");
        record.setOnAction(event -> showMarketPrices.run());

        HBox footer = new HBox(record);
        footer.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(14, title, table, footer);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("plm-inset");
        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private static <T> TableColumn<T, String> previewColumn(String title,
            Function<T, String> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }
}
