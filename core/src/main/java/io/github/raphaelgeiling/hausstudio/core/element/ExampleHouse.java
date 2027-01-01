package io.github.raphaelgeiling.hausstudio.core.element;

import io.github.raphaelgeiling.hausstudio.core.element.wall.Wall;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.model.Corner;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import java.util.List;
import java.util.UUID;

/** Invented house to try out the program, its middle lies at the origin of the plan. */
public final class ExampleHouse {

    private static final double OUTER_THICKNESS = 0.3;
    private static final double INNER_THICKNESS = 0.15;
    private static final double HEIGHT = 2.5;

    private ExampleHouse() {}

    /** Returns the walls around a living room on the left and two rooms on the right. */
    public static Storey groundFloor() {
        Corner topLeft = Corner.at(new Point(-5.15, -4.15));
        Corner topMiddle = Corner.at(new Point(0.975, -4.15));
        Corner topRight = Corner.at(new Point(5.15, -4.15));
        Corner middle = Corner.at(new Point(0.975, -0.025));
        Corner middleRight = Corner.at(new Point(5.15, -0.025));
        Corner bottomLeft = Corner.at(new Point(-5.15, 4.15));
        Corner bottomMiddle = Corner.at(new Point(0.975, 4.15));
        Corner bottomRight = Corner.at(new Point(5.15, 4.15));

        Storey storey = Storey.empty();
        for (Corner corner :
                List.of(
                        topLeft,
                        topMiddle,
                        topRight,
                        middle,
                        middleRight,
                        bottomLeft,
                        bottomMiddle,
                        bottomRight)) {
            storey = storey.with(corner);
        }
        for (Wall wall :
                List.of(
                        wall(topLeft, topMiddle, OUTER_THICKNESS),
                        wall(topMiddle, topRight, OUTER_THICKNESS),
                        wall(topRight, middleRight, OUTER_THICKNESS),
                        wall(middleRight, bottomRight, OUTER_THICKNESS),
                        wall(bottomRight, bottomMiddle, OUTER_THICKNESS),
                        wall(bottomMiddle, bottomLeft, OUTER_THICKNESS),
                        wall(bottomLeft, topLeft, OUTER_THICKNESS),
                        wall(topMiddle, middle, INNER_THICKNESS),
                        wall(middle, bottomMiddle, INNER_THICKNESS),
                        wall(middle, middleRight, INNER_THICKNESS))) {
            storey = storey.with(wall);
        }
        return storey;
    }

    private static Wall wall(Corner start, Corner end, double thickness) {
        return new Wall(UUID.randomUUID(), start.id(), end.id(), thickness, HEIGHT);
    }
}
