package view;

import backend.transaction.BuySellService;
import backend.trend.CropTrend;
import javafx.scene.Parent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrendView {

    private final Parent view;

    public TrendView(Runnable onBack) {
        view = ScreenTemplate.create(
                "CROP TRENDS",
                List.of(
                        "CROP PERFORMANCE TABLE\nCrop | Harvested | Sold | Share Sold | Revenue",
                        "MOST SOLD CROP",
                        "LEAST SOLD CROP",
                        "SALES BY GROWING PERIOD CHART"
                ),
                onBack
        );
    }

    public TrendView(Runnable onBack, BuySellService service) {
        if (service == null) throw new IllegalArgumentException("Service is required.");
        CropTrend.Report report = CropTrend.analyze(
                service.getAllItems(), service.getTransactions());
        List<String> sections = new ArrayList<>();
        StringBuilder crops = new StringBuilder("CROP PERFORMANCE TABLE\n");
        if (report.crops().isEmpty()) crops.append("No crops added yet.");
        for (CropTrend.CropPerformance crop : report.crops()) {
            crops.append(String.format(Locale.ROOT,
                    "%n%s: %d sold / %d available (%.1f%%), revenue ₱%.2f, estimated profit ₱%.2f",
                    crop.name(), crop.sold(), crop.available(), crop.soldPercent(),
                    crop.revenue(), crop.estimatedProfit()));
        }
        sections.add(crops.toString());
        sections.add("MOST SOLD CROP\n"
                + (report.mostSoldCrop() == null ? "No clear leader yet." : report.mostSoldCrop()));
        sections.add("LEAST SOLD CROP\n"
                + (report.leastSoldCrop() == null ? "No clear lowest crop yet." : report.leastSoldCrop()));
        StringBuilder quarters = new StringBuilder("SALES BY YEAR AND QUARTER\n");
        if (report.quarters().isEmpty()) quarters.append("No sales recorded yet.");
        for (CropTrend.QuarterSales period : report.quarters()) {
            quarters.append(String.format(Locale.ROOT, "%n%s — %s: %d sold, ₱%.2f revenue",
                    period.period(), period.cropName(), period.sold(), period.revenue()));
        }
        sections.add(quarters.toString());
        view = ScreenTemplate.create("CROP TRENDS", sections, onBack);
    }

    public Parent getView() {
        return view;
    }
}
