package org.example.structure;

import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;

final class TestData {

    private TestData() {
    }

    static Contact[] sample() {
        return new Contact[]{
                new Contact("Иванов Иван", "+7 900 111-22-33", "ivanov@mail.ru", "ООО Ромашка"),
                new EmergencyContact("Скорая помощь", "103", "ambulance@example.ru", "Служба 03"),
                new CorporateContact("Петров Пётр", "+7 900 444-55-66", "petrov@corp.ru",
                        "ООО Ромашка", "Директор", "1042")
        };
    }
    static Contact[] sampleV3() {
        Contact[] contacts = sample();
        contacts[0].setNote("Звонить после 18:00");
        contacts[0].setModified(1_700_000_000_000L);
        contacts[2].setNote("Подписывает договоры");
        contacts[2].setModified(1_710_000_000_000L);
        return contacts;
    }
}