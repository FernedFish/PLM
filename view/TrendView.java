package view;

import backend.quarter.QuarterPeriod;
import controller.TrendController.CropReport;
import controller.TrendController.QuarterRow;
import controller.TrendController;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The MARKET TREND screen: ranking table, bar chart, season recommendation
 * and the quarterly breakdown (keyed by year + quarter).
 */
public class TrendView {

    private static final String TITLE_STYLE = "-fx-font-size: 22px;";
    private static final String CAPTION_STYLE = "-fx-font-size: 12px; -fx-font-weight: bold;";
    private static final String MONO_STYLE = "-fx-font-family: 'Consolas'; -fx-font-size: 12px;";
    private static final String BOX_STYLE = "-fx-border-color: black; -fx-border-width: 1;";

    private final TrendController controller;

    public TrendView(TrendController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller is required.");
        }

        this.controller = controller;
    }

    public VBox createPanel(String action) {
        return switch (action) {
            case "VIEW TREND" -> buildTrend();
            case "VIEW MARKET PRICES" -> new MarketPriceView(app.AppContext.get().market()).createPanel();
            default -> throw new IllegalArgumentException("Unknown trend action: " + action);
        };
    }

    private VBox buildTrend() {

        // ----- ranking table -----
        TableView<CropReport> table = new TableView<>();
        table.setPlaceholder(new Label("No crops yet."));
        table.setPrefHeight(220);

        table.getColumns().add(column("Crop", r -> r.name(), 120));
        table.getColumns().add(column("Sold", r -> String.valueOf(r.sold()), 70));
        table.getColumns().add(column("Lifetime supply", r -> String.valueOf(r.totalAvailable()), 90));
        table.getColumns().add(column("Sold / supply", r -> String.format("%.1f%%", r.ratio()), 80));
        table.getColumns().add(column("Status", CropReport::status, 120));
        table.getColumns().add(column("Revenue", r -> String.format("₱%.2f", r.revenue()), 120));

        // ----- chart -----
        BarChart<String, Number> chart = new BarChart<>(new CategoryAxis(), new NumberAxis());
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(260);
        chart.setTitle("TOP CROPS BY UNITS SOLD");

        // ----- text areas -----
        Label recommendation = new Label("");
        recommendation.setWrapText(true);

        Label quarterly = new Label("");
        quarterly.setStyle(MONO_STYLE);
        quarterly.setWrapText(true);

        VBox quarterlyBox = new VBox(quarterly);
        quarterlyBox.setPadding(new Insets(12));
        quarterlyBox.setStyle(BOX_STYLE);

        CheckBox thisYear = new CheckBox("This year only");

        Runnable refresh = () -> {
            Integer year = thisYear.isSelected() ? LocalDate.now().getYear() : null;
            List<CropReport> reports = controller.reports(year);

            table.setItems(FXCollections.observableArrayList(reports));

            List<CropReport> bySold = new ArrayList<>(reports);
            bySold.sort(Comparator.comparingInt(CropReport::sold).reversed());

            XYChart.Series<String, Number> series = new XYChart.Series<>();

            for (int i = 0; i < Math.min(10, bySold.size()); i++) {
                CropReport report = bySold.get(i);
                series.getData().add(new XYChart.Data<>(report.name(), report.sold()));
            }

            chart.getData().clear();
            chart.getData().add(series);

            if (reports.isEmpty()) {
                recommendation.setText("No crops in inventory yet.");
            } else if (reports.get(0).ratio() == reports.get(reports.size() - 1).ratio()) {
                recommendation.setText("No clear difference in sold share between crops.");
            } else {
                CropReport best = reports.get(0);
                CropReport worst = reports.get(reports.size() - 1);

                recommendation.setText(String.format(
                        "HIGHEST SOLD SHARE: %s (%.1f%% sold, ₱%.2f revenue)%n"
                      + "LOWEST SOLD SHARE: %s (%.1f%% sold, ₱%.2f revenue)",
                        best.name(), best.ratio(), best.revenue(),
                        worst.name(), worst.ratio(), worst.revenue()));
            }

            quarterly.setText(quarterlyText(year));
        };

        thisYear.setOnAction(event -> refresh.run());
        refresh.run();

        return panel(
                heading("MARKET TREND"),
                recommendation,
                thisYear,
                new Label("Sold share compares selected-period sales with lifetime supply. Tied best quarters show the earliest."),
                chart,
                caption("CROP RANKING"),
                table,
                caption("QUARTERLY BREAKDOWN"),
                quarterlyBox
        );
    }

    private String quarterlyText(Integer year) {

        List<QuarterRow> rows = controller.quarterly(year);

        if (rows.isEmpty()) {
            return "No sales recorded yet.";
        }

        List<String> crops = controller.cropsInQuarters(rows);
        Map<String, QuarterPeriod> best = controller.bestQuarterPerCrop(year);

        StringBuilder text = new StringBuilder("QUARTERLY SALES\n");
        text.append(String.format("%-10s", "Quarter"));

        for (String crop : crops) {
            text.append(String.format(" %-12s", crop));
        }

        text.append('\n');

        for (QuarterRow row : rows) {
            text.append(String.format("%-10s", row.period()));

            for (String crop : crops) {
                int quantity = row.soldByCrop().getOrDefault(crop, 0);
                text.append(String.format(" %-12s", quantity == 0 ? "-" : quantity));
            }

            text.append('\n');
        }

        text.append("\nBEST QUARTER PER CROP\n");

        for (String crop : crops) {
            QuarterPeriod period = best.get(crop);

            if (period != null) {
                text.append(String.format("  %-14s -> %s%n", crop, period));
            }
        }

        return text.toString().trim();
    }

    // ----- helpers -----

    private static TableColumn<CropReport, String> column(
            String title,
            Function<CropReport, String> text,
            double width) {

        TableColumn<CropReport, String> column = new TableColumn<>(title);

        column.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(text.apply(cell.getValue())));
        column.setPrefWidth(width);

        return column;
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
}
