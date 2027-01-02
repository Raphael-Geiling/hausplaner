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

    private final Rotate turn = new Rotate(START_TURN, Rotate.Y_AXIS);
    private final Rotate tilt = new Rotate(START_TILT, Rotate.X_AXIS);
    private final Translate distance = new Translate();

    OrbitCamera() {
        super(true);
        setFieldOfView(FIELD_OF_VIEW);
        getTransforms().addAll(new Translate(0, -TARGET_HEIGHT, 0), turn, tilt, distance);
    }

    /** Moves the camera back until the visible area fits into a view of this size. */
    void fit(double width, double height) {
        double visible = Math.max(VISIBLE_HEIGHT, VISIBLE_WIDTH * height / width);
        double metres = visible / 2 / Math.tan(Math.toRadians(FIELD_OF_VIEW / 2));
        distance.setZ(-metres);
        setFarClip(metres + VISIBLE_DEPTH);
    }

    /** Follows a drag in pixels, but never looks from below or turns the building over. */
    void orbit(double right, double down) {
        turn.setAngle(turn.getAngle() + right * TURN_PER_PIXEL);
        tilt.setAngle(Math.clamp(tilt.getAngle() - down * TILT_PER_PIXEL, STEEPEST_TILT, 0));
    }
}
