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

    public static final String DEFAULT_NOTE = "";
    public static final long UNKNOWN_MODIFIED = 0L;

    protected String name;
    protected String phone;
    protected String email;
    protected String organization;

    protected String note = DEFAULT_NOTE;            // v2
    protected long modified = UNKNOWN_MODIFIED;      // v3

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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note == null ? DEFAULT_NOTE : note;
    }

    public long getModified() {
        return modified;
    }

    public void setModified(long modified) {
        this.modified = modified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Contact other = (Contact) o;
        return Objects.equals(name, other.name)
                && Objects.equals(phone, other.phone)
                && Objects.equals(email, other.email)
                && Objects.equals(organization, other.organization)
                && Objects.equals(note, other.note)
                && modified == other.modified;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, phone, email, organization, note, modified);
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
