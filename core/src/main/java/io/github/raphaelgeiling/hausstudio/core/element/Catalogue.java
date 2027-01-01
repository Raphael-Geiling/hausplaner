package io.github.raphaelgeiling.hausstudio.core.element;

import io.github.raphaelgeiling.hausstudio.core.element.wall.Wall;
import io.github.raphaelgeiling.hausstudio.core.element.wall.WallShape;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import java.util.List;

/** Gives the views access to the shapes of all building elements. */
public final class Catalogue {

    private Catalogue() {}

    /** Returns the outline of every wall in the plan. */
    public static List<List<Point>> wallOutlines(Storey storey) {
        return storey.elements(Wall.class).stream()
                .map(wall -> WallShape.outline(wall, storey))
                .toList();
    }
}
