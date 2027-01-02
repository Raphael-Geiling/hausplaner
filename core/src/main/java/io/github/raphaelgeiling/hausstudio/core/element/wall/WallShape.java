package io.github.raphaelgeiling.hausstudio.core.element.wall;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.geometry.Vector;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import io.github.raphaelgeiling.hausstudio.core.shape.Solid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/** Derives the shape of a wall from its corners and the walls next to it. */
public final class WallShape {

    private WallShape() {}

    /** Returns the outline in the plan. Walls that share a corner fit together without a gap. */
    public static List<Point> outline(Wall wall, Storey storey) {
        return halves(wall, storey).flatMap(WallHalf::outline).distinct().toList();
    }

    /** Returns the convex bodies that form the wall together. */
    public static List<Solid> solids(Wall wall, Storey storey) {
        return halves(wall, storey)
                .flatMap(WallHalf::convexAreas)
                .map(area -> Solid.upright(area, wall.height()))
                .toList();
    }

    private static Stream<WallHalf> halves(Wall wall, Storey storey) {
        return Stream.of(
                half(wall.startCorner(), wall.endCorner(), wall, storey),
                half(wall.endCorner(), wall.startCorner(), wall, storey));
    }

    private static WallHalf half(UUID from, UUID to, Wall wall, Storey storey) {
        List<Point> back = new ArrayList<>(border(to, WallEnd.COUNTERCLOCKWISE, wall, storey));
        Collections.reverse(back);
        return new WallHalf(border(from, WallEnd.CLOCKWISE, wall, storey), back);
    }

    private static List<Point> border(UUID cornerId, int turn, Wall wall, Storey storey) {
        List<WallEnd> others =
                storey.elements(Wall.class).stream()
                        .filter(other -> other.cornerIds().contains(cornerId))
                        .filter(other -> !other.id().equals(wall.id()))
                        .map(other -> endAt(cornerId, other, storey))
                        .toList();
        Point corner = storey.corner(cornerId).position();
        return endAt(cornerId, wall, storey).border(others, turn).stream()
                .map(corner::plus)
                .toList();
    }

    private static WallEnd endAt(UUID cornerId, Wall wall, Storey storey) {
        UUID farCornerId =
                cornerId.equals(wall.startCorner()) ? wall.endCorner() : wall.startCorner();
        Vector toFarCorner =
                Vector.between(
                        storey.corner(cornerId).position(), storey.corner(farCornerId).position());
        double length = toFarCorner.length();
        return new WallEnd(toFarCorner.times(1 / length), length, wall.thickness() / 2);
    }
}
