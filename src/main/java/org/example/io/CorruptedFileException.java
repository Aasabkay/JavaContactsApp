package org.example.io;

import java.io.IOException;

public class CorruptedFileException extends IOException {
    public CorruptedFileException(String message) {
        super(message);
    }

    public CorruptedFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
