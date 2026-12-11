package org.example.client.api;

public class ConflictApiException extends ApiException {

    public ConflictApiException(String message) {
        super(message, 409, "DUPLICATE");
    }
}