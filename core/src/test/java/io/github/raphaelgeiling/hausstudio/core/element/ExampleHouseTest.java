package io.github.raphaelgeiling.hausstudio.core.element;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.geometry.Vector;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExampleHouseTest {

    @Test
    void livingRoomMeasuresInsideFromWallToWall() {
        List<Point> points =
                Catalogue.wallOutlines(ExampleHouse.groundFloor()).stream()
                        .flatMap(List::stream)
                        .toList();

        assertHasPoint(-5, -4, points);
        assertHasPoint(0.9, 4, points);
    }

    private static void assertHasPoint(double x, double y, List<Point> points) {
        Point expected = new Point(x, y);
        assertTrue(
                points.stream().anyMatch(p -> Vector.between(p, expected).length() < 1e-9),
                () -> expected + " is missing in " + points);
    }
}
