package io.github.raphaelgeiling.hausstudio.desktop.window;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

/** Lets the user move the divider of the split pane with its grip or the arrow keys. */
final class ViewDivider {

    private static final double GLIDE_MILLIS = 2500;

    private final SplitPane splitPane;
    private final Runnable onMove;
    private final Timeline glide = new Timeline();
    private final ReadOnlyBooleanWrapper moving = new ReadOnlyBooleanWrapper();
    private KeyCode heldKey;

    /** Listens to the keys of the whole area, a held key can outlast the focus of the divider. */
    ViewDivider(Node area, SplitPane splitPane, Runnable onMove) {
        this.splitPane = splitPane;
        this.onMove = onMove;
        splitPane.addEventFilter(MouseEvent.ANY, this::moveByGrip);
        area.addEventFilter(KeyEvent.ANY, this::moveByArrowKeys);
        area.focusWithinProperty().subscribe(this::releaseWithoutFocus);
        glide.currentTimeProperty().addListener(observable -> onMove.run());
        glide.setOnFinished(event -> release());
    }

    /** True from the first movement until the user lets go of the divider. */
    ReadOnlyBooleanProperty movingProperty() {
        return moving.getReadOnlyProperty();
    }

    double position() {
        return splitPane.getDividerPositions()[0];
    }

    /** Ends the movement and leaves the divider where it is. */
    void release() {
        if (moving.get()) {
            glide.stop();
            onMove.run();
            moving.set(false);
        }
    }

    static boolean isDivider(Node node) {
        return node != null && node.getStyleClass().contains("split-pane-divider");
    }

    /** Lets only the grip move the divider, so the line is never dragged by accident. */
    private void moveByGrip(MouseEvent event) {
        if (!(event.getTarget() instanceof Node target)) {
            return;
        }
        if (isDivider(target)) {
            event.consume();
        } else if (isDivider(target.getParent())) {
            if (event.getEventType() == MouseEvent.MOUSE_DRAGGED && start()) {
                onMove.run();
            } else if (event.getEventType() == MouseEvent.MOUSE_RELEASED) {
                release();
            }
        }
    }

    /** Moves the selected divider as long as one of the two matching arrow keys is held. */
    private void moveByArrowKeys(KeyEvent event) {
        if (event.getCode() == heldKey) {
            event.consume();
            if (event.getEventType() == KeyEvent.KEY_RELEASED) {
                heldKey = null;
                release();
            }
        } else if (event.getEventType() == KeyEvent.KEY_PRESSED
                && event.getTarget() instanceof Node target
                && isDivider(target)) {
            boolean sideBySide = splitPane.getOrientation() == Orientation.HORIZONTAL;
            if (event.getCode() == (sideBySide ? KeyCode.LEFT : KeyCode.UP)) {
                glideTo(0, event);
            } else if (event.getCode() == (sideBySide ? KeyCode.RIGHT : KeyCode.DOWN)) {
                glideTo(1, event);
            }
        }
    }

    /** Moves the divider at a steady speed until the key is released or the end is reached. */
    private void glideTo(double end, KeyEvent event) {
        event.consume();
        heldKey = event.getCode();
        glide.stop();
        if (start()) {
            glide.getKeyFrames()
                    .setAll(
                            new KeyFrame(
                                    Duration.millis(GLIDE_MILLIS * Math.abs(end - position())),
                                    new KeyValue(
                                            splitPane.getDividers().getFirst().positionProperty(),
                                            end)));
            glide.play();
        }
    }

    /** Begins the movement, unless its listener has just removed the divider. */
    private boolean start() {
        moving.set(true);
        if (splitPane.getDividers().isEmpty()) {
            moving.set(false);
        }
        return moving.get();
    }

    /** Forgets the held key when its release goes to another part or window. */
    private void releaseWithoutFocus(boolean focused) {
        if (!focused && heldKey != null) {
            heldKey = null;
            release();
        }
    }
}
