package io.github.raphaelgeiling.hausstudio.desktop.window;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.KeyEvent;

/** Connects the parts of the main window. */
public final class MainWindow {

    @FXML private Button menuButton;
    @FXML private Node viewArea;
    @FXML private SideMenu sideMenuController;

    @FXML
    private void initialize() {
        sideMenuController.openWith(menuButton, viewArea);
    }

    /** Stops arrow keys that nothing uses, JavaFX would select the divider with them. */
    @FXML
    private void ignoreArrowKey(KeyEvent event) {
        if (event.getCode().isArrowKey()) {
            event.consume();
        }
    }
}
