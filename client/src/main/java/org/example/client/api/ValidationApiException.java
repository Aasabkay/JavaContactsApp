package org.example.client.api;

public class ValidationApiException extends ApiException {

    public ValidationApiException(String message) {
        super(message, 400, "VALIDATION_ERROR");
    }
}