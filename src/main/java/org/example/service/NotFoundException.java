package org.example.service;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String name) {
        super("Контакт «" + name + "» не найден");
    }
}