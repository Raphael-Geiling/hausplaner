package io.github.raphaelgeiling.hausstudio.desktop.view2d;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;

/** Grid of square metres, made of single lines because they are drawn faster than one path. */
final class Grid extends Pane {

    private double originX;
    private double originY;
    private double metre = 1;
    private int used;

    /** Sets where the origin of the plan lies and how long a metre is, both in pixels. */
    void show(double originX, double originY, double metre) {
        this.originX = originX;
        this.originY = originY;
        this.metre = metre;
        requestLayout();
    }

    /** Draws one line per metre, a line always runs through the origin of the plan. */
    @Override
    protected void layoutChildren() {
        used = 0;
        for (double x = firstLine(originX); x < getWidth(); x += metre) {
            place(x, 0, x, getHeight());
        }
        for (double y = firstLine(originY); y < getHeight(); y += metre) {
            place(0, y, getWidth(), y);
        }
        for (Node unused : getChildren().subList(used, getChildren().size())) {
            unused.setVisible(false);
        }
    }

    private double firstLine(double origin) {
        return (origin % metre + metre) % metre;
    }

    /** Moves the next line to its place and only creates it if there are not enough yet. */
    private void place(double startX, double startY, double endX, double endY) {
        if (used == getChildren().size()) {
            Line line = new Line();
            line.setManaged(false);
            getChildren().add(line);
        }
        Line line = (Line) getChildren().get(used++);
        line.setStartX(startX);
        line.setStartY(startY);
        line.setEndX(endX);
        line.setEndY(endY);
        line.setVisible(true);
    }
}
