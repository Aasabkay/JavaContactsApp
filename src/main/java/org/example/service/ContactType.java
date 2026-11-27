package org.example.service;

import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;

public enum ContactType {
    REGULAR("regular"),
    CORPORATE("corporate"),
    EMERGENCY("emergency");

    private final String value;

    ContactType(String value) {
        this.value = value;
    }

    /** Строка, которая используется в JSON и в параметрах запросов. */
    public String value() {
        return value;
    }

    public static ContactType of(Contact contact) {
        if (contact instanceof CorporateContact) {
            return CORPORATE;
        }
        if (contact instanceof EmergencyContact) {
            return EMERGENCY;
        }
        return REGULAR;
    }

    public static ContactType parse(String text) {
        for (ContactType type : values()) {
            if (type.value.equalsIgnoreCase(text)) {
                return type;
            }
        }
        throw new ValidationException("Неизвестный тип контакта: " + text
                + " (допустимо: regular, corporate, emergency)");
    }
}