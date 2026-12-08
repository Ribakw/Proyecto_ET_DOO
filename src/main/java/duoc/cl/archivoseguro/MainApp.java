package duoc.cl.archivoseguro;

import duoc.cl.archivoseguro.controller.PrincipalController;
import duoc.cl.archivoseguro.dao.OrdenDigitalizacionDAOImpl;
import duoc.cl.archivoseguro.dao.OrganizacionDAOImpl;
import duoc.cl.archivoseguro.repository.ArchivoSeguroRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/duoc/cl/archivoseguro/view/principal.fxml"));
        Parent raiz = loader.load();
        PrincipalController controlador = loader.getController();

        stage.setTitle("ArchivoSeguro - Gestión de digitalización documental");
        stage.setScene(new Scene(raiz, 1000, 620));
        stage.setMinWidth(860);
        stage.setMinHeight(520);
        stage.show();

        ArchivoSeguroRepository repository =
                new ArchivoSeguroRepository(new OrganizacionDAOImpl(), new OrdenDigitalizacionDAOImpl());
        controlador.setRepository(repository);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
