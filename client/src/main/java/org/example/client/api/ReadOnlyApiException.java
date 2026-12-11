package org.example.client.api;

public class ReadOnlyApiException extends ApiException {

    public ReadOnlyApiException(String message) {
        super(message, 422, "READ_ONLY");
    }
}