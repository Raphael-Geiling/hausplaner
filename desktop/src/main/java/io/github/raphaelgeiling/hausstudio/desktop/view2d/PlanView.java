package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import io.github.raphaelgeiling.hausstudio.core.element.Catalogue;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import io.github.raphaelgeiling.hausstudio.desktop.control.MouseDrag;
import io.github.raphaelgeiling.hausstudio.desktop.control.WheelZoom;
import java.util.List;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

/** Plan view: shows the building from above on a grid of square metres. */
public final class PlanView extends Pane {

    private static final double VISIBLE_WIDTH = 14;
    private static final double VISIBLE_HEIGHT = 12;
    private static final double FARTHEST_ZOOM = 0.6;
    private static final double CLOSEST_ZOOM = 5;
    private static final double MAX_SIDEWAYS = 6;
    private static final double MAX_UPWARDS = 4;

    private final Grid grid = new Grid();
    private final Path walls = new Path();
    private final Translate origin = new Translate();
    private final Scale scale = new Scale();
    private Point middle = new Point(0, 0);
    private double zoom = 1;

    public PlanView() {
        grid.getStyleClass().add("grid");
        grid.setManaged(false);
        walls.getStyleClass().add("walls");
        walls.setManaged(false);
        walls.getTransforms().addAll(origin, scale);
        getChildren().addAll(grid, walls);
        new WheelZoom(this, this::zoomTo);
        new MouseDrag(this, this::drag);
    }

    /** Draws all walls in metres as one area, so that no lines appear where they meet. */
    public void show(Storey storey) {
        walls.getElements().clear();
        for (List<Point> outline : Catalogue.wallOutlines(storey)) {
            Point start = outline.get(0);
            walls.getElements().add(new MoveTo(start.x(), start.y()));
            for (Point point : outline.subList(1, outline.size())) {
                walls.getElements().add(new LineTo(point.x(), point.y()));
            }
            walls.getElements().add(new ClosePath());
        }
    }

    /** Zooms around a place in the view, which stays where it is. */
    void zoomTo(double x, double y, double factor) {
        double before = metre();
        zoom = Math.clamp(zoom * factor, FARTHEST_ZOOM, CLOSEST_ZOOM);
        double change = 1 / before - 1 / metre();
        moveMiddle((x - getWidth() / 2) * change, (y - getHeight() / 2) * change);
    }

    /** Moves the plan along with the mouse. */
    void drag(MouseButton button, double right, double down) {
        if (button == MouseButton.PRIMARY || button == MouseButton.MIDDLE) {
            moveMiddle(-right / metre(), -down / metre());
        }
    }

    /** Shows another part of the plan, but never loses the house. */
    private void moveMiddle(double right, double down) {
        middle =
                new Point(
                        Math.clamp(middle.x() + right, -MAX_SIDEWAYS, MAX_SIDEWAYS),
                        Math.clamp(middle.y() + down, -MAX_UPWARDS, MAX_UPWARDS));
        requestLayout();
    }

    /** Moves the origin of the plan and the length of a metre to fit the visible part. */
    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        double metre = metre();
        origin.setX(getWidth() / 2 - middle.x() * metre);
        origin.setY(getHeight() / 2 - middle.y() * metre);
        scale.setX(metre);
        scale.setY(metre);
        grid.resize(getWidth(), getHeight());
        grid.show(origin.getX(), origin.getY(), metre);
    }

    /** Returns the length of one metre in pixels. */
    private double metre() {
        return zoom * Math.min(getWidth() / VISIBLE_WIDTH, getHeight() / VISIBLE_HEIGHT);
    }
}
