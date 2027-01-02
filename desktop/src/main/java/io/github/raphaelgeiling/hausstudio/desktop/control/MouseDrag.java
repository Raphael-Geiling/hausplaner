package io.github.raphaelgeiling.hausstudio.desktop.control;

import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/** Tells a view with which button and how far the mouse is dragged, step by step. */
public final class MouseDrag {

    private final Target target;
    private MouseButton button = MouseButton.NONE;
    private double lastX;
    private double lastY;

    public MouseDrag(Node view, Target target) {
        this.target = target;
        view.setOnMousePressed(this::press);
        view.setOnMouseDragged(this::drag);
    }

    private void press(MouseEvent event) {
        button = event.getButton();
        remember(event);
    }

    private void drag(MouseEvent event) {
        double right = event.getX() - lastX;
        double down = event.getY() - lastY;
        remember(event);
        target.drag(button, right, down);
    }

    private void remember(MouseEvent event) {
        lastX = event.getX();
        lastY = event.getY();
    }

    /** View that reacts to a drag, the way since the last step is given in pixels. */
    public interface Target {
        void drag(MouseButton button, double right, double down);
    }
}
