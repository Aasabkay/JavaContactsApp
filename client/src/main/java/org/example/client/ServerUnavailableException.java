package org.example.client;

public class ServerUnavailableException extends ApiException {

    public ServerUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
