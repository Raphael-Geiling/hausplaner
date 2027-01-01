package io.github.raphaelgeiling.hausstudio.core.element.wall;

import static java.util.Comparator.comparingDouble;

import io.github.raphaelgeiling.hausstudio.core.geometry.Vector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One end of a wall, seen from its corner. The direction has length one and leads into it. */
record WallEnd(Vector direction, double length, double halfThickness) {

    private static final int CLOCKWISE = 1;
    private static final int COUNTERCLOCKWISE = -1;
    private static final double LONGEST_TIP = 4;
    private static final double STRAIGHT = 1e-6;

    /** Returns the outline of this end relative to the corner, from one side to the other. */
    List<Vector> outline(List<WallEnd> others) {
        List<Vector> clockwiseSide = new ArrayList<>(side(others, CLOCKWISE));
        Collections.reverse(clockwiseSide);
        List<Vector> outline = new ArrayList<>(side(others, COUNTERCLOCKWISE));
        outline.add(new Vector(0, 0));
        outline.addAll(clockwiseSide);
        return outline;
    }

    private List<Vector> side(List<WallEnd> others, int turn) {
        return others.stream()
                .min(comparingDouble(other -> angleTo(other, turn)))
                .map(neighbour -> joint(neighbour, turn))
                .orElse(List.of(square(turn)));
    }

    private double angleTo(WallEnd other, int turn) {
        double sine = turn * direction.cross(other.direction);
        double angle = Math.atan2(sine, direction.dot(other.direction));
        return angle < 0 ? angle + 2 * Math.PI : angle;
    }

    /** Cuts both walls where their sides meet. Tips that would get too long are cut off. */
    private List<Vector> joint(WallEnd neighbour, int turn) {
        double sine = turn * direction.cross(neighbour.direction);
        if (Math.abs(sine) < STRAIGHT) {
            return List.of(square(turn));
        }
        Vector tip =
                direction
                        .times(neighbour.halfThickness)
                        .plus(neighbour.direction.times(halfThickness))
                        .times(1 / sine);
        if (fits(tip, neighbour)) {
            return List.of(tip);
        }
        if (sine > 0) {
            return List.of(square(turn));
        }
        Vector middle = square(turn).plus(neighbour.square(-turn)).times(0.5);
        return List.of(square(turn), middle);
    }

    /** Checks that the cut stays in the nearer half of both walls and no tip gets too long. */
    private boolean fits(Vector tip, WallEnd neighbour) {
        double along = tip.dot(direction);
        double alongNeighbour = tip.dot(neighbour.direction);
        if (along > length / 2 || alongNeighbour > neighbour.length / 2) {
            return false;
        }
        boolean isInnerCorner = along > 0 && alongNeighbour > 0;
        double longestTip = LONGEST_TIP * Math.max(halfThickness, neighbour.halfThickness);
        return isInnerCorner || tip.length() < longestTip;
    }

    /** Corner of an end that is cut off at a right angle. */
    private Vector square(int turn) {
        return direction.quarterTurn().times(turn * halfThickness);
    }
}
