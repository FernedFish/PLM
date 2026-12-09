package view;

import javafx.scene.Parent;

import java.util.List;

public class CalculatorView {

    private final Parent view;

    public CalculatorView(Runnable onBack) {
        view = ScreenTemplate.create(
                "COST CALCULATOR",
                List.of(
                        "CROP AND GROWING PERIOD",
                        "MATERIALS USED TABLE\nMaterial | Quantity Used | Unit Cost | Total Cost",
                        "OTHER GROWING COSTS\nLabor | Water | Other",
                        "EXPECTED YIELD AND SELLING PRICE",
                        "CALCULATION RESULTS\nTotal Cost | Cost per Unit | Break-Even Price | Estimated Profit"
                ),
                onBack
        );
    }

    public Parent getView() {
        return view;
    }
}
