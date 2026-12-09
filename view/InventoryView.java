package view;

import javafx.scene.Parent;

import java.util.List;

public class InventoryView {

    private final Parent view;

    public InventoryView(Runnable onBack) {
        view = ScreenTemplate.create(
                "INVENTORY",
                List.of(
                        "CROP INVENTORY TABLE\nCrop | Starting Quantity | Current Quantity | Unit",
                        "FARM MATERIALS TABLE\nMaterial | Quantity | Unit | Cost",
                        "ADD OR UPDATE ITEM FORM\nName | Quantity | Unit | Price",
                        "DELETE ITEM AREA"
                ),
                onBack
        );
    }

    public Parent getView() {
        return view;
    }
}
