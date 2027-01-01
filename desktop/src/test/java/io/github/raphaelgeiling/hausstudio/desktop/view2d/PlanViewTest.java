package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.raphaelgeiling.hausstudio.core.element.wall.Wall;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.model.Corner;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.Path;
import org.junit.jupiter.api.Test;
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

        List<LineTo> ends = lineEnds(view.getChildrenUnmodifiable().getFirst());
        checkLines(
                ends.stream().filter(end -> end.getY() == height).map(LineTo::getX).toList(),
                width,
                metre);
        checkLines(
                ends.stream().filter(end -> end.getX() == width).map(LineTo::getY).toList(),
                height,
                metre);
    }

    @Test
    void wallIsDrawnInTheScaleOfTheGrid() {
        Corner left = Corner.at(new Point(-2, 1));
        Corner right = Corner.at(new Point(3, 1));
        Wall wall = Wall.between(left.id(), right.id());
        PlanView view = new PlanView();
        view.show(Storey.empty().with(left).with(right).with(wall));
        view.resize(1400, 600);
        view.layout();

        List<LineTo> ends = lineEnds(view.getChildrenUnmodifiable().getLast());

        assertTrue(ends.stream().anyMatch(end -> isAt(600, 352.875, end)), ends::toString);
        assertTrue(ends.stream().anyMatch(end -> isAt(850, 347.125, end)), ends::toString);
    }

    private static List<LineTo> lineEnds(Node path) {
        return ((Path) path)
                .getElements().stream()
                        .filter(LineTo.class::isInstance)
                        .map(LineTo.class::cast)
                        .toList();
    }

    private static boolean isAt(double x, double y, LineTo end) {
        return Math.hypot(end.getX() - x, end.getY() - y) < TOLERANCE;
    }

    private static void checkLines(List<Double> lines, double length, double metre) {
        assertTrue(lines.stream().anyMatch(line -> Math.abs(line - length / 2) < TOLERANCE));
        for (int i = 1; i < lines.size(); i++) {
            assertEquals(metre, lines.get(i) - lines.get(i - 1), TOLERANCE);
        }
    }
}
