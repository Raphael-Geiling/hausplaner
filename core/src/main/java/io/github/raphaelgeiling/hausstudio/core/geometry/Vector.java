package io.github.raphaelgeiling.hausstudio.core.geometry;

/** Direction and distance in the plan in metres. */
public record Vector(double x, double y) {

    public static Vector between(Point from, Point to) {
        return new Vector(to.x() - from.x(), to.y() - from.y());
    }

    public Vector plus(Vector other) {
        return new Vector(x + other.x, y + other.y);
    }

    public Vector times(double factor) {
        return new Vector(x * factor, y * factor);
    }

    /** Turns by 90 degrees, clockwise as seen in the plan. */
    public Vector quarterTurn() {
        return new Vector(-y, x);
    }

    public double length() {
        return Math.hypot(x, y);
    }

    public double dot(Vector other) {
        return x * other.x + y * other.y;
    }

    /** Is positive if the other vector lies clockwise of this one, zero if both are parallel. */
    public double cross(Vector other) {
        return x * other.y - y * other.x;
    }
}
