package io.github.raphaelgeiling.hausstudio.desktop.app;

import atlantafx.base.theme.PrimerLight;
import io.github.raphaelgeiling.hausstudio.desktop.window.AdaptiveStyle;
import java.io.IOException;
import java.util.ResourceBundle;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HeaderBar;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Opens the main window in full screen. It is closed with the menu or Alt + F4. */
public final class HausstudioApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        ResourceBundle texts = ResourceBundle.getBundle("i18n.messages");
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/main-window.fxml"), texts);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        stage.setTitle(texts.getString("app.title"));
        for (int size : new int[] {16, 32, 48, 256}) {
            stage.getIcons()
                    .add(new Image(getClass().getResourceAsStream("/icons/app-" + size + ".png")));
        }
        stage.initStyle(StageStyle.EXTENDED);
        HeaderBar.setPrefButtonHeight(stage, 0);
        stage.setScene(scene);
        AdaptiveStyle.install(stage);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
    }
}
