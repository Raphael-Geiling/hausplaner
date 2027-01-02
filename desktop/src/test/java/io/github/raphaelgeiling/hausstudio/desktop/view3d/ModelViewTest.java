package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import io.github.raphaelgeiling.hausstudio.desktop.window.JavaFxThread;
import javafx.event.EventType;
import javafx.geometry.Point3D;
import javafx.scene.Camera;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.SubScene;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ModelViewTest {

    @ParameterizedTest
    @CsvSource({"1900, 1000, 15", "950, 1000, 20"})
    void cameraKeepsTheVisibleAreaInView(double width, double height, double visible)
            throws Exception {
        JavaFxThread.run(() -> {
            ModelView view = new ModelView();
            view.resize(width, height);
            view.layout();

            Camera camera = ((SubScene) view.getChildren().getLast()).getCamera();
            double distance = camera.localToParent(Point3D.ZERO).distance(0, -3, 0);
            assertEquals(visible / 2 / Math.tan(Math.toRadians(13)), distance, 0.001);
        });
    }

    @Test
    void colorsFollowTheStyleSheet() throws Exception {
        JavaFxThread.run(() -> {
            ModelView view = new ModelView();
            view.getStyleClass().add("drawing-area");
            StackPane root = new StackPane(view);
            root.setStyle("-color-bg-inset: red; -color-border-subtle: blue;");
            new Scene(root).getStylesheets().add("/css/app.css");
            root.applyCss();

            SubScene space = (SubScene) view.getChildren().getLast();
            Group ground = (Group) ((Group) space.getRoot()).getChildren().getFirst();
            MeshView grid = (MeshView) ground.getChildren().getFirst();
            Image image = ((PhongMaterial) grid.getMaterial()).getDiffuseMap();
            assertEquals(Color.RED, space.getFill());
            assertEquals(Color.BLUE, image.getPixelReader().getColor(0, 0));
        });
    }

    @Test
    void onlyTheLeftButtonTurnsTheHouse() throws Exception {
        JavaFxThread.run(() -> {
            ModelView view = new ModelView();
            view.resize(1900, 1000);
            view.layout();
            Camera camera = ((SubScene) view.getChildren().getLast()).getCamera();
            Point3D start = camera.localToParent(Point3D.ZERO);

            drag(view, MouseButton.SECONDARY);
            assertEquals(start, camera.localToParent(Point3D.ZERO));

            drag(view, MouseButton.PRIMARY);
            assertNotEquals(start, camera.localToParent(Point3D.ZERO));
        });
    }

    private static void drag(ModelView view, MouseButton button) {
        fire(view, MouseEvent.MOUSE_PRESSED, 100, button);
        fire(view, MouseEvent.MOUSE_DRAGGED, 200, button);
    }

    private static void fire(
            ModelView view, EventType<MouseEvent> type, double x, MouseButton button) {
        boolean left = button == MouseButton.PRIMARY;
        view.fireEvent(
                new MouseEvent(
                        type, x, 100, x, 100, button, 1, false, false, false, false, left, false,
                        !left, false, false, false, null));
    }
}
