package io.github.raphaelgeiling.hausstudio.desktop.control;

import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/** Button with a line icon, given as an SVG path. */
public final class IconButton extends Button {

    private final SVGPath icon = new SVGPath();

    public IconButton() {
        icon.getStyleClass().add("icon");
        StackPane iconBox = new StackPane(icon);
        iconBox.getStyleClass().add("icon-box");
        setGraphic(iconBox);
    }

    public String getIcon() {
        return icon.getContent();
    }

    public void setIcon(String path) {
        icon.setContent(path);
    }
}
