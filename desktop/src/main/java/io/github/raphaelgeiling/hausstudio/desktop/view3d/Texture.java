package io.github.raphaelgeiling.hausstudio.desktop.view3d;

import java.util.function.BiFunction;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;

/** Painted image that gives 3D surfaces their exact colors. */
final class Texture extends WritableImage {

    private static final int PIXELS = 256;

    Texture() {
        super(PIXELS, PIXELS);
    }

    PhongMaterial material() {
        PhongMaterial material = new PhongMaterial(Color.WHITE);
        material.setDiffuseMap(this);
        return material;
    }

    /** Colors every pixel by its position in the image, from 0 to 1. */
    void paint(BiFunction<Double, Double, Color> color) {
        for (int y = 0; y < PIXELS; y++) {
            for (int x = 0; x < PIXELS; x++) {
                getPixelWriter()
                        .setColor(x, y, color.apply((x + 0.5) / PIXELS, (y + 0.5) / PIXELS));
            }
        }
    }
}
