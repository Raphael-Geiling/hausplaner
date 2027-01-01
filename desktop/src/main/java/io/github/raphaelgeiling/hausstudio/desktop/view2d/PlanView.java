package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import javafx.scene.layout.Pane;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;

/** Plan view: shows the building from above on a grid of square metres. */
public final class PlanView extends Pane {

    private static final double VISIBLE_WIDTH = 14;
    private static final double VISIBLE_HEIGHT = 12;

    private final Path grid = new Path();

    public PlanView() {
        grid.getStyleClass().add("grid");
        grid.setManaged(false);
        getChildren().add(grid);
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        drawGrid();
    }

    /** Draws one line per metre, starting from the middle of the view. */
    private void drawGrid() {
        double width = getWidth();
        double height = getHeight();
        double metre = Math.min(width / VISIBLE_WIDTH, height / VISIBLE_HEIGHT);
        grid.getElements().clear();
        for (double x = width / 2 % metre; x < width; x += metre) {
            grid.getElements().addAll(new MoveTo(x, 0), new LineTo(x, height));
        }
        for (double y = height / 2 % metre; y < height; y += metre) {
            grid.getElements().addAll(new MoveTo(0, y), new LineTo(width, y));
        }
    }
}
