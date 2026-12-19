package com.Controllers;

import com.Repositories.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 1720, 800);
        stage.setTitle("Controle de Contas");
        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        String fileName = fxml + ".fxml";
        String[] candidates = {
            fileName,                        // com/Controllers/primary.fxml
            "/com/Controllers/" + fileName,  // absoluto no mesmo pacote
            "/com/example/" + fileName,      // padrão do arquétipo JavaFX
            "/" + fileName                   // raiz de src/main/resources
        };

        URL resource = null;
        for (String path : candidates) {
            resource = App.class.getResource(path);
            if (resource != null) {
                break;
            }
        }

        if (resource == null) {
            throw new IOException(
                "FXML não encontrado para '" + fxml + "'. Verifique onde primary.fxml está em src/main/resources."
            );
        }

        FXMLLoader fxmlLoader = new FXMLLoader(resource);
        return fxmlLoader.load();
    }

    @Override
    public void stop() {
        JpaUtil.closeIfInitialized();
    }

    public static void main(String[] args) {
        launch();
    }
}