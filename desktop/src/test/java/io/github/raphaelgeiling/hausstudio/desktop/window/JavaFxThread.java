package io.github.raphaelgeiling.hausstudio.desktop.window;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;

/** Starts JavaFX once for all tests and runs their steps on its thread. */
final class JavaFxThread {

    static {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    private JavaFxThread() {}

    /** Runs the step and passes its failure on to the test. */
    static void run(Step step) throws Exception {
        CompletableFuture<Void> done = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                step.run();
                done.complete(null);
            } catch (Throwable failure) {
                done.completeExceptionally(failure);
            }
        });
        done.get(10, TimeUnit.SECONDS);
    }

    interface Step {
        void run() throws Exception;
    }
}
