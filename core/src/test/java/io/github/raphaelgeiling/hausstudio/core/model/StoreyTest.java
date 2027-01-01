package io.github.raphaelgeiling.hausstudio.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.raphaelgeiling.hausstudio.core.element.wall.Wall;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import java.util.List;
import org.junit.jupiter.api.Test;

class StoreyTest {

    private final Corner left = Corner.at(new Point(0, 0));
    private final Corner middle = Corner.at(new Point(5, 0));
    private final Corner bottom = Corner.at(new Point(5, 4));
    private final Wall first = Wall.between(left.id(), middle.id());
    private final Wall second = Wall.between(middle.id(), bottom.id());
    private final Storey storey =
            Storey.empty().with(left).with(middle).with(bottom).with(first).with(second);

    @Test
    void movingACornerMovesBothNeighbouringWalls() {
        Point target = new Point(6, 0);

        Storey changed = storey.with(new Corner(middle.id(), target));

        List<Wall> walls = changed.elements(Wall.class);
        assertEquals(List.of(first, second), walls);
        assertEquals(target, changed.corner(walls.get(0).endCorner()).position());
        assertEquals(target, changed.corner(walls.get(1).startCorner()).position());
    }

    @Test
    void changesLeaveTheOldStoreyUntouched() {
        storey.with(new Corner(middle.id(), new Point(6, 0)));

        assertEquals(middle, storey.corner(middle.id()));
    }

    @Test
    void replacesAnElementWithTheSameId() {
        Wall higher = new Wall(first.id(), left.id(), middle.id(), 0.115, 3);

        assertEquals(List.of(higher, second), storey.with(higher).elements(Wall.class));
    }

    @Test
    void rejectsAWallWithoutItsCorners() {
        assertThrows(IllegalArgumentException.class, () -> Storey.empty().with(first));
    }
}
