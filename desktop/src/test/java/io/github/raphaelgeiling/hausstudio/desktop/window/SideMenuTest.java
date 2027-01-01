package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ResourceBundle;
import javafx.css.PseudoClass;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks opening and closing of the main menu in a small real window. */
class SideMenuTest {

    private final Button menuButton = new Button("menu");
    private final Button otherButton = new Button("other");
    private Scene scene;
    private Stage stage;
    private Parent menu;

    /** Shows the menu above two buttons. */
    @BeforeEach
    void showWindow() throws Exception {
        JavaFxThread.run(() -> {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource("/fxml/side-menu.fxml"),
                            ResourceBundle.getBundle("i18n.messages"));
            menu = loader.load();
            loader.<SideMenu>getController().openWith(menuButton, new Region());
            scene = new Scene(new StackPane(new HBox(menuButton, otherButton), menu));
        });
        stage = JavaFxThread.show(scene);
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
    void closingReturnsTheFocus() throws Exception {
        JavaFxThread.run(() -> {
            otherButton.requestFocus();
            menuButton.fire();
            pressEscape();
            assertSame(otherButton, scene.getFocusOwner());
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
            TestKeys.press(menu, KeyCode.ESCAPE);
            assertSame(otherButton, scene.getFocusOwner());
        });
    }

    private boolean isOpen() {
        return menuButton.getPseudoClassStates().contains(PseudoClass.getPseudoClass("open"));
    }

    private void pressEscape() {
        TestKeys.press(scene.getFocusOwner(), KeyCode.ESCAPE);
    }
}
