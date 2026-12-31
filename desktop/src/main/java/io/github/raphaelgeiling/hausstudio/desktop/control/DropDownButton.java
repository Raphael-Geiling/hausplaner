package io.github.raphaelgeiling.hausstudio.desktop.control;

import javafx.scene.control.MenuButton;
import javafx.scene.layout.Region;

/** Button that opens a list, with a small arrow right next to its text. */
public final class DropDownButton extends MenuButton {

    public DropDownButton() {
        Region arrow = new Region();
        arrow.getStyleClass().add("small-arrow");
        setGraphic(arrow);
        getStyleClass().add("no-arrow");
    }
}
