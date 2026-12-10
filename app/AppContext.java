package app;
import backend.observer.LowStockAlertObserver;
import backend.transaction.BuySellService;
import controller.*;
/** Controllers sharing the CSV service created at startup. */
public final class AppContext {
    private static AppContext instance;
    private final BuySellController buySellController;
    private final InventoryController inventoryController;
    private final CalculatorController calculatorController;
    private final TrendController trendController;
    private AppContext(BuySellService service) {
        buySellController = new BuySellController(service);
        inventoryController = new InventoryController(service);
        calculatorController = new CalculatorController(service);
        trendController = new TrendController(service);
        service.addObserver(new LowStockAlertObserver(10, buySellController::collectAlert));
    }
    public static void initialize(BuySellService service) {
        if (service == null) throw new IllegalArgumentException("Service is required.");
        if (instance != null) throw new IllegalStateException("Already initialized.");
        instance = new AppContext(service);
    }
    public static AppContext get() {
        if (instance == null) throw new IllegalStateException("Start the app through Main.");
        return instance;
    }
    public BuySellController buySell() { return buySellController; }
    public InventoryController inventory() { return inventoryController; }
    public CalculatorController calculator() { return calculatorController; }
    public TrendController trends() { return trendController; }
}
