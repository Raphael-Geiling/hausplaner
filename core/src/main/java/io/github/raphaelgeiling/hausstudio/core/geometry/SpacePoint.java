package io.github.raphaelgeiling.hausstudio.core.geometry;

/** Position in space in metres: x and y as in the plan, the height grows upwards. */
public record SpacePoint(double x, double y, double height) {}
