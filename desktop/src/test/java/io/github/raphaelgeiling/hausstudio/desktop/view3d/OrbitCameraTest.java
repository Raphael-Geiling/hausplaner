package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.raphaelgeiling.hausstudio.desktop.window.JavaFxThread;
import javafx.geometry.Point3D;
import org.junit.jupiter.api.Test;

class OrbitCameraTest {

    private static final Point3D TARGET = new Point3D(0, -3, 0);

    @Test
    void dragToTheRightLeadsFromTheRightCornerToTheFront() throws Exception {
        JavaFxThread.run(() -> {
            OrbitCamera camera = new OrbitCamera();
            camera.fit(1900, 1000);
            assertTrue(position(camera).getX() > 1);

            camera.orbit(38 / 0.35, 0);

            assertEquals(0, position(camera).getX(), 0.001);
            assertTrue(position(camera).getZ() < 0);
        });
    }

    @Test
    void cameraStaysBetweenTheSideAndTheTop() throws Exception {
        JavaFxThread.run(() -> {
            OrbitCamera camera = new OrbitCamera();
            camera.fit(1900, 1000);

            camera.orbit(0, -10_000);
            assertEquals(0, angleAboveTarget(camera), 0.001);

            camera.orbit(0, 10_000);
            assertEquals(85, angleAboveTarget(camera), 0.001);
        });
    }

    private static Point3D position(OrbitCamera camera) {
        return camera.localToParent(Point3D.ZERO);
    }

    private static double angleAboveTarget(OrbitCamera camera) {
        Point3D fromTarget = position(camera).subtract(TARGET);
        return Math.toDegrees(Math.asin(-fromTarget.getY() / fromTarget.magnitude()));
    }
}
