package org.example.service;

import org.example.io.CorruptedFileException;
import org.example.io.UnsupportedVersionException;
import org.example.migration.FormatVersions;
import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;
import org.example.structure.Tree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ContactServiceTest {

    private ContactService service;
    private Contact regular;
    private CorporateContact corporate;
    private EmergencyContact emergency;

    @BeforeEach
    void setUp() {
        service = new ContactService(new Tree());
        regular = new Contact("Иванов Иван", "111", "ivanov@mail.ru", "НГТУ");
        corporate = new CorporateContact("Петров Пётр", "222", "petrov@corp.ru", "НГТУ", "Директор", "1042");
        emergency = new EmergencyContact("Скорая помощь", "103", "", "Служба 03");
        service.create(regular);
        service.create(corporate);
        service.create(emergency);
    }

    // ---------- создание и чтение ----------

    @Test
    void create_sets_modified_time() {
        assertTrue(service.get("Иванов Иван").getModified() > 0);
    }

    @Test
    void create_rejects_duplicate_name_ignoring_case() {
        assertThrows(DuplicateException.class,
                () -> service.create(new Contact("ИВАНОВ ИВАН", "", "", "")));
    }

    @Test
    void create_rejects_empty_name() {
        assertThrows(ValidationException.class, () -> service.create(new Contact("  ", "", "", "")));
    }

    @Test
    void create_rejects_email_without_at_sign() {
        assertThrows(ValidationException.class, () -> service.create(new Contact("Сидоров", "", "bad", "")));
    }

    @Test
    void create_rejects_invalid_corporate_contact() {
        assertThrows(ValidationException.class,
                () -> service.create(new CorporateContact("Кузнецов", "", "", "", "", "12ab")));
    }

    @Test
    void failed_create_does_not_change_size() {
        assertThrows(ValidationException.class, () -> service.create(null));
        assertEquals(3, service.size());
    }

    @Test
    void get_finds_contact_ignoring_case() {
        assertSame(regular, service.get("иванов иван"));
    }

    @Test
    void get_throws_for_unknown_name() {
        assertThrows(NotFoundException.class, () -> service.get("Никто"));
    }

    // ---------- фильтры, поиск, подсчёт ----------

    @Test
    void find_all_without_filters_returns_everything() {
        assertEquals(3, service.findAll(null, null, null).size());
    }

    @Test
    void find_all_filters_by_type() {
        assertEquals(1, service.findAll("corporate", null, null).size());
    }

    @Test
    void find_all_filters_by_organization_ignoring_case() {
        assertEquals(2, service.findAll(null, " нгту ", null).size());
    }

    @Test
    void find_all_filters_by_part_of_name() {
        assertEquals(1, service.findAll(null, null, "ПЕТР").size());
    }

    @Test
    void find_all_combines_filters() {
        assertTrue(service.findAll("emergency", "нгту", null).isEmpty());
    }

    @Test
    void find_all_rejects_unknown_type() {
        assertThrows(ValidationException.class, () -> service.findAll("alien", null, null));
    }

    @Test
    void search_returns_contacts_with_prefix() {
        assertEquals(1, service.search("иван").size());
    }

    @Test
    void count_counts_contacts_in_subtree() {
        assertEquals(3, service.count(""));
        assertEquals(1, service.count("петров"));
    }

    // ---------- изменение ----------

    @Test
    void update_replaces_editable_contact() {
        CorporateContact changed = new CorporateContact("Петров Пётр", "999", "p@x.ru", "ООО", "Босс", "7");

        service.update("петров пётр", changed);

        assertSame(changed, service.get("Петров Пётр"));
        assertEquals(3, service.size());
    }

    @Test
    void update_sets_modified_time() {
        CorporateContact changed = new CorporateContact("Петров Пётр", "999", "p@x.ru", "ООО", "Босс", "7");

        service.update("Петров Пётр", changed);

        assertTrue(changed.getModified() > 0);
    }

    @Test
    void update_rejects_emergency_contact_as_read_only() {
        assertThrows(ReadOnlyException.class,
                () -> service.update("Скорая помощь", new EmergencyContact("Скорая помощь", "1", "", "")));
    }

    @Test
    void update_rejects_regular_contact_as_read_only() {
        assertThrows(ReadOnlyException.class,
                () -> service.update("Иванов Иван", new Contact("Иванов Иван", "", "", "")));
    }

    @Test
    void update_throws_for_unknown_name() {
        assertThrows(NotFoundException.class, () -> service.update("Никто", corporate));
    }

    @Test
    void update_rejects_invalid_data() {
        CorporateContact invalid = new CorporateContact("Петров Пётр", "", "", "", "", "");
        assertThrows(ValidationException.class, () -> service.update("Петров Пётр", invalid));
    }

    @Test
    void update_rejects_change_of_contact_type() {
        assertThrows(ValidationException.class,
                () -> service.update("Петров Пётр", new Contact("Петров Пётр", "", "", "")));
    }

    @Test
    void update_allows_rename() {
        service.update("Петров Пётр",
                new CorporateContact("Сидоров Сидор", "", "", "", "Зам", "1"));

        assertNotNull(service.get("Сидоров Сидор"));
        assertThrows(NotFoundException.class, () -> service.get("Петров Пётр"));
    }

    @Test
    void update_rejects_rename_to_existing_name() {
        assertThrows(DuplicateException.class, () -> service.update("Петров Пётр",
                new CorporateContact("Иванов Иван", "", "", "", "Зам", "1")));
    }

    @Test
    void delete_removes_contact() {
        service.delete("Иванов Иван");

        assertEquals(2, service.size());
        assertThrows(NotFoundException.class, () -> service.get("Иванов Иван"));
    }

    @Test
    void delete_throws_for_unknown_name() {
        assertThrows(NotFoundException.class, () -> service.delete("Никто"));
    }

    @Test
    void replace_all_drops_previous_contacts() {
        service.replaceAll(new Contact[]{new Contact("Новый", "", "", "")});

        assertEquals(1, service.size());
        assertThrows(NotFoundException.class, () -> service.get("Иванов Иван"));
    }

    @Test
    void add_all_keeps_previous_contacts() {
        service.addAll(new Contact[]{new Contact("Новый", "", "", "")});

        assertEquals(4, service.size());
    }

    @Test
    void clear_empties_service() {
        service.clear();

        assertEquals(0, service.size());
    }

    // ---------- уведомления ----------

    @Test
    void listener_is_called_after_each_change() {
        AtomicInteger calls = new AtomicInteger();
        service.addChangeListener(calls::incrementAndGet);

        service.create(new Contact("Новый", "", "", ""));
        service.delete("Новый");
        service.replaceAll(new Contact[0]);
        service.addAll(new Contact[0]);
        service.clear();

        assertEquals(5, calls.get());
    }

    @Test
    void failed_operation_does_not_notify_listener() {
        AtomicInteger calls = new AtomicInteger();
        service.addChangeListener(calls::incrementAndGet);

        assertThrows(NotFoundException.class, () -> service.delete("Никто"));

        assertEquals(0, calls.get());
    }

    @Test
    void removed_listener_is_not_called() {
        AtomicInteger calls = new AtomicInteger();
        Runnable listener = calls::incrementAndGet;
        service.addChangeListener(listener);
        service.removeChangeListener(listener);

        service.clear();

        assertEquals(0, calls.get());
    }

    // ---------- экспорт и импорт ----------

    @ParameterizedTest
    @ValueSource(strings = {"json", "bin"})
    void exported_file_can_be_imported_back(String format) throws IOException {
        byte[] file = service.export(format);
        ContactService other = new ContactService(new Tree());

        ImportResult result = other.importData("backup." + format, file);

        assertEquals(3, result.loaded());
        assertEquals(FormatVersions.CURRENT, result.fileVersion());
        assertEquals(regular, other.get("Иванов Иван"));
        assertEquals(corporate, other.get("Петров Пётр"));
    }

    @Test
    void export_rejects_unknown_format() {
        assertThrows(ValidationException.class, () -> service.export("xml"));
    }

    @Test
    void import_rejects_empty_content() {
        assertThrows(ValidationException.class, () -> service.importData("a.json", new byte[0]));
    }

    @Test
    void import_rejects_unsupported_extension() {
        assertThrows(ValidationException.class, () -> service.importData("a.txt", new byte[]{1}));
    }

    @ParameterizedTest
    @ValueSource(strings = {"json", "bin"})
    void import_of_garbage_throws_corrupted_file_and_keeps_data(String format) {
        byte[] garbage = "это не справочник".getBytes(StandardCharsets.UTF_8);

        assertThrows(CorruptedFileException.class, () -> service.importData("bad." + format, garbage));

        assertEquals(3, service.size());
    }

    @Test
    void import_of_future_version_is_rejected_and_keeps_data() {
        byte[] file = "{\"schema_version\": 99, \"contacts\": []}".getBytes(StandardCharsets.UTF_8);

        assertThrows(UnsupportedVersionException.class, () -> service.importData("future.json", file));

        assertEquals(3, service.size());
    }

    @Test
    void import_of_old_json_without_version_is_migrated() throws IOException {
        String json = "{\"contacts\": [{\"kind\": \"regular\", \"name\": \"Старый\", "
                + "\"phone\": \"1\", \"email\": \"a@b.c\", \"organization\": \"X\"}]}";

        ImportResult result = service.importData("old.json", json.getBytes(StandardCharsets.UTF_8));

        assertEquals(FormatVersions.V1, result.fileVersion());
        assertEquals(Contact.DEFAULT_NOTE, service.get("Старый").getNote());
    }
}