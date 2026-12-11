package org.example.gui;

import javafx.application.Platform;
import javafx.scene.Node;
import org.example.service.ContactService;

import java.util.concurrent.atomic.AtomicBoolean;

public final class AutoRefresh {

    private AutoRefresh() {
    }

    public static void bind(Node screenNode, ContactService service, Runnable refresh) {
        AtomicBoolean scheduled = new AtomicBoolean(false);

        Runnable listener = () -> {
            // много изменений подряд превращаем в одно обновление
            if (scheduled.compareAndSet(false, true)) {
                Platform.runLater(() -> {
                    scheduled.set(false);
                    refresh.run();
                });
            }
        };
        service.addChangeListener(listener);

        screenNode.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                service.removeChangeListener(listener);
            }
        });
    }
}