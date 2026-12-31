package io.github.raphaelgeiling.hausstudio.desktop.control;

import javafx.application.Platform;
import javafx.util.Duration;

/** Respects the Windows setting that turns animations off. */
public final class Motion {

    private Motion() {}

    public static boolean isReduced() {
        return Platform.getPreferences().isReducedMotion();
    }

    public static Duration millis(double normal) {
        return isReduced() ? Duration.ONE : Duration.millis(normal);
    }
}
