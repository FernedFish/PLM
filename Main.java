import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import view.LoginView;
import backend.storage.CsvStore;
import backend.transaction.BuySellService;
import java.nio.file.Path;

//import backend.inventory;
//import backend.quarter.QuarterPeriod;
//import java.util.List;
//import view.LoginPreview;

public class Main extends Application{
    private BuySellService service;

    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage){

        service = new BuySellService(new CsvStore(Path.of("data")));
        app.AppContext.initialize(service);
        LoginView landingPage = new LoginView();

        //temporary screen ratio
        Scene scene = new Scene(landingPage.getView());
        stage.setMinWidth(1200);
        stage.setMinHeight(720);
        
        stage.setTitle("Planadong Magsasaka");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
        
    }
    
        // temporary comment
        // need to try if app launches
        /*
        QuarterPeriod current = QuarterPeriod.current();
        String quarter = current.getLabel();
        System.out.println("Current quarter: " + quarter);

        new Inventory("Rice", 55, "kg", 200, quarter).write();
        new Inventory("Corn", 30, "kg", 150, quarter).write();
        new Inventory("Tomato", 80, "lbs", 40, quarter).write();

        List<Inventory> items = Inventory.read();
        for (Inventory item : items) {
            System.out.println(item);

         */
}
