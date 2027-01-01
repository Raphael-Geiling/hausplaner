package io.github.raphaelgeiling.hausstudio.desktop.window;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Starts JavaFX once for all tests and runs their steps on its thread. */
public final class JavaFxThread {

    static {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    private JavaFxThread() {}

    /** Runs the step and passes its failure on to the test. */
    public static void run(Step step) throws Exception {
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

    /** Lets the movement run and checks again and again, for five seconds at most. */
    static void waitUntil(BooleanSupplier condition) throws Exception {
        AtomicBoolean reached = new AtomicBoolean();
        for (int i = 0; i < 250 && !reached.get(); i++) {
            Thread.sleep(20);
            run(() -> reached.set(condition.getAsBoolean()));
        }
        assertTrue(reached.get());
    }

    /** Shows the scene outside of the screen and waits until its window has the focus. */
    static Stage show(Scene scene) throws Exception {
        AtomicReference<Stage> window = new AtomicReference<>();
        run(() -> {
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setX(-5000);
            stage.show();
            stage.requestFocus();
            window.set(stage);
        });
        waitUntil(() -> window.get().isFocused());
        return window.get();
    }

    public interface Step {
        void run() throws Exception;
    }
}
