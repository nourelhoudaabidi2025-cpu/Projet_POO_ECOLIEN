
package ecoliens.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        EcranConnexion ecran = new EcranConnexion(stage);

        Scene scene = new Scene(ecran.getVue(), 600, 450);

        stage.setTitle("ECOLIEN - Connexion");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
