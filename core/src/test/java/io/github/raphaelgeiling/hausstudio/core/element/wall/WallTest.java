package io.github.raphaelgeiling.hausstudio.core.element.wall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WallTest {

    private static final UUID START = UUID.randomUUID();
    private static final UUID END = UUID.randomUUID();

    @Test
    void startsWithUsualSize() {
        Wall wall = Wall.between(START, END);

        assertEquals(0.115, wall.thickness());
        assertEquals(2.5, wall.height());
    }

    @Test
    void isAttachedToBothCorners() {
        assertEquals(Set.of(START, END), Wall.between(START, END).cornerIds());
    }

    @Test
    void needsTwoDifferentCorners() {
        assertThrows(IllegalArgumentException.class, () -> Wall.between(START, START));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -0.1, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidSizes(double size) {
        UUID id = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> new Wall(id, START, END, size, 2.5));
        assertThrows(IllegalArgumentException.class, () -> new Wall(id, START, END, 0.115, size));
    }
}
