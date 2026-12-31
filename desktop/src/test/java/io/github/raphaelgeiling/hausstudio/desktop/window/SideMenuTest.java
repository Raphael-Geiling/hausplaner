package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks opening and closing of the main menu in a small real window. */
class SideMenuTest {

    private final Button menuButton = new Button("menu");
    private final Button otherButton = new Button("other");
    private Stage stage;
    private Parent menu;

    /** Shows the menu above two buttons and waits until the window has the focus. */
    @BeforeEach
    void showWindow() throws Exception {
        CompletableFuture<Void> focused = new CompletableFuture<>();
        JavaFxThread.run(() -> {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource("/fxml/side-menu.fxml"),
                            ResourceBundle.getBundle("i18n.messages"));
            menu = loader.load();
            loader.<SideMenu>getController().openWith(menuButton);

            stage = new Stage();
            stage.setScene(new Scene(new StackPane(new HBox(menuButton, otherButton), menu)));
            stage.focusedProperty().subscribe(value -> completeIf(value, focused));
            stage.show();
            stage.requestFocus();
        });
        focused.get(10, TimeUnit.SECONDS);
    }

    @AfterEach
    void closeWindow() throws Exception {
        JavaFxThread.run(() -> stage.close());
    }

    @Test
    void clickOnTheButtonOpensTheMenu() throws Exception {
        JavaFxThread.run(() -> {
            assertFalse(isOpen());
            menuButton.fire();
            assertTrue(isOpen());
        });
    }

    @Test
    void escapeClosesTheMenu() throws Exception {
        JavaFxThread.run(() -> {
            menuButton.fire();
            pressEscape();
            assertFalse(isOpen());
        });
    }

    @Test
    void menuClosesWhenTheFocusLeavesIt() throws Exception {
        JavaFxThread.run(() -> {
            menuButton.fire();
            otherButton.requestFocus();
            assertFalse(isOpen());
        });
    }

    @Test
    void closingAgainDoesNotMoveTheFocus() throws Exception {
        JavaFxThread.run(() -> {
            menuButton.fire();
            pressEscape();
            otherButton.requestFocus();
            pressEscapeOn(menu);
            assertSame(otherButton, stage.getScene().getFocusOwner());
        });
    }

    private boolean isOpen() {
        return menuButton.getPseudoClassStates().contains(PseudoClass.getPseudoClass("open"));
    }

    private void pressEscape() {
        pressEscapeOn(stage.getScene().getFocusOwner());
    }

    private static void pressEscapeOn(Node node) {
        Event.fireEvent(
                node,
                new KeyEvent(
                        KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
    }

    private static void completeIf(boolean value, CompletableFuture<Void> future) {
        if (value) {
            future.complete(null);
        }
    }
}
