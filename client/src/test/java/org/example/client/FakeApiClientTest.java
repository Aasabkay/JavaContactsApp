package org.example.client.fake;

import org.example.client.api.ApiException;
import org.example.client.api.ConflictApiException;
import org.example.client.api.ContactDto;
import org.example.client.api.ContactTypes;
import org.example.client.api.ImportResultDto;
import org.example.client.api.NotFoundApiException;
import org.example.client.api.ReadOnlyApiException;
import org.example.client.api.ServerUnavailableException;
import org.example.client.api.ValidationApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FakeApiClientTest {

    private FakeApiClient client;

    @BeforeEach
    void setUp() {
        client = FakeApiClient.withSampleData(0);
    }

    private static ContactDto corporate(String name, String position, String corpPhone) {
        return new ContactDto(ContactTypes.CORPORATE, name, "1", "a@b.c", "НГТУ", position, corpPhone, "", 0);
    }

    @Test
    void find_all_without_filters_returns_everything() {
        assertEquals(5, client.findAll(null, null, null).size());
    }

    @Test
    void find_all_filters_by_type() {
        assertEquals(2, client.findAll("corporate", null, null).size());
    }

    @Test
    void find_all_filters_by_organization_ignoring_case() {
        assertEquals(2, client.findAll(null, " нгту ", null).size());
    }

    @Test
    void find_all_filters_by_part_of_name() {
        assertEquals(2, client.findAll(null, null, "ИВАН").size());
    }

    @Test
    void find_all_rejects_unknown_type() {
        assertThrows(ValidationApiException.class, () -> client.findAll("alien", null, null));
    }

    @Test
    void find_by_name_ignores_case() {
        assertTrue(client.findByName("ПЕТРОВ пётр").isPresent());
    }

    @Test
    void find_by_name_returns_empty_for_unknown_name() {
        assertTrue(client.findByName("Никто").isEmpty());
    }

    @Test
    void create_sets_modified_time() {
        assertTrue(client.create(corporate("Новый Н", "Инженер", "12")).modified() > 0);
    }

    @Test
    void create_rejects_duplicate_name() {
        assertThrows(ConflictApiException.class, () -> client.create(corporate("петров пётр", "Инженер", "1")));
    }

    @Test
    void create_rejects_corporate_contact_without_position() {
        assertThrows(ValidationApiException.class, () -> client.create(corporate("Новый Н", "", "1")));
    }

    @Test
    void update_replaces_corporate_contact() {
        ContactDto updated = client.update("Петров Пётр", corporate("Петров Пётр", "Босс", "7"));

        assertEquals("Босс", updated.position());
        assertEquals("Босс", client.findByName("Петров Пётр").orElseThrow().position());
    }

    @Test
    void update_rejects_emergency_contact_as_read_only() {
        assertThrows(ReadOnlyApiException.class,
                () -> client.update("Скорая помощь", corporate("Скорая помощь", "x", "1")));
    }

    @Test
    void update_rejects_rename() {
        assertThrows(ValidationApiException.class,
                () -> client.update("Петров Пётр", corporate("Другой Человек", "x", "1")));
    }

    @Test
    void update_throws_for_unknown_name() {
        assertThrows(NotFoundApiException.class, () -> client.update("Никто", corporate("Никто", "x", "1")));
    }

    @Test
    void delete_removes_contact() {
        client.delete("Иванов Иван");

        assertTrue(client.findByName("Иванов Иван").isEmpty());
        assertEquals(4, client.count(""));
    }

    @Test
    void delete_throws_for_unknown_name() {
        assertThrows(NotFoundApiException.class, () -> client.delete("Никто"));
    }

    @Test
    void search_returns_contacts_with_prefix() {
        assertEquals(2, client.search("иван").size());
    }

    @Test
    void count_counts_contacts_with_prefix() {
        assertEquals(1, client.count("петров"));
    }

    @Test
    void export_then_import_restores_contacts() {
        byte[] file = client.export("json");
        FakeApiClient other = new FakeApiClient(0);

        ImportResultDto result = other.importFile("backup.json", file);

        assertEquals(5, result.loaded());
        assertEquals(5, other.count(""));
    }

    @Test
    void import_of_garbage_fails_with_corrupted_file_code() {
        ApiException error = assertThrows(ApiException.class,
                () -> client.importFile("bad.json", new byte[]{1, 2, 3, 4, 5}));

        assertEquals("CORRUPTED_FILE", error.getCode());
    }

    @Test
    void unavailable_server_throws_server_unavailable_exception() {
        client.setUnavailable(true);

        assertThrows(ServerUnavailableException.class, () -> client.findAll(null, null, null));
    }
}