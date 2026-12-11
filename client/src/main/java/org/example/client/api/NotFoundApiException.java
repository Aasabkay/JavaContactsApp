package org.example.client.api;

public class NotFoundApiException extends ApiException {

    public NotFoundApiException(String message) {
        super(message, 404, "NOT_FOUND");
    }
}