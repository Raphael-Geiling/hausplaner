package io.github.raphaelgeiling.hausstudio.desktop.window;

import io.github.raphaelgeiling.hausstudio.core.element.ExampleHouse;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import io.github.raphaelgeiling.hausstudio.desktop.control.Motion;
import io.github.raphaelgeiling.hausstudio.desktop.control.SlidingSwitch;
import io.github.raphaelgeiling.hausstudio.desktop.view2d.PlanView;
import io.github.raphaelgeiling.hausstudio.desktop.view3d.ModelView;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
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
    private ViewDivider divider;

    @FXML private ResourceBundle resources;
    @FXML private Node root;
    @FXML private SlidingSwitch viewSwitch;
    @FXML private Toggle planOnly;
    @FXML private Toggle modelOnly;
    @FXML private Toggle bothViews;
    @FXML private SplitPane splitPane;
    @FXML private PlanView plan;
    @FXML private ModelView model;

    /** Connects switch, divider and keys, a click into the views or Esc ends the movement. */
    @FXML
    private void initialize() {
        Storey house = ExampleHouse.groundFloor();
        plan.show(house);
        model.show(house);
        root.sceneProperty().subscribe(this::prepareScene);
        splitPane.skinProperty().subscribe(this::prepareDivider);
        viewSwitch
                .getToggleGroup()
                .selectedToggleProperty()
                .addListener(observable -> {
                    if (!divider.movingProperty().get()) {
                        slideToSelectedView(SLIDE_MILLIS);
                    }
                });
        slide.setOnFinished(event -> showSelectedView());
        splitPane.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> leaveDivider());
        root.addEventFilter(
                KeyEvent.KEY_PRESSED,
                event -> {
                    if (event.getCode() == KeyCode.ESCAPE) {
                        leaveDivider();
                    }
                });
        viewSwitch.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> divider.release());
        divider = new ViewDivider(root, splitPane, this::selectViewAtPosition);
        divider.movingProperty().addListener(observable -> connectMovements());
    }

    /** Starts without a selected button and connects the keyboard shortcuts of the views. */
    private void prepareScene(Scene scene) {
        if (scene != null) {
            root.requestFocus();
            connect(scene, Shortcut.PLAN_VIEW, planOnly);
            connect(scene, Shortcut.MODEL_VIEW, modelOnly);
            connect(scene, Shortcut.SPLIT_VIEW, bothViews);
        }
    }

    private void connect(Scene scene, Shortcut shortcut, Toggle view) {
        shortcut.connect(
                scene,
                () -> {
                    divider.release();
                    view.setSelected(true);
                });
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
        if (!bothViews.isSelected() && ViewDivider.isDivider(root.getScene().getFocusOwner())) {
            root.requestFocus();
        }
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
        prepareDivider();
    }

    /** Sets up the divider, the split pane creates a new one whenever a second view appears. */
    private void prepareDivider() {
        Node line = splitPane.lookup(".split-pane-divider");
        if (line != null) {
            line.opacityProperty().bind(dividerOpacity);
            line.setFocusTraversable(true);
            line.setAccessibleText(resources.getString("view.divider"));
        }
    }

    private double selectedPosition() {
        if (planOnly.isSelected()) {
            return 1;
        }
        return modelOnly.isSelected() ? 0 : MIDDLE;
    }

    /** Ends every movement and frees the arrow keys, the next Tab leads to the divider again. */
    private void leaveDivider() {
        divider.release();
        skipSlide();
        root.requestFocus();
    }

    private void skipSlide() {
        if (slide.getStatus() == Animation.Status.RUNNING) {
            slide.stop();
            showSelectedView();
        }
    }

    /** Ends the slide when the user takes the divider, and finishes the way to a single view. */
    private void connectMovements() {
        if (divider.movingProperty().get()) {
            skipSlide();
        } else if (!bothViews.isSelected()) {
            slideToSelectedView(EDGE_SLIDE_MILLIS);
        }
    }

    /** Selects a single view as soon as the divider is almost at the edge. */
    private void selectViewAtPosition() {
        if (divider.position() < EDGE) {
            modelOnly.setSelected(true);
        } else if (divider.position() > 1 - EDGE) {
            planOnly.setSelected(true);
        } else {
            bothViews.setSelected(true);
        }
    }
}
