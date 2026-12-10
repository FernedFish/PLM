import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import view.LoginView;
import backend.storage.CsvStore;
import backend.transaction.BuySellService;
import java.nio.file.Path;

public class Main extends Application{

    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage){

        CsvStore store = new CsvStore(Path.of("data"));
        BuySellService service = new BuySellService(store);
        app.AppContext.initialize(service, store);
        LoginView landingPage = new LoginView();

        Scene scene = new Scene(landingPage.getView());
        stage.setMinWidth(1200);
        stage.setMinHeight(720);
        
        stage.setTitle("Planadong Magsasaka");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
        
    }
}
