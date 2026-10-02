package org.example.generator;

import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;

import java.util.Random;

public final class ContactGenerator {

    private static final String[] FIRST_NAMES = {
            "Анна", "Алексей", "Андрей", "Анастасия", "Борис", "Вера", "Виктор", "Дарья",
            "Дмитрий", "Екатерина", "Иван", "Ирина", "Мария", "Максим", "Михаил", "Ольга",
            "Павел", "Полина", "Сергей", "Татьяна"
    };
    private static final String[] SYLLABLES = {
            "ба", "ва", "ге", "да", "ки", "ко", "ла", "ле", "ми", "но",
            "ра", "ро", "са", "се", "та", "ту", "фе", "ха", "че", "ши"
    };
    private static final String[] ORGANIZATIONS = {"НГТУ", "ООО Вектор", "ООО СибСофт", "АО Альфа"};
    private static final String[] POSITIONS = {"Инженер", "Менеджер", "Аналитик", "Бухгалтер"};

    private static final int MIN_SURNAME_SYLLABLES = 3;
    private static final int MAX_SURNAME_SYLLABLES = 4;
    private static final int CORPORATE_PERCENT = 50;
    private static final int EMERGENCY_PERCENT = 10;

    private final Random random;

    public ContactGenerator(Random random) {
        this.random = random;
    }

    public Contact next() {
        String name = pick(FIRST_NAMES) + " " + surname();
        String phone = String.format("+7 9%02d %03d-%02d-%02d",
                random.nextInt(100), random.nextInt(1000), random.nextInt(100), random.nextInt(100));
        String email = "user" + random.nextInt(1_000_000) + "@mail.ru";
        String organization = pick(ORGANIZATIONS);

        int kind = random.nextInt(100);
        if (kind < CORPORATE_PERCENT) {
            return new CorporateContact(name, phone, email, organization,
                    pick(POSITIONS), String.valueOf(100 + random.nextInt(900)));
        }
        if (kind < CORPORATE_PERCENT + EMERGENCY_PERCENT) {
            return new EmergencyContact(name, phone, email, organization);
        }
        return new Contact(name, phone, email, organization);
    }

    private String surname() {
        int length = MIN_SURNAME_SYLLABLES + random.nextInt(MAX_SURNAME_SYLLABLES - MIN_SURNAME_SYLLABLES + 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(pick(SYLLABLES));
        }
        sb.setCharAt(0, Character.toUpperCase(sb.charAt(0)));
        return sb.toString();
    }

    private String pick(String[] values) {
        return values[random.nextInt(values.length)];
    }
}
