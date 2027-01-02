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

    @Test
    void zoomKeepsTheMiddleAndStopsAtBothEnds() throws Exception {
        JavaFxThread.run(() -> {
            OrbitCamera camera = new OrbitCamera();
            camera.fit(1900, 1000);
            double start = position(camera).distance(TARGET);

            camera.zoom(1000);
            Point3D middle = camera.parentToLocal(TARGET);
            assertEquals(0, middle.getX(), 0.001);
            assertEquals(0, middle.getY(), 0.001);
            assertEquals(start / 3.3, middle.getZ(), 0.001);

            camera.zoom(0.0001);
            assertEquals(start / 0.625, camera.parentToLocal(TARGET).getZ(), 0.001);
        });
    }

    @Test
    void houseFollowsTheDraggedMouse() throws Exception {
        JavaFxThread.run(() -> {
            OrbitCamera camera = new OrbitCamera();
            camera.fit(1900, 1000);
            camera.orbit(0, 10_000);

            camera.pan(200, 100);

            double pixelsPerSlope = 500 / Math.tan(Math.toRadians(13));
            Point3D seen = camera.parentToLocal(TARGET);
            assertEquals(200, seen.getX() / seen.getZ() * pixelsPerSlope, 0.001);
            assertEquals(100, seen.getY() / seen.getZ() * pixelsPerSlope, 0.001);
        });
    }

    @Test
    void cameraNeverMovesBelowTheGround() throws Exception {
        JavaFxThread.run(() -> {
            OrbitCamera camera = new OrbitCamera();
            camera.fit(1900, 1000);
            camera.orbit(0, -10_000);

            camera.pan(0, -10_000);

            assertTrue(position(camera).getY() < 0);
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
