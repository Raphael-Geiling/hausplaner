package io.github.raphaelgeiling.hausstudio.desktop.app;

import atlantafx.base.theme.PrimerLight;
import io.github.raphaelgeiling.hausstudio.desktop.window.AdaptiveStyle;
import java.io.IOException;
import java.util.ResourceBundle;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.HeaderBar;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Opens the main window. */
public final class HausstudioApp extends Application {

    private static final double RESTORED_SCREEN_SHARE = 0.9;

    @Override
    public void start(Stage stage) throws IOException {
        setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        ResourceBundle texts = ResourceBundle.getBundle("i18n.messages");
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/main-window.fxml"), texts);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        Scene scene =
                new Scene(
                        root,
                        screen.getWidth() * RESTORED_SCREEN_SHARE,
                        screen.getHeight() * RESTORED_SCREEN_SHARE);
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
        stage.setMaximized(true);
        stage.show();
    }
}
