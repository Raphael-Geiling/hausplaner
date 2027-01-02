package io.github.raphaelgeiling.hausstudio.core.element.wall;

import static java.util.Comparator.comparingDouble;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.geometry.SpacePoint;
import io.github.raphaelgeiling.hausstudio.core.geometry.Vector;
import io.github.raphaelgeiling.hausstudio.core.model.Corner;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import io.github.raphaelgeiling.hausstudio.core.shape.Solid;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class WallShapeTest {

    private static final double HALF = 0.0575;
    private static final double THICK = 0.365;
    private static final double HALF_THICK = 0.1825;

    private final Corner middle = Corner.at(new Point(0, 0));
    private final Corner right = Corner.at(new Point(4, 0));
    private final Corner left = Corner.at(new Point(-4, 0));
    private final Corner bottom = Corner.at(new Point(0, 4));
    private final Corner nearRight = Corner.at(new Point(4, 0.7));
    private final Storey corners =
            Storey.empty().with(middle).with(right).with(left).with(bottom).with(nearRight);
    private final Wall toRight = Wall.between(middle.id(), right.id());
    private final Wall toBottom = Wall.between(middle.id(), bottom.id());

    @Test
    void freestandingWallIsARectangle() {
        List<Point> outline = WallShape.outline(toRight, corners.with(toRight));

        assertEquals(
                List.of(
                        new Point(0, 0),
                        new Point(0, HALF),
                        new Point(4, HALF),
                        new Point(4, 0),
                        new Point(4, -HALF),
                        new Point(0, -HALF)),
                outline);
    }

    @Test
    void wallsAtARightAngleShareInnerAndOuterCorner() {
        Storey storey = corners.with(toRight).with(toBottom);

        for (Wall wall : List.of(toRight, toBottom)) {
            assertHasPoint(-HALF, -HALF, WallShape.outline(wall, storey));
            assertHasPoint(HALF, HALF, WallShape.outline(wall, storey));
        }
    }

    @Test
    void verySharpCornerIsCutOff() {
        Wall sharp = Wall.between(middle.id(), nearRight.id());
        Storey storey = corners.with(toRight).with(sharp);

        Point tip = leftmost(WallShape.outline(toRight, storey));
        assertTrue(tip.x() < 0 && tip.x() > -HALF, tip::toString);
        assertHasPoint(tip.x(), tip.y(), WallShape.outline(sharp, storey));
    }

    @Test
    void shortWallIsNotCutBeyondItsEnd() {
        Corner near = Corner.at(new Point(-0.386, -0.104));
        Wall thick = thickWall(middle, right);
        Wall shortWall = Wall.between(middle.id(), near.id());
        Storey storey = corners.with(near).with(thick).with(shortWall);

        Point end = leftmost(WallShape.outline(shortWall, storey));
        assertTrue(end.x() > -0.41, end::toString);
    }

    @Test
    void thickerWallInTheSameLineEndsSquare() {
        Wall thick = thickWall(left, middle);

        List<Point> outline = WallShape.outline(thick, corners.with(toRight).with(thick));

        assertHasPoint(0, -HALF_THICK, outline);
        assertHasPoint(0, HALF_THICK, outline);
    }

    @Test
    void wallEndsAtTheSidesOfAContinuousWall() {
        Wall leftPart = thickWall(left, middle);
        Wall rightPart = thickWall(middle, right);
        Storey storey = corners.with(leftPart).with(rightPart).with(toBottom);

        List<Point> outline = WallShape.outline(toBottom, storey);

        assertHasPoint(-HALF, HALF_THICK, outline);
        assertHasPoint(HALF, HALF_THICK, outline);
    }

    @Test
    void solidsAreTheTwoHalvesInWallHeight() {
        List<Solid> solids = WallShape.solids(toRight, corners.with(toRight));

        List<Point> lowerHalf =
                List.of(new Point(0, 0), new Point(0, HALF), new Point(4, HALF), new Point(4, 0));
        List<Point> upperHalf =
                List.of(new Point(4, 0), new Point(4, -HALF), new Point(0, -HALF), new Point(0, 0));
        assertEquals(List.of(Solid.upright(lowerHalf, 2.5), Solid.upright(upperHalf, 2.5)), solids);
    }

    @Test
    void solidsAreConvexAtASharpCornerWithAThickWall() {
        Storey storey = corners.with(toRight).with(thickWall(middle, nearRight));

        List<Solid> solids = WallShape.solids(toRight, storey);

        assertEquals(3, solids.size());
        solids.forEach(solid -> assertConvex(solid.faces().get(0)));
    }

    private static Wall thickWall(Corner start, Corner end) {
        return new Wall(UUID.randomUUID(), start.id(), end.id(), THICK, 2.5);
    }

    private static Point leftmost(List<Point> outline) {
        return outline.stream().min(comparingDouble(Point::x)).orElseThrow();
    }

    private static void assertHasPoint(double x, double y, List<Point> outline) {
        Point expected = new Point(x, y);
        assertTrue(
                outline.stream().anyMatch(p -> Vector.between(p, expected).length() < 1e-9),
                () -> expected + " is missing in " + outline);
    }

    private static void assertConvex(List<SpacePoint> top) {
        List<Point> area = top.stream().map(p -> new Point(p.x(), p.y())).toList();
        int size = area.size();
        for (int i = 0; i < size; i++) {
            Point next = area.get((i + 1) % size);
            Vector side = Vector.between(area.get(i), next);
            Vector nextSide = Vector.between(next, area.get((i + 2) % size));
            assertTrue(side.cross(nextSide) < 0, area::toString);
        }
    }
}
