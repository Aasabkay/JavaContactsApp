package org.example.model;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;

public class CorporateContact extends Contact implements Editable {

    private static final long serialVersionUID = 1L;
    private String position;
    private String corp_phone;

    @JsonCreator
    public CorporateContact(@JsonProperty("name") String name,
                            @JsonProperty("phone") String phone,
                            @JsonProperty("email") String email,
                            @JsonProperty("organization") String organization,
                            @JsonProperty("position") String position,
                            @JsonProperty("corp_phone") String corp_phone) {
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
    public String getCorpPhone() {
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
    public String getType() {
        return "Корпоративный";
    }
    @Override
    public String extraInfo() {
        return String.format("position: %s,\ncorp_phone: %s\n", position, corp_phone);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        CorporateContact other = (CorporateContact) o;
        return Objects.equals(position, other.position) && Objects.equals(corp_phone, other.corp_phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), position, corp_phone);
    }
}
