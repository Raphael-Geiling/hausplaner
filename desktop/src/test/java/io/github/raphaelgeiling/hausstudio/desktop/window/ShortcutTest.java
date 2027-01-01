package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.input.KeyCombination;
import org.junit.jupiter.api.Test;

class ShortcutTest {

    @Test
    void noKeyCombinationIsUsedTwice() {
        Set<KeyCombination> used = new HashSet<>();
        for (Shortcut shortcut : Shortcut.values()) {
            for (KeyCombination combination : shortcut.combinations()) {
                assertTrue(used.add(combination), combination + " in " + shortcut);
            }
        }
    }
}
