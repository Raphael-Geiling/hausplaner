package io.github.raphaelgeiling.hausstudio.core.element.wall;

import io.github.raphaelgeiling.hausstudio.core.model.Element;
import java.util.Set;
import java.util.UUID;

/** Wall between two corners, which it only knows by their ids. Sizes are in metres. */
public record Wall(UUID id, UUID startCorner, UUID endCorner, double thickness, double height)
        implements Element {

    private static final double DEFAULT_THICKNESS = 0.115;
    private static final double DEFAULT_HEIGHT = 2.5;

    public Wall {
        if (startCorner.equals(endCorner)) {
            throw new IllegalArgumentException("Wall needs two different corners");
        }
        requirePositive(thickness, "thickness");
        requirePositive(height, "height");
    }

    /** Creates a new wall with the usual thickness and height. */
    public static Wall between(UUID startCorner, UUID endCorner) {
        return new Wall(
                UUID.randomUUID(), startCorner, endCorner, DEFAULT_THICKNESS, DEFAULT_HEIGHT);
    }

    @Override
    public Set<UUID> cornerIds() {
        return Set.of(startCorner, endCorner);
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Wall needs a positive " + name);
        }
    }
}
