
package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginPreview extends Application {

    @Override
    public void start(Stage stage) {

        var store = new backend.storage.CsvStore(java.nio.file.Path.of("data"));
        app.AppContext.initialize(new backend.transaction.BuySellService(store), store);
        LoginView loginView = new LoginView();

        Scene scene = new Scene(loginView.getView(), 1200, 720);

        stage.setTitle("PLM - Planadong Magsasaka");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
