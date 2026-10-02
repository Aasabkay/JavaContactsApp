package org.example.model;
import java.util.List;
import java.util.ArrayList;

public class CorporateContact extends Contact implements Editable {

    private String position;
    private String corp_phone;

    public CorporateContact(String name, String phone, String email, String organization, String position, String corp_phone) {
        super(name, phone, email, organization);

        this.position = position;
        this.corp_phone = corp_phone;
    }

    public String getPosition() {
        return position;
    }

    public String getCorp_phone() {
        return corp_phone;
    }

    @Override
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (name == null || name.isBlank()) {
            errors.add("Имя не может быть пустым");
        }
        if (position == null || position.isBlank()) {
            errors.add("Должность не может быть пустой");
        }
        if (corp_phone != null && !corp_phone.chars().allMatch(Character::isDigit)) {
            errors.add("Внутренний номер должен содержать только цифры");
        }
        return errors;
    }
    @Override
    public String getCorpPhone() {
        return corp_phone;
    }
    @Override
    public String getType() {
        return "Корпоративный";
    }
    @Override
    public String extraInfo() {
        return String.format("position: %s,\ncorp_phone: %s\n", position, corp_phone);
    }
}
