package org.example.client;

public class ReadOnlyApiException extends ApiException {

    public ReadOnlyApiException(String message) {
        super(message);
    }
}
