package io.github.raphaelgeiling.hausstudio.core.shape;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.geometry.SpacePoint;
import java.util.List;
import org.junit.jupiter.api.Test;

class SolidTest {

    @Test
    void facesOfAnUprightSolidRunCounterclockwiseFromOutside() {
        SpacePoint a = new SpacePoint(0, 0, 0);
        SpacePoint b = new SpacePoint(0, 1, 0);
        SpacePoint c = new SpacePoint(1, 0, 0);
        SpacePoint aTop = new SpacePoint(0, 0, 2);
        SpacePoint bTop = new SpacePoint(0, 1, 2);
        SpacePoint cTop = new SpacePoint(1, 0, 2);

        Solid solid = Solid.upright(List.of(new Point(0, 0), new Point(0, 1), new Point(1, 0)), 2);

        assertEquals(
                List.of(
                        List.of(aTop, bTop, cTop),
                        List.of(c, b, a),
                        List.of(a, b, bTop, aTop),
                        List.of(b, c, cTop, bTop),
                        List.of(c, a, aTop, cTop)),
                solid.faces());
    }
}
