package io.github.raphaelgeiling.hausstudio.desktop.window;

import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Tells the stylesheet when the window is small or narrow, or the screen is scaled to 150 %. */
public final class AdaptiveStyle {

    private static final double COMPACT_BELOW_WIDTH = 1100;
    private static final double COMPACT_BELOW_HEIGHT = 840;
    private static final double NARROW_BELOW_WIDTH = 760;

    private static final PseudoClass COMPACT = PseudoClass.getPseudoClass("compact");
    private static final PseudoClass NARROW = PseudoClass.getPseudoClass("narrow");
    private static final PseudoClass FRACTIONAL_SCALE =
            PseudoClass.getPseudoClass("fractional-scale");

    private AdaptiveStyle() {}

    /** Applies the matching style now and after every change of window size or screen. */
    public static void install(Stage stage) {
        Scene scene = stage.getScene();
        scene.widthProperty().addListener(observable -> update(stage));
        scene.heightProperty().addListener(observable -> update(stage));
        stage.outputScaleXProperty().addListener(observable -> update(stage));
        update(stage);
    }

    private static void update(Stage stage) {
        Scene scene = stage.getScene();
        scene.getRoot()
                .pseudoClassStateChanged(COMPACT, isCompact(scene.getWidth(), scene.getHeight()));
        scene.getRoot().pseudoClassStateChanged(NARROW, isNarrow(scene.getWidth()));
        scene.getRoot()
                .pseudoClassStateChanged(FRACTIONAL_SCALE, isFractional(stage.getOutputScaleX()));
    }

    static boolean isCompact(double width, double height) {
        return width < COMPACT_BELOW_WIDTH || height < COMPACT_BELOW_HEIGHT;
    }

    static boolean isNarrow(double width) {
        return width < NARROW_BELOW_WIDTH;
    }

    static boolean isFractional(double scale) {
        return scale != Math.rint(scale);
    }
}
