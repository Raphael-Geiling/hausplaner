package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import java.util.function.BiFunction;
import javafx.scene.DepthTest;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

/** Flat ground around the building, its grid of square metres fades out towards the edge. */
final class Ground extends Group {

    private static final float HALF_SIZE = 26;
    private static final double FADE_START = 14;
    private static final int PIXELS = 256;
    private static final double LINE = 0.015;
    private static final double SOFT_EDGE = 0.035;

    private final WritableImage gridImage = new WritableImage(PIXELS, PIXELS);
    private final WritableImage fadeImage = new WritableImage(PIXELS, PIXELS);

    Ground() {
        MeshView fade = plane(fadeImage, 1);
        fade.setDepthTest(DepthTest.DISABLE);
        getChildren().addAll(plane(gridImage, 2 * HALF_SIZE), fade);
    }

    /**
     * Creates a plane of the full size that shows the image as often as given in each direction.
     */
    private static MeshView plane(Image image, float repeats) {
        TriangleMesh area = new TriangleMesh();
        area.getPoints()
                .setAll(
                        -HALF_SIZE,
                        0,
                        -HALF_SIZE,
                        HALF_SIZE,
                        0,
                        -HALF_SIZE,
                        HALF_SIZE,
                        0,
                        HALF_SIZE,
                        -HALF_SIZE,
                        0,
                        HALF_SIZE);
        area.getTexCoords().setAll(0, 0, repeats, 0, repeats, repeats, 0, repeats);
        area.getFaces().setAll(0, 0, 1, 1, 2, 2, 0, 0, 2, 2, 3, 3);
        PhongMaterial material = new PhongMaterial(Color.WHITE);
        material.setDiffuseMap(image);
        MeshView plane = new MeshView(area);
        plane.setMaterial(material);
        plane.setCullFace(CullFace.NONE);
        return plane;
    }

    /** Paints one square metre with a soft line at its edge, and the fade to the background. */
    void paint(Color line, Color area) {
        Color clear = Color.color(area.getRed(), area.getGreen(), area.getBlue(), 0);
        fill(
                gridImage,
                (x, y) -> {
                    double edge = Math.min(Math.min(x, 1 - x), Math.min(y, 1 - y));
                    return line.interpolate(area, (edge - LINE) / SOFT_EDGE);
                });
        fill(
                fadeImage,
                (x, y) -> {
                    double metres = Math.hypot(x - 0.5, y - 0.5) * 2 * HALF_SIZE;
                    return clear.interpolate(
                            area, (metres - FADE_START) / (HALF_SIZE - FADE_START));
                });
    }

    /** Colors every pixel by its position in the image, from 0 to 1. */
    private static void fill(WritableImage image, BiFunction<Double, Double, Color> color) {
        for (int y = 0; y < PIXELS; y++) {
            for (int x = 0; x < PIXELS; x++) {
                image.getPixelWriter()
                        .setColor(x, y, color.apply((x + 0.5) / PIXELS, (y + 0.5) / PIXELS));
            }
        }
    }
}
