package io.github.raphaelgeiling.hausstudio.core.element.wall;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.geometry.Vector;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/** Derives the shape of a wall from its corners and the walls next to it. */
public final class WallShape {

    private WallShape() {}

    /** Returns the outline in the plan. Walls that share a corner fit together without a gap. */
    public static List<Point> outline(Wall wall, Storey storey) {
        return Stream.of(wall.startCorner(), wall.endCorner())
                .flatMap(cornerId -> outlineAt(cornerId, wall, storey))
                .toList();
    }

    private static Stream<Point> outlineAt(UUID cornerId, Wall wall, Storey storey) {
        List<WallEnd> others =
                storey.elements(Wall.class).stream()
                        .filter(other -> other.cornerIds().contains(cornerId))
                        .filter(other -> !other.id().equals(wall.id()))
                        .map(other -> endAt(cornerId, other, storey))
                        .toList();
        Point corner = storey.corner(cornerId).position();
        return endAt(cornerId, wall, storey).outline(others).stream().map(corner::plus);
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
