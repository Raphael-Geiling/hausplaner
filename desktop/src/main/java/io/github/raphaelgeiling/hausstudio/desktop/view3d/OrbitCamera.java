package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import javafx.scene.PerspectiveCamera;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

/** Camera that circles around the building and always looks at its middle. */
final class OrbitCamera extends PerspectiveCamera {

    private static final double VISIBLE_WIDTH = 19;
    private static final double VISIBLE_HEIGHT = 15;
    private static final double VISIBLE_DEPTH = 45;
    private static final double TARGET_HEIGHT = 3;
    private static final double FIELD_OF_VIEW = 26;

    private static final double START_TURN = -38;
    private static final double START_TILT = -28;
    private static final double STEEPEST_TILT = -85;
    private static final double TURN_PER_PIXEL = 0.35;
    private static final double TILT_PER_PIXEL = 0.25;

    private static final double FARTHEST_ZOOM = 0.625;
    private static final double CLOSEST_ZOOM = 3.3;
    private static final double MAX_SIDEWAYS = 6;
    private static final double MAX_UPWARDS = 4;
    private static final double MAX_DOWNWARDS = 2.5;

    private final Rotate turn = new Rotate(START_TURN, Rotate.Y_AXIS);
    private final Rotate tilt = new Rotate(START_TILT, Rotate.X_AXIS);
    private final Translate position = new Translate();
    private double visibleHeight = VISIBLE_HEIGHT;
    private double viewHeight = 1;
    private double zoom = 1;

    OrbitCamera() {
        super(true);
        setFieldOfView(FIELD_OF_VIEW);
        getTransforms().addAll(new Translate(0, -TARGET_HEIGHT, 0), turn, tilt, position);
    }

    /** Shows the whole visible area in a view of this size, unless the user has zoomed. */
    void fit(double width, double height) {
        visibleHeight = Math.max(VISIBLE_HEIGHT, VISIBLE_WIDTH * height / width);
        viewHeight = height;
        updateDistance();
    }

    /** Follows a drag in pixels, but never looks from below or turns the building over. */
    void orbit(double right, double down) {
        turn.setAngle(turn.getAngle() + right * TURN_PER_PIXEL);
        tilt.setAngle(Math.clamp(tilt.getAngle() - down * TILT_PER_PIXEL, STEEPEST_TILT, 0));
    }

    /** Moves closer or further away, the middle of the picture stays where it is. */
    void zoom(double factor) {
        zoom = Math.clamp(zoom * factor, FARTHEST_ZOOM, CLOSEST_ZOOM);
        updateDistance();
    }

    /** Moves the camera so that the house follows a drag, but never below the ground. */
    void pan(double right, double down) {
        double metre = visibleHeight / zoom / viewHeight;
        position.setX(Math.clamp(position.getX() - right * metre, -MAX_SIDEWAYS, MAX_SIDEWAYS));
        position.setY(Math.clamp(position.getY() - down * metre, -MAX_UPWARDS, MAX_DOWNWARDS));
    }

    private void updateDistance() {
        double metres = visibleHeight / zoom / 2 / Math.tan(Math.toRadians(FIELD_OF_VIEW / 2));
        position.setZ(-metres);
        setFarClip(metres + VISIBLE_DEPTH);
    }
}
