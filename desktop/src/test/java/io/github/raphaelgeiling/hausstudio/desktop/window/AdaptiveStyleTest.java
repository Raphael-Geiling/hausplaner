package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AdaptiveStyleTest {

    @Test
    void windowIsCompactBelowEitherLimit() {
        assertFalse(AdaptiveStyle.isCompact(1100, 840));
        assertTrue(AdaptiveStyle.isCompact(1099, 840));
        assertTrue(AdaptiveStyle.isCompact(1100, 839));
    }

    @Test
    void windowIsNarrowBelowTheLimit() {
        assertFalse(AdaptiveStyle.isNarrow(760));
        assertTrue(AdaptiveStyle.isNarrow(759));
    }

    @Test
    void onlyScalesBetweenWholeNumbersAreFractional() {
        assertFalse(AdaptiveStyle.isFractional(1));
        assertFalse(AdaptiveStyle.isFractional(2));
        assertTrue(AdaptiveStyle.isFractional(1.25));
        assertTrue(AdaptiveStyle.isFractional(1.5));
    }
}
