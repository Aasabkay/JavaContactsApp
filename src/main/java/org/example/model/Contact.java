package org.example.model;

public class Contact{
    protected String name;
    protected String phone;
    protected String email;
    protected String organization;

    public Contact(String name, String phone, String email, String organization) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.organization = organization;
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
