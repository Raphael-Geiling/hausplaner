package io.github.raphaelgeiling.hausstudio.desktop.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import io.github.raphaelgeiling.hausstudio.desktop.window.JavaFxThread;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

class WheelZoomTest {

    private static final double WHOLE_STEP = Math.exp(0.1);

    @Test
    void framesAddUpToTheWholeStep() throws Exception {
        JavaFxThread.run(() -> {
            List<Double> factors = factorsOfOneStep();

            double total = factors.stream().reduce(1.0, (a, b) -> a * b);
            assertEquals(WHOLE_STEP, total, 0.0001);
        });
    }

    @Test
    void firstFrameIsOnlyASmallPart() throws Exception {
        JavaFxThread.run(() -> {
            assumeFalse(Motion.isReduced());

            double first = factorsOfOneStep().getFirst();
            assertTrue(first > 1 && first < Math.sqrt(WHOLE_STEP), () -> "" + first);
        });
    }

    /** Turns the wheel once and lets one second pass in 60 frames. */
    private static List<Double> factorsOfOneStep() {
        List<Double> factors = new ArrayList<>();
        Pane view = new Pane();
        WheelZoom zoom = new WheelZoom(view, (x, y, factor) -> factors.add(factor));
        view.fireEvent(wheel(40));
        for (int i = 0; i < 60; i++) {
            zoom.advance(1000.0 / 60);
        }
        return factors;
    }

    private static ScrollEvent wheel(double turn) {
        return new ScrollEvent(
                ScrollEvent.SCROLL,
                0,
                0,
                0,
                0,
                false,
                false,
                false,
                false,
                false,
                false,
                0,
                turn,
                0,
                turn,
                ScrollEvent.HorizontalTextScrollUnits.NONE,
                0,
                ScrollEvent.VerticalTextScrollUnits.NONE,
                0,
                0,
                null);
    }
}
