package view;

import javafx.scene.Parent;

import java.util.List;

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

    public Parent getView() {
        return view;
    }
}
