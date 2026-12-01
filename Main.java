import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import view.LoginView;

import backend.Inventory;
import backend.quarter.QuarterPeriod;
import java.util.List;

public class Main extends Application{

    @Override
    public void start(Stage stage){
        //temporary screen ratio
        Scene scene = new Scene(new LoginView().getView, 900, 600);
        stage.setTitle("Planadong Magsasaka");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args)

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
    }
}
