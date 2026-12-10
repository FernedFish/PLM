package app;

import backend.observer.LowStockAlertObserver;
import backend.transaction.BuySellService;
import controller.BuySellController;
import controller.CalculatorController;
import controller.InventoryController;
import controller.TrendController;

public final class AppContext {

    private static final int LOW_STOCK_THRESHOLD = 10;
    private static AppContext instance;

    // ---- services: the shared state ----
    private final BuySellService buySellService = new BuySellService();
    // private final AuthService authService = new AuthService();

    // ---- controllers: thin glue over those services ----
    private final BuySellController buySellController = new BuySellController(buySellService);
    private final InventoryController inventoryController = new InventoryController(buySellService);
    private final CalculatorController calculatorController = new CalculatorController();
    private final TrendController trendController = new TrendController(buySellService);
    // private final AuthController authController = new AuthController(authService);

    private AppContext() {
        // The observer needs the controller to exist first, so this stays in the constructor.
        buySellService.addObserver(
            new LowStockAlertObserver(LOW_STOCK_THRESHOLD, buySellController::collectAlert));

        seedDemoData();
    }

    // TEMPORARY: lets you try every screen before the real data is entered.
    // Delete this method and its call once you are done demoing.
    private void seedDemoData() {
        buySellService.addCrop("Rice", 200, 25.0);
        buySellService.addCrop("Corn", 150, 18.0);
        buySellService.addCrop("Tomato", 15, 40.0);   // low on purpose: one sale triggers the alert

        // A few sales so MARKET TREND has something to show on first run.
        buySellService.sell("Rice", 40, 30.0);
        buySellService.sell("Corn", 25, 22.0);
        buySellService.sell("Tomato", 6, 55.0);
    }

    public static AppContext get() {
        if (instance == null) instance = new AppContext();
        return instance;
    }

    public BuySellController buySell()            { return buySellController; }
    public InventoryController inventory()        { return inventoryController; }
    public CalculatorController calculator()      { return calculatorController; }
    public TrendController trends()               { return trendController; }
    // public AuthController auth()                  { return authController; }
}
