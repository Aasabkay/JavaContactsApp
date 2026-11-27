package org.example.structure;

import org.example.api.ContactDto;
import org.example.api.ContactMapper;
import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;
import org.example.service.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContactMapperTest {

    @Test
    void corporate_contact_survives_round_trip() {
        Contact original = new CorporateContact("Петров Пётр", "+7 900", "p@corp.ru", "ООО Ромашка",
                "Директор", "1042");

        Contact back = ContactMapper.toContact(ContactMapper.toDto(original));

        assertEquals(original, back);
    }

    @Test
    void dto_type_matches_contact_class() {
        assertEquals("regular", ContactMapper.toDto(new Contact("А", "1", "a@b.c", "X")).type());
        assertEquals("emergency", ContactMapper.toDto(new EmergencyContact("Б", "103", "b@b.c", "Y")).type());
    }

    @Test
    void unknown_type_is_rejected() {
        ContactDto dto = new ContactDto("vip", "Анна", "1", "a@b.c", "X", null, null, null, 0);

        assertThrows(ValidationException.class, () -> ContactMapper.toContact(dto));
    }
}