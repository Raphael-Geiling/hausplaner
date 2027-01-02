package io.github.raphaelgeiling.hausstudio.core.element.wall;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import java.util.List;
import java.util.stream.Stream;

/** Half of a wall along its axis. One border leads away from the axis, the other one back. */
record WallHalf(List<Point> away, List<Point> back) {

    Stream<Point> outline() {
        return Stream.concat(away.stream(), back.stream());
    }

    /** Separates the cut off tips of sharp corners, the half might not be convex with them. */
    Stream<List<Point>> convexAreas() {
        List<Point> main =
                List.of(
                        away.get(0),
                        away.get(away.size() - 1),
                        back.get(0),
                        back.get(back.size() - 1));
        Stream<List<Point>> tips = Stream.of(away, back).filter(border -> border.size() > 2);
        return Stream.concat(Stream.of(main), tips);
    }
}
