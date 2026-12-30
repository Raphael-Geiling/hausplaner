package io.github.raphaelgeiling.hausstudio.desktop.app;

import javafx.application.Application;

/**
 * Entry point. Kept separate from the JavaFX class so that JavaFX can be loaded from the class
 * path.
 */
public final class Launcher {

    private Launcher() {}

    public static void main(String[] args) {
        Application.launch(HausstudioApp.class, args);
    }
}
