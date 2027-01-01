package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import io.github.raphaelgeiling.hausstudio.core.element.Catalogue;
import io.github.raphaelgeiling.hausstudio.core.geometry.Point;
import io.github.raphaelgeiling.hausstudio.core.model.Storey;
import java.util.List;
import javafx.scene.layout.Pane;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;

/** Plan view: shows the building from above on a grid of square metres. */
public final class PlanView extends Pane {

    private static final double VISIBLE_WIDTH = 14;
    private static final double VISIBLE_HEIGHT = 12;

    private final Path grid = layer("grid");
    private final Path walls = layer("walls");
    private Storey storey = Storey.empty();

    public PlanView() {
        getChildren().addAll(grid, walls);
    }

    private static Path layer(String styleClass) {
        Path layer = new Path();
        layer.getStyleClass().add(styleClass);
        layer.setManaged(false);
        return layer;
    }

    public void show(Storey storey) {
        this.storey = storey;
        requestLayout();
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        double metre = Math.min(getWidth() / VISIBLE_WIDTH, getHeight() / VISIBLE_HEIGHT);
        drawGrid(metre);
        drawWalls(metre);
    }

    /** Draws one line per metre, starting from the middle of the view. */
    private void drawGrid(double metre) {
        double width = getWidth();
        double height = getHeight();
        grid.getElements().clear();
        for (double x = width / 2 % metre; x < width; x += metre) {
            grid.getElements().addAll(new MoveTo(x, 0), new LineTo(x, height));
        }
        for (double y = height / 2 % metre; y < height; y += metre) {
            grid.getElements().addAll(new MoveTo(0, y), new LineTo(width, y));
        }
    }

    /** Draws all walls as one area, so that no lines appear where they meet. */
    private void drawWalls(double metre) {
        walls.getElements().clear();
        for (List<Point> outline : Catalogue.wallOutlines(storey)) {
            Point start = outline.get(0);
            walls.getElements().add(new MoveTo(screenX(start, metre), screenY(start, metre)));
            for (Point point : outline.subList(1, outline.size())) {
                walls.getElements().add(new LineTo(screenX(point, metre), screenY(point, metre)));
            }
            walls.getElements().add(new ClosePath());
        }
    }

    private double screenX(Point point, double metre) {
        return getWidth() / 2 + point.x() * metre;
    }

    private double screenY(Point point, double metre) {
        return getHeight() / 2 + point.y() * metre;
    }
}
