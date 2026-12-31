package io.github.raphaelgeiling.hausstudio.desktop.window;

import java.util.List;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

/** All keyboard shortcuts of the program. */
enum Shortcut {
    PLAN_VIEW(control(KeyCode.DIGIT2), control(KeyCode.NUMPAD2)),
    MODEL_VIEW(control(KeyCode.DIGIT3), control(KeyCode.NUMPAD3)),
    SPLIT_VIEW(control(KeyCode.G));

    private final List<KeyCombination> combinations;

    Shortcut(KeyCombination... combinations) {
        this.combinations = List.of(combinations);
    }

    List<KeyCombination> combinations() {
        return combinations;
    }

    /** Runs the action whenever one of the key combinations is pressed. */
    void connect(Scene scene, Runnable action) {
        for (KeyCombination combination : combinations) {
            scene.getAccelerators().put(combination, action);
        }
    }

    private static KeyCombination control(KeyCode key) {
        return new KeyCodeCombination(key, KeyCombination.CONTROL_DOWN);
    }
}
