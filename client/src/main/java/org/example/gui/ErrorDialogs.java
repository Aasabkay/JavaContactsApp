package org.example.client.gui;

import javafx.scene.control.Alert;
import org.example.client.api.ApiException;
import org.example.client.api.ConflictApiException;
import org.example.client.api.NotFoundApiException;
import org.example.client.api.ReadOnlyApiException;
import org.example.client.api.ServerUnavailableException;
import org.example.client.api.ValidationApiException;

import java.io.IOException;

public final class ErrorDialogs {

    private ErrorDialogs() {
    }

    public static void show(Throwable error) {
        String message = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();

        if (error instanceof ServerUnavailableException) {
            alert(Alert.AlertType.ERROR, "Сервер недоступен", "Не удалось связаться с сервером",
                    message + "\n\nПроверьте, что сервер запущен и адрес указан верно.");
        } else if (error instanceof NotFoundApiException) {
            alert(Alert.AlertType.WARNING, "Не найдено", null, message);
        } else if (error instanceof ConflictApiException) {
            alert(Alert.AlertType.WARNING, "Конфликт", null, message);
        } else if (error instanceof ReadOnlyApiException) {
            alert(Alert.AlertType.WARNING, "Только для чтения", null, message);
        } else if (error instanceof ValidationApiException) {
            alert(Alert.AlertType.WARNING, "Некорректные данные", null, message);
        } else if (error instanceof ApiException api) {
            alert(Alert.AlertType.ERROR, "Ошибка сервера", null,
                    "[" + api.getStatus() + " " + api.getCode() + "] " + message);
        } else if (error instanceof IOException) {
            alert(Alert.AlertType.ERROR, "Ошибка файла", null, message);
        } else {
            alert(Alert.AlertType.ERROR, "Непредвиденная ошибка", null,
                    error.getClass().getSimpleName() + ": " + message);
        }
    }

    private static void alert(Alert.AlertType type, String title, String header, String text) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(text);
        alert.showAndWait();
    }
}