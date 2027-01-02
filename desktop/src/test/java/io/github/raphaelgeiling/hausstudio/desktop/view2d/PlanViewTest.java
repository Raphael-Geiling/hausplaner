package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.raphaelgeiling.hausstudio.core.element.wall.Wall;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.model.Corner;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import io.github.raphaelgeiling.hausstudio.desktop.window.JavaFxThread;
import java.util.List;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.shape.Line;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlanViewTest {

    private static final double TOLERANCE = 0.001;

    @ParameterizedTest
    @CsvSource({"700, 1000, 50", "1400, 600, 50", "1900, 960, 80"})
    void gridShowsSquareMetresAroundTheMiddle(double width, double height, double metre)
            throws Exception {
        JavaFxThread.run(() -> {
            PlanView view = new PlanView();
            view.resize(width, height);
            view.layout();

            Grid grid = (Grid) view.getChildrenUnmodifiable().getFirst();
            List<Line> lines =
                    grid.getChildren().stream()
                            .filter(Node::isVisible)
                            .map(Line.class::cast)
                            .toList();
            checkLines(
                    lines.stream()
                            .filter(line -> line.getEndY() == height)
                            .map(Line::getEndX)
                            .toList(),
                    width,
                    metre);
            checkLines(
                    lines.stream()
                            .filter(line -> line.getEndX() == width)
                            .map(Line::getEndY)
                            .toList(),
                    height,
                    metre);
        });
    }

    @Test
    void wallIsDrawnInTheScaleOfTheGrid() throws Exception {
        JavaFxThread.run(() -> {
            Corner left = Corner.at(new Point(-2, 1));
            Corner right = Corner.at(new Point(3, 1));
            Wall wall = Wall.between(left.id(), right.id());
            PlanView view = new PlanView();
            view.show(Storey.empty().with(left).with(right).with(wall));
            view.resize(1400, 600);
            view.layout();

            List<Point2D> ends = wallEnds(view);

            assertTrue(ends.stream().anyMatch(end -> isAt(600, 352.875, end)), ends::toString);
            assertTrue(ends.stream().anyMatch(end -> isAt(850, 347.125, end)), ends::toString);
        });
    }

    @Test
    void zoomKeepsThePlaceUnderTheMouse() throws Exception {
        JavaFxThread.run(() -> {
            Corner left = Corner.at(new Point(-2, 1));
            Corner right = Corner.at(new Point(3, 1));
            PlanView view = new PlanView();
            view.show(
                    Storey.empty()
                            .with(left)
                            .with(right)
                            .with(Wall.between(left.id(), right.id())));
            view.resize(1400, 600);
            view.layout();

            view.zoomTo(850, 350, 1.1);
            view.layout();

            List<Point2D> ends = wallEnds(view);
            assertTrue(ends.stream().anyMatch(end -> isAt(850, 350, end)), ends::toString);
            assertTrue(ends.stream().noneMatch(end -> isAt(850, 347.125, end)), ends::toString);
        });
    }

    @Test
    void planFollowsTheDraggedMouse() throws Exception {
        JavaFxThread.run(() -> {
            Corner left = Corner.at(new Point(-2, 1));
            Corner right = Corner.at(new Point(3, 1));
            PlanView view = new PlanView();
            view.show(
                    Storey.empty()
                            .with(left)
                            .with(right)
                            .with(Wall.between(left.id(), right.id())));
            view.resize(1400, 600);

            view.drag(MouseButton.PRIMARY, 30, 20);
            view.drag(MouseButton.SECONDARY, 500, 500);
            view.layout();

            List<Point2D> ends = wallEnds(view);
            assertTrue(ends.stream().anyMatch(end -> isAt(880, 370, end)), ends::toString);
        });
    }

    /** Returns where the lines of the walls end in the view, in pixels. */
    private static List<Point2D> wallEnds(PlanView view) {
        Path walls = (Path) view.getChildrenUnmodifiable().getLast();
        return walls.getElements().stream()
                .filter(LineTo.class::isInstance)
                .map(LineTo.class::cast)
                .map(end -> walls.localToParent(end.getX(), end.getY()))
                .toList();
    }

    private static boolean isAt(double x, double y, Point2D end) {
        return Math.hypot(end.getX() - x, end.getY() - y) < TOLERANCE;
    }

    private static void checkLines(List<Double> lines, double length, double metre) {
        assertTrue(lines.stream().anyMatch(line -> Math.abs(line - length / 2) < TOLERANCE));
        for (int i = 1; i < lines.size(); i++) {
            assertEquals(metre, lines.get(i) - lines.get(i - 1), TOLERANCE);
        }
    }
}
