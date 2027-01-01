package io.github.raphaelgeiling.hausstudio.core.geometry;

/** Position in the plan in metres: x grows to the right, y grows downwards. */
public record Point(double x, double y) {

    public Point {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Point needs finite coordinates");
        }
    }

    public Point plus(Vector vector) {
        return new Point(x + vector.x(), y + vector.y());
    }
}
