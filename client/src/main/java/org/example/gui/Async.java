package org.example.client.gui;

import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.Label;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class Async {

    private Async() {
    }

    /** Выполняет work в фоновом потоке, а onSuccess и onError вызывает в потоке JavaFX. */
    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> onError.accept(task.getException()));

        Thread thread = new Thread(task, "api-call");
        thread.setDaemon(true);
        thread.start();
    }

    /** То же, но блокирует экран на время запроса и сам показывает окно ошибки. */
    public static <T> void call(Node screen, Label status, Callable<T> work, Consumer<T> onSuccess) {
        setBusy(screen, status, true);
        run(work,
                result -> {
                    setBusy(screen, status, false);
                    onSuccess.accept(result);
                },
                error -> {
                    setBusy(screen, status, false);
                    ErrorDialogs.show(error);
                });
    }

    public static void callVoid(Node screen, Label status, Runnable work, Runnable onSuccess) {
        call(screen, status, () -> {
            work.run();
            return null;
        }, ignored -> onSuccess.run());
    }

    private static void setBusy(Node screen, Label status, boolean busy) {
        screen.setDisable(busy);
        status.setText(busy ? "Выполняется запрос..." : "");
    }
}