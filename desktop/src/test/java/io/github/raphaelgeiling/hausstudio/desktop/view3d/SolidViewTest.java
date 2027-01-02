package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.shape.Solid;
import io.github.raphaelgeiling.hausstudio.desktop.window.JavaFxThread;
import java.util.List;
import java.util.stream.IntStream;
import javafx.geometry.BoundingBox;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.TriangleMesh;
import org.junit.jupiter.api.Test;

class SolidViewTest {

    private static final Solid BOX =
            Solid.upright(
                    List.of(new Point(0, 0), new Point(0, 1), new Point(3, 1), new Point(3, 0)), 2);

    @Test
    void solidStandsOnTheGround() throws Exception {
        JavaFxThread.run(() -> {
            SolidView view = new SolidView();
            view.show(List.of(BOX));

            assertEquals(new BoundingBox(0, -2, -1, 3, 2, 1), view.getBoundsInLocal());
        });
    }

    @Test
    void colorDependsOnTheDirectionOfTheFace() throws Exception {
        JavaFxThread.run(() -> {
            SolidView view = new SolidView();
            view.show(List.of(BOX));
            view.paint(Color.RED, Color.LIME, Color.BLUE);

            List<Color> colors = IntStream.range(0, 6).mapToObj(i -> colorOf(i, view)).toList();
            assertEquals(
                    List.of(Color.RED, Color.RED, Color.BLUE, Color.LIME, Color.BLUE, Color.LIME),
                    colors);
        });
    }

    private static Color colorOf(int face, SolidView view) {
        float[] place = ((TriangleMesh) view.getMesh()).getTexCoords().toArray(2 * face, null, 2);
        Image image = ((PhongMaterial) view.getMaterial()).getDiffuseMap();
        return image.getPixelReader()
                .getColor(
                        (int) (place[0] * image.getWidth()), (int) (place[1] * image.getHeight()));
    }
}
