package view;

import javafx.scene.Parent;

import java.util.List;

public class BuySellView {

    private final Parent view;

    public BuySellView(Runnable onBack) {
        view = ScreenTemplate.create(
                "BUY & SELL",
                List.of(
                        "SELL GROWN CROP FORM\nSelect Crop | Quantity | Unit | Selling Price",
                        "BUY FARM MATERIAL FORM\nSelect Material | Quantity | Unit | Cost",
                        "TRANSACTION HISTORY TABLE\nDate | Type | Crop or Material | Quantity | Amount"
                ),
                onBack
        );
    }

    public Parent getView() {
        return view;
    }
}
