package org.example.client.api;

public final class ContactTypes {

    public static final String REGULAR = "regular";
    public static final String CORPORATE = "corporate";
    public static final String EMERGENCY = "emergency";

    private ContactTypes() {
    }

    /** Редактировать можно только корпоративные контакты (как на сервере). */
    public static boolean isEditable(ContactDto contact) {
        return contact != null && CORPORATE.equals(contact.type());
    }

    /** Подпись для таблицы. */
    public static String label(String type) {
        if (CORPORATE.equals(type)) {
            return "Корпоративный";
        }
        if (EMERGENCY.equals(type)) {
            return "Аварийный (только чтение)";
        }
        if (REGULAR.equals(type)) {
            return "Обычный";
        }
        return type == null ? "" : type;
    }
}