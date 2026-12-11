package org.example.client.api;

/** Любая ошибка при обращении к серверу. Сетевые ошибки и ответы с ошибкой различаются подклассами. */
public class ApiException extends RuntimeException {

    private final int status;
    private final String code;

    public ApiException(String message, int status, String code, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.code = code;
    }

    public ApiException(String message, int status, String code) {
        this(message, status, code, null);
    }

    /** HTTP-статус ответа; 0, если ответа не было. */
    public int getStatus() {
        return status;
    }

    /** Поле code из ответа сервера (NOT_FOUND, DUPLICATE, ...) или UNAVAILABLE. */
    public String getCode() {
        return code;
    }
}