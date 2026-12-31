package io.github.raphaelgeiling.hausstudio.desktop.window;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

/** Connects the parts of the main window. */
public final class MainWindow {

    @FXML private Button menuButton;
    @FXML private SideMenu sideMenuController;

    @FXML
    private void initialize() {
        sideMenuController.openWith(menuButton);
    }
}
