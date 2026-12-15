package cl.duoc.andes;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    /** Hoja de estilos propia de la aplicación; la usan todas las vistas. */
    public static final String HOJA_DE_ESTILOS = "view/styles.css";

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource(HOJA_DE_ESTILOS).toExternalForm());
        stage.setTitle("Refugio Andino — Arriendo de equipos de montaña");
        stage.setMinWidth(1000);
        stage.setMinHeight(580);
        stage.setScene(scene);
        stage.show();
    }
}
