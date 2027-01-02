package io.github.raphaelgeiling.hausstudio.desktop.control;

import javafx.animation.AnimationTimer;
import javafx.scene.Node;
import javafx.scene.input.ScrollEvent;

/** Turns the steps of the mouse wheel into a smooth zoom towards the mouse. */
public final class WheelZoom {

    private static final double SPEED = 0.0025;
    private static final double GLIDE_MILLIS = 70;
    private static final double SMALLEST_STEP = 0.001;

    private final Target target;
    private final AnimationTimer timer =
            new AnimationTimer() {
                @Override
                public void handle(long now) {
                    advance(Math.max(0, now - lastFrame) / 1e6);
                    lastFrame = now;
                }
            };
    private double mouseX;
    private double mouseY;
    private double remaining;
    private long lastFrame;

    public WheelZoom(Node view, Target target) {
        this.target = target;
        view.setOnScroll(this::turn);
    }

    /** Adds a step of the wheel to the zoom that is still running. */
    private void turn(ScrollEvent event) {
        mouseX = event.getX();
        mouseY = event.getY();
        if (remaining == 0) {
            lastFrame = System.nanoTime();
            timer.start();
        }
        remaining += event.getDeltaY() * SPEED;
    }

    /** Zooms by a share of what remains, so the movement slows down gently. */
    void advance(double millis) {
        double share = 1 - Math.exp(-millis / Motion.millis(GLIDE_MILLIS).toMillis());
        double step = Math.abs(remaining) < SMALLEST_STEP ? remaining : remaining * share;
        remaining -= step;
        target.zoomTo(mouseX, mouseY, Math.exp(step));
        if (remaining == 0) {
            timer.stop();
        }
    }

    /** View that gets larger by the factor around a place given in pixels. */
    public interface Target {
        void zoomTo(double x, double y, double factor);
    }
}
