package org.example.service;

public class DuplicateException extends RuntimeException {

    public DuplicateException(String name) {
        super("Контакт «" + name + "» уже существует");
    }
}