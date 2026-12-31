package io.github.raphaelgeiling.hausstudio.desktop.control;

import atlantafx.base.controls.SegmentedControl;
import atlantafx.base.controls.SegmentedControlSkin;
import atlantafx.base.controls.ToggleLabel;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/** Lets the marker of the switch stretch on its way and swing out when it arrives. */
final class SlidingSwitchSkin extends SegmentedControlSkin {

    private static final Interpolator GLIDE = Interpolator.SPLINE(0.4, 0, 0.2, 1);
    private static final Interpolator STRETCH = Interpolator.SPLINE(0, 0, 0.58, 1);
    private static final Interpolator SWING = Interpolator.SPLINE(0.42, 0, 0.58, 1);

    private static final PseudoClass MARKED = PseudoClass.getPseudoClass("marked");

    private final Timeline movement = new Timeline();
    private final Scale spring = new Scale();

    SlidingSwitchSkin(SegmentedControl control) {
        super(control);
        stretchAwayFromTheEdges();
        for (ToggleLabel segment : control.getSegments()) {
            reserveBoldWidth(segment);
            segment.boundsInParentProperty().subscribe(bounds -> followLayout(segment));
        }
        indicator.layoutXProperty().subscribe(this::markCoveredSegment);
        indicator.prefWidthProperty().subscribe(this::markCoveredSegment);
    }

    /** Moves the fixed point of the stretching along, so the marker never crosses the border. */
    private void stretchAwayFromTheEdges() {
        var freeWidth = labelBox.widthProperty().subtract(indicator.widthProperty());
        spring.pivotXProperty()
                .bind(
                        indicator
                                .widthProperty()
                                .multiply(indicator.layoutXProperty())
                                .divide(Bindings.max(1, freeWidth)));
        spring.pivotYProperty().bind(indicator.heightProperty().divide(2));
        indicator.getTransforms().add(spring);
    }

    /** Keeps the marker on the selected segment when the window or its style changes. */
    private void followLayout(ToggleLabel segment) {
        if (segment.isSelected() && !animating) {
            moveIndicator(segment);
        }
    }

    /** Marks the selected segment once the marker covers it, and the last one until it has left. */
    private void markCoveredSegment() {
        double left = indicator.getLayoutX();
        double right = left + indicator.getPrefWidth();
        for (ToggleLabel segment : getSkinnable().getSegments()) {
            double middle = segment.getBoundsInParent().getCenterX();
            boolean covered = left <= middle && middle <= right;
            boolean marked = segment.getPseudoClassStates().contains(MARKED);
            segment.pseudoClassStateChanged(MARKED, covered && (segment.isSelected() || marked));
        }
    }

    /** Moves the marker to the segment, at once before the first layout or without animations. */
    @Override
    protected void animateIndicator(ToggleLabel target) {
        if (target.getWidth() == 0 || Motion.isReduced()) {
            moveIndicator(target);
            return;
        }
        movement.stop();
        animating = true;
        movement.getKeyFrames()
                .setAll(
                        swing(0, 1, 1, STRETCH),
                        swing(192, 1.14, 0.9, STRETCH),
                        new KeyFrame(
                                Duration.millis(400),
                                new KeyValue(
                                        indicator.layoutXProperty(), target.getLayoutX(), GLIDE),
                                new KeyValue(
                                        indicator.prefWidthProperty(), target.getWidth(), GLIDE)),
                        swing(410, 0.95, 1.04, SWING),
                        swing(531, 1.015, 0.99, SWING),
                        swing(640, 1, 1, SWING));
        movement.setOnFinished(event -> animating = false);
        movement.play();
    }

    private KeyFrame swing(double millis, double x, double y, Interpolator curve) {
        return new KeyFrame(
                Duration.millis(millis),
                new KeyValue(spring.xProperty(), x, curve),
                new KeyValue(spring.yProperty(), y, curve));
    }

    /** Keeps the width of a segment when its text becomes bold. */
    private static void reserveBoldWidth(ToggleLabel segment) {
        segment.minWidthProperty()
                .bind(
                        Bindings.createDoubleBinding(
                                () -> boldWidth(segment),
                                segment.fontProperty(),
                                segment.insetsProperty()));
    }

    private static double boldWidth(ToggleLabel segment) {
        Text text = new Text(segment.getText());
        Font font = segment.getFont();
        text.setFont(Font.font(font.getFamily(), FontWeight.BOLD, font.getSize()));
        double sides = segment.snappedLeftInset() + segment.snappedRightInset();
        return Math.ceil(text.getLayoutBounds().getWidth()) + sides;
    }
}
