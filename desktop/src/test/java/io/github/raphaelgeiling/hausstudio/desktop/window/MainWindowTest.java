package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atlantafx.base.controls.ToggleLabel;
import io.github.raphaelgeiling.hausstudio.desktop.control.Motion;
import io.github.raphaelgeiling.hausstudio.desktop.control.SlidingSwitch;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;
import javafx.css.PseudoClass;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.TraversalDirection;
import javafx.scene.control.Button;
import javafx.scene.control.SplitPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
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

    @Test
    void onlyTheDividerIsReachedWithTab() throws Exception {
        JavaFxThread.run(() -> {
            Parent root = showMainWindow();
            Scene scene = root.getScene();

            scene.getFocusOwner().requestFocusTraversal(TraversalDirection.NEXT);
            assertEquals(root.lookup(".split-pane-divider"), scene.getFocusOwner());
            scene.getFocusOwner().requestFocusTraversal(TraversalDirection.NEXT);
            assertEquals(root.lookup(".split-pane-divider"), scene.getFocusOwner());
        });
    }

    @Test
    void unusedArrowKeysAreIgnored() throws Exception {
        JavaFxThread.run(() -> {
            Scene scene = showMainWindow().getScene();
            List<KeyEvent> unhandled = new ArrayList<>();
            scene.addEventHandler(KeyEvent.KEY_PRESSED, unhandled::add);

            TestKeys.press(scene.getFocusOwner(), KeyCode.RIGHT);

            assertEquals(List.of(), unhandled);
        });
    }

    @Test
    void closingTheMenuWorksWhenTheDividerIsGone() throws Exception {
        AtomicReference<Parent> window = new AtomicReference<>();
        JavaFxThread.run(() -> {
            Parent root = showMainWindow();
            window.set(root);
            root.lookup(".split-pane-divider").requestFocus();
            ((Button) root.lookup(".main-menu")).fire();
            TestKeys.pressWithControl(root.getScene().getFocusOwner(), KeyCode.DIGIT2);
        });
        JavaFxThread.waitUntil(() -> window.get().lookup(".split-pane-divider") == null);

        JavaFxThread.run(() -> {
            Scene scene = window.get().getScene();
            TestKeys.press(scene.getFocusOwner(), KeyCode.ESCAPE);
            assertEquals(window.get().lookup(".split-pane").getParent(), scene.getFocusOwner());
        });
    }

    @Test
    void arrowKeyWorksAgainAfterItsReleaseWasMissed() throws Exception {
        AtomicReference<Parent> window = new AtomicReference<>();
        JavaFxThread.run(() -> window.set(showMainWindow()));
        Parent root = window.get();
        Stage stage = JavaFxThread.show(root.getScene());

        double[] stopped = new double[1];
        JavaFxThread.run(() -> {
            root.lookup(".split-pane-divider").requestFocus();
            TestKeys.press(root.lookup(".split-pane-divider"), KeyCode.LEFT);
            ((Button) root.lookup(".main-menu")).fire();
            TestKeys.press(root.getScene().getFocusOwner(), KeyCode.ESCAPE);
            stopped[0] = dividerPosition(root);
            TestKeys.press(root.lookup(".split-pane-divider"), KeyCode.LEFT);
        });
        JavaFxThread.waitUntil(() -> dividerPosition(root) < stopped[0]);
        JavaFxThread.run(stage::close);
    }

    private static double dividerPosition(Parent root) {
        return ((SplitPane) root.lookup(".split-pane")).getDividerPositions()[0];
    }

    private static Parent showMainWindow() throws IOException {
        Parent root =
                FXMLLoader.load(
                        MainWindowTest.class.getResource("/fxml/main-window.fxml"),
                        ResourceBundle.getBundle("i18n.messages"));
        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets()
                .add(MainWindowTest.class.getResource("/css/app.css").toExternalForm());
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
