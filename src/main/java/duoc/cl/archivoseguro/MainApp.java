package duoc.cl.archivoseguro;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        StackPane raiz = new StackPane(new Label("ArchivoSeguro - proyecto listo"));
        stage.setTitle("ArchivoSeguro");
        stage.setScene(new Scene(raiz, 800, 500));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
