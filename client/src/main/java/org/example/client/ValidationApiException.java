package org.example.client;

public class ValidationApiException extends ApiException {

    private final String[] errors;

    public ValidationApiException(String message, String[] errors) {
        super(message);
        this.errors = errors == null ? new String[0] : errors.clone();
    }

    public String[] getErrors() {
        return errors.clone();
    }
}
