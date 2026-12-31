package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atlantafx.base.controls.ToggleLabel;
import io.github.raphaelgeiling.hausstudio.desktop.control.Motion;
import io.github.raphaelgeiling.hausstudio.desktop.control.SlidingSwitch;
import java.io.IOException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.css.PseudoClass;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import org.junit.jupiter.api.Test;

class MainWindowTest {

    private static final PseudoClass MARKED = PseudoClass.getPseudoClass("marked");

    @Test
    void startsInSplitViewWithTheMarkerBelowIt() throws Exception {
        JavaFxThread.run(() -> {
            Parent root = showMainWindow();
            ToggleLabel splitView = segments(root).getLast();
            Region marker = (Region) root.lookup(".indicator");

            assertTrue(splitView.isSelected());
            assertTrue(isMarked(splitView));
            assertEquals(splitView.getLayoutX(), marker.getLayoutX());
            assertEquals(splitView.getWidth(), marker.getPrefWidth());
        });
    }

    @Test
    void textChangesWithTheMarkerOrAtOnceWithoutAnimations() throws Exception {
        JavaFxThread.run(() -> {
            List<ToggleLabel> segments = segments(showMainWindow());

            segments.getFirst().setSelected(true);

            assertEquals(Motion.isReduced(), isMarked(segments.getFirst()));
            assertEquals(!Motion.isReduced(), isMarked(segments.getLast()));
        });
    }

    private static Parent showMainWindow() throws IOException {
        Parent root =
                FXMLLoader.load(
                        MainWindowTest.class.getResource("/fxml/main-window.fxml"),
                        ResourceBundle.getBundle("i18n.messages"));
        new Scene(root, 1280, 800);
        root.applyCss();
        root.layout();
        return root;
    }

    private static List<ToggleLabel> segments(Parent root) {
        return ((SlidingSwitch) root.lookup(".segmented-control")).getSegments();
    }

    private static boolean isMarked(ToggleLabel segment) {
        return segment.getPseudoClassStates().contains(MARKED);
    }
}
