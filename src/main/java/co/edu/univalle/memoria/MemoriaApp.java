package co.edu.univalle.memoria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Aplicación JavaFX "Bloques de memoria". */
public class MemoriaApp extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        Parent raiz = new FXMLLoader(MemoriaApp.class.getResource("view/memoria-view.fxml")).load();
        ventana.setTitle("Bloques de memoria");
        ventana.setScene(new Scene(raiz, 800, 660));
        ventana.setMinWidth(780);
        ventana.setMinHeight(640);
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}