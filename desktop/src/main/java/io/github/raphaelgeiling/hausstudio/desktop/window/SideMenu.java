package io.github.raphaelgeiling.hausstudio.desktop.window;

import io.github.raphaelgeiling.hausstudio.desktop.control.Motion;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

/** Main menu that slides in from the left above the drawing area. */
public final class SideMenu {

    private static final Duration OPEN_DELAY = Duration.millis(150);
    private static final Duration CLOSE_DELAY = Duration.millis(400);
    private static final double SLIDE_MILLIS = 240;
    private static final Interpolator SLIDE_CURVE = Interpolator.SPLINE(0.2, 0, 0, 1);
    private static final PseudoClass OPEN = PseudoClass.getPseudoClass("open");

    private final PauseTransition openLater = new PauseTransition(OPEN_DELAY);
    private final PauseTransition closeLater = new PauseTransition(CLOSE_DELAY);
    private final Timeline slide = new Timeline();
    private Button menuButton;
    private Node viewArea;
    private Node focusedBefore;
    private boolean open;

    @FXML private Node root;
    @FXML private Node shade;
    @FXML private Region panel;

    /** Sets up the two delays and closes the menu when the pointer or the focus leaves it. */
    @FXML
    private void initialize() {
        openLater.setOnFinished(event -> open());
        closeLater.setOnFinished(event -> close());
        panel.setOnMouseEntered(event -> closeLater.stop());
        panel.setOnMouseExited(event -> closeLater.playFromStart());
        root.focusWithinProperty()
                .addListener((observable, before, inside) -> {
                    if (!inside) {
                        close();
                    }
                });
    }

    /** Opens the menu when the button is clicked or the pointer stays on it. */
    void openWith(Button button, Node views) {
        menuButton = button;
        viewArea = views;
        button.setOnAction(event -> open());
        button.setOnMouseMoved(event -> openLater.play());
        button.setOnMouseExited(event -> openLater.stop());
    }

    /** Slides the menu in and darkens everything behind it. */
    private void open() {
        if (!open) {
            focusedBefore = root.getScene().getFocusOwner();
        }
        open = true;
        if (!root.isVisible()) {
            root.setVisible(true);
            panel.setTranslateX(-panel.getWidth());
            shade.setOpacity(0);
        }
        slide(0, 1);
        slide.setOnFinished(null);
        menuButton.pseudoClassStateChanged(OPEN, true);
        panel.requestFocus();
    }

    /** Slides the menu out and hides it afterwards. */
    @FXML
    private void close() {
        if (!open) {
            return;
        }
        open = false;
        slide(-panel.getWidth(), 0);
        slide.setOnFinished(event -> root.setVisible(false));
        menuButton.pseudoClassStateChanged(OPEN, false);
        returnFocus();
    }

    /** Returns the focus to where it was, or to the views if that place is gone. */
    private void returnFocus() {
        viewArea.requestFocus();
        if (focusedBefore != null) {
            focusedBefore.requestFocus();
        }
    }

    /** Closes the menu when Esc is pressed. */
    @FXML
    private void closeOnEscape(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            close();
            event.consume();
        }
    }

    /** Closes the program the same way as Alt + F4. */
    @FXML
    private void exit() {
        Window window = root.getScene().getWindow();
        window.fireEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSE_REQUEST));
    }

    /** Moves menu and shade to the given state, at once if Windows animations are off. */
    private void slide(double panelX, double shadeOpacity) {
        openLater.stop();
        closeLater.stop();
        slide.stop();
        slide.getKeyFrames()
                .setAll(
                        new KeyFrame(
                                Motion.millis(SLIDE_MILLIS),
                                new KeyValue(panel.translateXProperty(), panelX, SLIDE_CURVE),
                                new KeyValue(shade.opacityProperty(), shadeOpacity)));
        slide.play();
    }
}
