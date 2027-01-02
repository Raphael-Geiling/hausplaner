package io.github.raphaelgeiling.hausstudio.core.shape;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.geometry.SpacePoint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Convex body with flat faces, their points run counterclockwise as seen from outside. */
public record Solid(List<List<SpacePoint>> faces) {

    /** Raises a convex area from the ground, its points run counterclockwise in the plan. */
    public static Solid upright(List<Point> area, double height) {
        List<SpacePoint> lower = atHeight(area, 0);
        List<SpacePoint> upper = atHeight(area, height);
        List<SpacePoint> underside = new ArrayList<>(lower);
        Collections.reverse(underside);

        List<List<SpacePoint>> faces = new ArrayList<>(List.of(upper, underside));
        for (int i = 0; i < area.size(); i++) {
            int next = (i + 1) % area.size();
            faces.add(List.of(lower.get(i), lower.get(next), upper.get(next), upper.get(i)));
        }
        return new Solid(faces);
    }

    private static List<SpacePoint> atHeight(List<Point> area, double height) {
        return area.stream().map(point -> new SpacePoint(point.x(), point.y(), height)).toList();
    }
}
