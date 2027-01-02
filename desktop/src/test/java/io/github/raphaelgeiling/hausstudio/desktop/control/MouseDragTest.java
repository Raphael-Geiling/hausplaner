package io.github.raphaelgeiling.hausstudio.desktop.control;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import javafx.event.EventType;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

class MouseDragTest {

    @Test
    void everyStepStartsWhereTheLastOneEnded() {
        List<String> steps = new ArrayList<>();
        Pane view = new Pane();
        new MouseDrag(view, (button, right, down) -> steps.add(button + " " + right + " " + down));

        fire(view, MouseEvent.MOUSE_PRESSED, 100, 50);
        fire(view, MouseEvent.MOUSE_DRAGGED, 110, 50);
        fire(view, MouseEvent.MOUSE_DRAGGED, 130, 45);

        assertEquals(List.of("MIDDLE 10.0 0.0", "MIDDLE 20.0 -5.0"), steps);
    }

    private static void fire(Pane view, EventType<MouseEvent> type, double x, double y) {
        view.fireEvent(
                new MouseEvent(
                        type,
                        x,
                        y,
                        x,
                        y,
                        MouseButton.MIDDLE,
                        1,
                        false,
                        false,
                        false,
                        false,
                        false,
                        true,
                        false,
                        false,
                        false,
                        false,
                        null));
    }
}
