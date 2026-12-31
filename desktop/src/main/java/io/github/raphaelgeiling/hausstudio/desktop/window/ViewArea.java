package io.github.raphaelgeiling.hausstudio.desktop.window;

import io.github.raphaelgeiling.hausstudio.desktop.control.Motion;
import io.github.raphaelgeiling.hausstudio.desktop.control.SlidingSwitch;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Toggle;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

/** Shows the plan, the 3D model or both, separated by a divider. */
public final class ViewArea {

    private static final double SLIDE_MILLIS = 1000;
    private static final double EDGE_SLIDE_MILLIS = 250;
    private static final double EDGE = 0.1;
    private static final double MIDDLE = 0.5;
    private static final Interpolator SLIDE_CURVE = Interpolator.SPLINE(0.6, 0, 0.4, 1);

    private final Timeline slide = new Timeline();
    private final DoubleProperty dividerOpacity = new SimpleDoubleProperty(1);
    private boolean dragging;

    @FXML private Node root;
    @FXML private SlidingSwitch viewSwitch;
    @FXML private Toggle planOnly;
    @FXML private Toggle modelOnly;
    @FXML private Toggle bothViews;
    @FXML private SplitPane splitPane;
    @FXML private Node plan;
    @FXML private Node model;

    /** Connects the switch and lets a click into the views or Esc skip the movement. */
    @FXML
    private void initialize() {
        splitPane.skinProperty().subscribe(this::bindDividerOpacity);
        viewSwitch
                .getToggleGroup()
                .selectedToggleProperty()
                .addListener(observable -> {
                    if (!dragging) {
                        slideToSelectedView(SLIDE_MILLIS);
                    }
                });
        slide.setOnFinished(event -> showSelectedView());
        splitPane.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> skipSlide());
        root.addEventFilter(
                KeyEvent.KEY_PRESSED,
                event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        skipSlide();
                    }
                });
        splitPane.addEventFilter(MouseEvent.ANY, this::moveByGrip);
    }

    /** Moves and fades the divider until one view is left, or brings it back to the middle. */
    private void slideToSelectedView(double millis) {
        slide.stop();
        if (splitPane.getItems().size() == 1 && !bothViews.isSelected()) {
            showSelectedView();
            return;
        }
        bringBackHiddenView();
        slide.getKeyFrames()
                .setAll(
                        new KeyFrame(
                                Motion.millis(millis),
                                new KeyValue(
                                        splitPane.getDividers().getFirst().positionProperty(),
                                        selectedPosition(),
                                        SLIDE_CURVE),
                                new KeyValue(
                                        dividerOpacity,
                                        bothViews.isSelected() ? 1 : 0,
                                        SLIDE_CURVE)));
        slide.play();
    }

    /** Leaves only the selected view and no divider, or puts the divider in its final place. */
    private void showSelectedView() {
        if (planOnly.isSelected()) {
            splitPane.getItems().setAll(plan);
        } else if (modelOnly.isSelected()) {
            splitPane.getItems().setAll(model);
        } else {
            splitPane.setDividerPositions(MIDDLE);
            dividerOpacity.set(1);
        }
    }

    private void bringBackHiddenView() {
        if (!splitPane.getItems().contains(model)) {
            splitPane.getItems().add(model);
            splitPane.setDividerPositions(1);
        } else if (!splitPane.getItems().contains(plan)) {
            splitPane.getItems().addFirst(plan);
            splitPane.setDividerPositions(0);
        }
        bindDividerOpacity();
    }

    /** Connects the visible divider, the split pane creates a new one for every second view. */
    private void bindDividerOpacity() {
        Node divider = splitPane.lookup(".split-pane-divider");
        if (divider != null) {
            divider.opacityProperty().bind(dividerOpacity);
        }
    }

    private double selectedPosition() {
        if (planOnly.isSelected()) {
            return 1;
        }
        return modelOnly.isSelected() ? 0 : MIDDLE;
    }

    private void skipSlide() {
        if (isSliding()) {
            slide.stop();
            showSelectedView();
        }
    }

    private boolean isSliding() {
        return slide.getStatus() == Animation.Status.RUNNING;
    }

    /** Lets only the grip move the divider, so the line is never dragged by accident. */
    private void moveByGrip(MouseEvent event) {
        if (!(event.getTarget() instanceof Node target)) {
            return;
        }
        if (isDivider(target)) {
            event.consume();
        } else if (isDivider(target.getParent())) {
            if (event.getEventType() == MouseEvent.MOUSE_DRAGGED) {
                dragging = true;
                selectViewAtPosition();
            } else if (event.getEventType() == MouseEvent.MOUSE_RELEASED && dragging) {
                selectViewAtPosition();
                dragging = false;
                if (!bothViews.isSelected()) {
                    slideToSelectedView(EDGE_SLIDE_MILLIS);
                }
            }
        }
    }

    /** Selects a single view as soon as the other one is dragged almost to the edge. */
    private void selectViewAtPosition() {
        if (position() < EDGE) {
            modelOnly.setSelected(true);
        } else if (position() > 1 - EDGE) {
            planOnly.setSelected(true);
        } else {
            bothViews.setSelected(true);
        }
    }

    private double position() {
        return splitPane.getDividerPositions()[0];
    }

    private static boolean isDivider(Node node) {
        return node != null && node.getStyleClass().contains("split-pane-divider");
    }
}
