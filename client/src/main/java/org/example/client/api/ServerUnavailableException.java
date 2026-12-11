package org.example.client.api;

/** Сервер не ответил: отказ в соединении, таймаут, обрыв связи. */
public class ServerUnavailableException extends ApiException {

    public ServerUnavailableException(String message, Throwable cause) {
        super(message, 0, "UNAVAILABLE", cause);
    }
}