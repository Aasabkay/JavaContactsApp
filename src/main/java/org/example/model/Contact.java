package org.example.model;

import java.io.Serializable;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
        @JsonSubTypes.Type(value = Contact.class, name = "regular"),
        @JsonSubTypes.Type(value = CorporateContact.class, name = "corporate"),
        @JsonSubTypes.Type(value = EmergencyContact.class, name = "emergency")
})

public class Contact implements Serializable{
    private static final long serialVersionUID = 1L;
    protected String name;
    protected String phone;
    protected String email;
    protected String organization;

    @JsonCreator
    public Contact(@JsonProperty("name") String name,
                   @JsonProperty("phone") String phone,
                   @JsonProperty("email") String email,
                   @JsonProperty("organization") String organization) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.organization = organization;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Contact other = (Contact) o;
        return Objects.equals(name, other.name)
                && Objects.equals(phone, other.phone)
                && Objects.equals(email, other.email)
                && Objects.equals(organization, other.organization);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, phone, email, organization);
    }

    public String getName(){
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getOrganization() {
        return organization;
    }
    public String getType() {
        return "Обычный";
    }

    public String getPosition() {
        return "";
    }

    public String getCorpPhone() {
        return "";
    }
    @Override
    public String toString() {
        return String.format("%s\n{name: %s,\nphone: %s,\nemail: %s,\norganization: %s,\n%s}",
                typeName(), name, phone, email, organization, extraInfo());
    }

    public String typeName() {
        return "Contact type";
    }
    public String extraInfo() {
        return "";
    }
}
