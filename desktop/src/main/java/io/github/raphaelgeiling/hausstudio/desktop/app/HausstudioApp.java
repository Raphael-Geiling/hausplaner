package io.github.raphaelgeiling.hausstudio.desktop.app;

import java.io.IOException;
import java.util.ResourceBundle;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/** Opens the main window. */
public final class HausstudioApp extends Application {

    private static final double INITIAL_WIDTH = 1280;
    private static final double INITIAL_HEIGHT = 800;

    @Override
    public void start(Stage stage) throws IOException {
        ResourceBundle texts = ResourceBundle.getBundle("i18n.messages");
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/main-window.fxml"), texts);

        Scene scene = new Scene(root, INITIAL_WIDTH, INITIAL_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        stage.setTitle(texts.getString("app.title"));
        for (int size : new int[] {16, 32, 48, 256}) {
            stage.getIcons()
                    .add(new Image(getClass().getResourceAsStream("/icons/app-" + size + ".png")));
        }
        stage.setScene(scene);
        stage.show();
    }
}
