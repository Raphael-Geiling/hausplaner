package io.github.raphaelgeiling.hausstudio.core.model;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import java.util.UUID;

/** Corner point that neighbouring walls share. The id stays the same when the corner moves. */
public record Corner(UUID id, Point position) {

    /** Creates a new corner with its own id. */
    public static Corner at(Point position) {
        return new Corner(UUID.randomUUID(), position);
    }
}
