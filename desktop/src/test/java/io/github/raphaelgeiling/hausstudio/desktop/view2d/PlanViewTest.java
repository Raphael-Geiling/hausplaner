package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlanViewTest {

    private static final double TOLERANCE = 0.001;

    @ParameterizedTest
    @CsvSource({"700, 1000, 50", "1400, 600, 50", "1900, 960, 80"})
    void gridShowsSquareMetresAroundTheMiddle(double width, double height, double metre) {
        PlanView view = new PlanView();
        view.resize(width, height);
        view.layout();

        List<LineTo> ends =
                ((Path) view.getChildrenUnmodifiable().getFirst())
                        .getElements().stream()
                                .filter(LineTo.class::isInstance)
                                .map(LineTo.class::cast)
                                .toList();
        checkLines(
                ends.stream().filter(end -> end.getY() == height).map(LineTo::getX).toList(),
                width,
                metre);
        checkLines(
                ends.stream().filter(end -> end.getX() == width).map(LineTo::getY).toList(),
                height,
                metre);
    }

    private static void checkLines(List<Double> lines, double length, double metre) {
        assertTrue(lines.stream().anyMatch(line -> Math.abs(line - length / 2) < TOLERANCE));
        for (int i = 1; i < lines.size(); i++) {
            assertEquals(metre, lines.get(i) - lines.get(i - 1), TOLERANCE);
        }
    }
}
