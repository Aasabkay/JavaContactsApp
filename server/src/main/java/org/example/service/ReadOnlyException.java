package org.example.service;

public class ReadOnlyException extends RuntimeException {

    public ReadOnlyException(String name) {
        super("Контакт «" + name + "» доступен только для чтения");
    }
}