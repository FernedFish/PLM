package app;
import src.observer.LowStockAlertObserver;
import src.transaction.BuySellService;
import controller.*;

/** Controllers sharing the CSV service created at startup. */
public final class AppContext {
    private static AppContext instance;
    private final BuySellController buySellController;
    private final InventoryController inventoryController;
    private final CalculatorController calculatorController;
    private final TrendController trendController;
    private final src.auth.AuthService auth;
    private final src.market.MarketPriceService market;
    public src.auth.AuthService auth() { return auth; }
    public src.market.MarketPriceService market() { return market; }

    private AppContext(BuySellService service, src.storage.CsvStore store) {
        auth = new src.auth.AuthService(store);
        market = new src.market.MarketPriceService(store);
        buySellController = new BuySellController(service);
        inventoryController = new InventoryController(service);
        calculatorController = new CalculatorController(service);
        trendController = new TrendController(service);
        service.addObserver(new LowStockAlertObserver(10, buySellController::collectAlert));
    }
    public static void initialize(BuySellService service, src.storage.CsvStore store) {
        if (service == null) throw new IllegalArgumentException("Service is required.");
        if (instance != null) throw new IllegalStateException("Already initialized.");
        instance = new AppContext(service, store);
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
