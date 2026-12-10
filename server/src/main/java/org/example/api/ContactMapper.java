package org.example.api;

import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;
import org.example.service.ContactType;
import org.example.service.ValidationException;

import java.util.Locale;

public final class ContactMapper {

    private ContactMapper() {
    }

    public static ContactDto toDto(Contact contact) {
        String position = null;
        String corpPhone = null;
        if (contact instanceof CorporateContact corporate) {
            position = corporate.getPosition();
            corpPhone = corporate.getCorp_phone();
        }
        return new ContactDto(
                ContactType.of(contact).value(),
                contact.getName(),
                contact.getPhone(),
                contact.getEmail(),
                contact.getOrganization(),
                position,
                corpPhone,
                contact.getNote(),
                contact.getModified());
    }

    public static Contact toContact(ContactDto dto) {
        ContactType type = ContactType.parse(dto.type() == null ? "" : dto.type().trim());

        Contact contact = switch (type) {
            case REGULAR -> new Contact(dto.name(), dto.phone(), dto.email(), dto.organization());
            case CORPORATE -> new CorporateContact(dto.name(), dto.phone(), dto.email(),
                    dto.organization(), dto.position(), dto.corpPhone());
            case EMERGENCY -> new EmergencyContact(dto.name(), dto.phone(), dto.email(), dto.organization());
        };
        contact.setNote(dto.note());
        return contact;
    }
}