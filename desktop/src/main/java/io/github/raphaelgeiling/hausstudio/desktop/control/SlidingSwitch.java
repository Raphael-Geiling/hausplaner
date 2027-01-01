package io.github.raphaelgeiling.hausstudio.desktop.control;

import atlantafx.base.controls.SegmentedControl;
import atlantafx.base.controls.ToggleLabel;
import javafx.scene.control.Skin;

/** Switch with a marker that slides to the selected segment. */
public final class SlidingSwitch extends SegmentedControl {

    /** Keeps the segment chosen in the layout, the original control always selects the first. */
    @Override
    protected Skin<?> createDefaultSkin() {
        ToggleLabel selected =
                getSegments().stream().filter(ToggleLabel::isSelected).findFirst().orElseThrow();
        SlidingSwitchSkin skin = new SlidingSwitchSkin(this);
        selected.setSelected(true);
        return skin;
    }
}
