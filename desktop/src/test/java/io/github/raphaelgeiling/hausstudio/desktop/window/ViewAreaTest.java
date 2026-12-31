package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atlantafx.base.controls.ToggleLabel;
import io.github.raphaelgeiling.hausstudio.desktop.control.SlidingSwitch;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.EventType;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Checks views and divider, side by side and one above the other. */
class ViewAreaTest {

    private Parent area;
    private SplitPane splitPane;
    private List<ToggleLabel> segments;
    private Node plan;
    private Node model;

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void singleViewHasNoDivider(Orientation orientation) throws Exception {
        JavaFxThread.run(() -> {
            showArea(orientation);

            select(0);
            assertEquals(List.of(plan), splitPane.getItems());
            select(1);
            assertEquals(List.of(model), splitPane.getItems());
        });
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void splitViewReturnsToTheMiddle(Orientation orientation) throws Exception {
        JavaFxThread.run(() -> {
            showArea(orientation);
            dragGripTo(0.3);

            select(1);
            select(0);
            select(2);

            assertEquals(List.of(plan, model), splitPane.getItems());
            assertEquals(0.5, position(), 0.01);
            assertEquals(1, grip().getParent().getOpacity());
        });
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void draggingToTheEdgeLeavesOneView(Orientation orientation) throws Exception {
        JavaFxThread.run(() -> {
            showArea(orientation);

            dragGripTo(0.05);
            assertTrue(segments.get(1).isSelected());
            assertEquals(List.of(model), splitPane.getItems());

            select(2);
            assertEquals(0.5, position(), 0.01);

            dragGripTo(0.95);
            assertTrue(segments.get(0).isSelected());
            assertEquals(List.of(plan), splitPane.getItems());
        });
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void pullingBackBeforeReleasingKeepsBothViews(Orientation orientation) throws Exception {
        JavaFxThread.run(() -> {
            showArea(orientation);
            Node grip = grip();

            fire(grip, MouseEvent.MOUSE_PRESSED, 0.5);
            moveTo(grip, 0.05);
            assertTrue(segments.get(1).isSelected());
            moveTo(grip, 0.5);
            fire(grip, MouseEvent.MOUSE_RELEASED, 0.5);

            assertTrue(segments.get(2).isSelected());
            assertEquals(List.of(plan, model), splitPane.getItems());
        });
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void changingTheViewOnTheWayDoesNotJump(Orientation orientation) throws Exception {
        JavaFxThread.run(() -> {
            showArea(orientation);

            segments.get(0).setSelected(true);
            fire(segments.get(2), MouseEvent.MOUSE_PRESSED, 0);

            assertEquals(List.of(plan, model), splitPane.getItems());
        });
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void lineBesideTheGripDoesNotMoveTheDivider(Orientation orientation) throws Exception {
        JavaFxThread.run(() -> {
            showArea(orientation);
            double before = position();

            drag(grip().getParent(), 0.7);

            assertEquals(before, position());
        });
    }

    private void showArea(Orientation orientation) throws Exception {
        FXMLLoader loader =
                new FXMLLoader(
                        getClass().getResource("/fxml/view-area.fxml"),
                        ResourceBundle.getBundle("i18n.messages"));
        area = loader.load();
        splitPane = (SplitPane) loader.getNamespace().get("splitPane");
        segments = ((SlidingSwitch) loader.getNamespace().get("viewSwitch")).getSegments();
        plan = (Node) loader.getNamespace().get("plan");
        model = (Node) loader.getNamespace().get("model");
        splitPane.setOrientation(orientation);
        new Scene(area, 1000, 800);
        layout();
        skipMovement();
    }

    private void select(int segment) {
        segments.get(segment).setSelected(true);
        skipMovement();
    }

    private void skipMovement() {
        fire(splitPane, MouseEvent.MOUSE_PRESSED, 0);
        layout();
    }

    private Node grip() {
        boolean sideBySide = splitPane.getOrientation() == Orientation.HORIZONTAL;
        return area.lookup(sideBySide ? ".horizontal-grabber" : ".vertical-grabber");
    }

    private void dragGripTo(double position) {
        drag(grip(), position);
    }

    private void drag(Node node, double position) {
        fire(node, MouseEvent.MOUSE_PRESSED, position());
        moveTo(node, position);
        fire(node, MouseEvent.MOUSE_RELEASED, position);
        skipMovement();
    }

    private void moveTo(Node node, double position) {
        fire(node, MouseEvent.MOUSE_DRAGGED, position);
        fire(node, MouseEvent.MOUSE_DRAGGED, position);
        layout();
    }

    private void layout() {
        area.applyCss();
        area.layout();
    }

    private double position() {
        return splitPane.getDividerPositions()[0];
    }

    /** Fires a mouse event at the given share of the width and height. */
    private void fire(Node node, EventType<MouseEvent> type, double share) {
        Point2D point = new Point2D(share * splitPane.getWidth(), share * splitPane.getHeight());
        node.fireEvent(
                new MouseEvent(
                        type,
                        point.getX(),
                        point.getY(),
                        point.getX(),
                        point.getY(),
                        MouseButton.PRIMARY,
                        1,
                        false,
                        false,
                        false,
                        false,
                        true,
                        false,
                        false,
                        false,
                        false,
                        false,
                        null));
    }
}
