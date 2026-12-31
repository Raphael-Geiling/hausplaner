package io.github.raphaelgeiling.hausstudio.desktop.window;

import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/** Sends key events to a node without touching the real keyboard. */
final class TestKeys {

    private TestKeys() {}

    static void press(Node node, KeyCode key) {
        fire(node, KeyEvent.KEY_PRESSED, key, false);
    }

    static void pressWithControl(Node node, KeyCode key) {
        fire(node, KeyEvent.KEY_PRESSED, key, true);
    }

    static void release(Node node, KeyCode key) {
        fire(node, KeyEvent.KEY_RELEASED, key, false);
    }

    private static void fire(Node node, EventType<KeyEvent> type, KeyCode key, boolean control) {
        node.fireEvent(new KeyEvent(type, "", "", key, false, control, false, false));
    }
}
