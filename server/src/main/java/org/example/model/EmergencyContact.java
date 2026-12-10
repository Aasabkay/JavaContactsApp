package org.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class EmergencyContact extends Contact {

    private static final long serialVersionUID = 1L;

    @JsonCreator
    public EmergencyContact(@JsonProperty("name") String name,
                            @JsonProperty("phone") String phone,
                            @JsonProperty("email") String email,
                            @JsonProperty("organization") String organization) {
        super(name, phone, email, organization);
    }

    @Override
    public String getType() {
        return "Аварийный (только чтение)";
    }
}
