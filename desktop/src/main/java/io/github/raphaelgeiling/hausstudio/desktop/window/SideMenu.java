package io.github.raphaelgeiling.hausstudio.desktop.window;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/** Main menu that slides in from the left above the drawing area. */
public final class SideMenu {

    private static final Duration SLIDE_TIME = Duration.millis(240);
    private static final Interpolator SLIDE_CURVE = Interpolator.SPLINE(0.2, 0, 0, 1);
    private static final PseudoClass OPEN = PseudoClass.getPseudoClass("open");

    private final Timeline slide = new Timeline();
    private Button menuButton;

    @FXML private Node root;
    @FXML private Node shade;
    @FXML private Region panel;

    /** Remembers the menu button and opens the menu when it is clicked. */
    void openWith(Button button) {
        menuButton = button;
        button.setOnAction(event -> open());
    }

    /** Slides the menu in and darkens everything behind it. */
    private void open() {
        if (!root.isVisible()) {
            root.setVisible(true);
            panel.setTranslateX(-panel.getWidth());
            shade.setOpacity(0);
        }
        slide(0, 1);
        slide.setOnFinished(null);
        menuButton.pseudoClassStateChanged(OPEN, true);
    }

    /** Slides the menu out and hides it afterwards. */
    @FXML
    private void close() {
        slide(-panel.getWidth(), 0);
        slide.setOnFinished(event -> root.setVisible(false));
        menuButton.pseudoClassStateChanged(OPEN, false);
    }

    /** Moves menu and shade to the given state, at once if Windows animations are off. */
    private void slide(double panelX, double shadeOpacity) {
        slide.stop();
        boolean reduced = Platform.getPreferences().isReducedMotion();
        slide.getKeyFrames()
                .setAll(
                        new KeyFrame(
                                reduced ? Duration.ONE : SLIDE_TIME,
                                new KeyValue(panel.translateXProperty(), panelX, SLIDE_CURVE),
                                new KeyValue(shade.opacityProperty(), shadeOpacity)));
        slide.play();
    }
}
