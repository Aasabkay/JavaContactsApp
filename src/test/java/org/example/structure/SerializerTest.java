package org.example.structure;


import org.example.io.BinaryContactSerializer;
import org.example.io.JsonContactSerializer;
import org.example.io.Serializer;
import org.example.io.Serializers;
import org.example.model.Contact;
import org.example.model.ContactBookData;
import org.example.model.CorporateContact;
import org.example.model.Editable;
import org.example.model.EmergencyContact;
import org.example.structure.Tree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SerializerTest {

    static Stream<Arguments> formats() {
        return Stream.of(
                Arguments.of(new JsonContactSerializer(), "/contacts-sample.json"),
                Arguments.of(new BinaryContactSerializer(), "/contacts-sample.bin"));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void loaded_file_equals_expected_contacts(Serializer<ContactBookData> serializer, String fixture)
            throws IOException {
        ContactBookData data = serializer.load(TestFiles.resource(fixture));

        assertArrayEquals(TestData.sample(), data.getContacts());
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void emergency_contact_stays_read_only_after_load(Serializer<ContactBookData> serializer, String fixture)
            throws IOException {
        Contact loaded = serializer.load(TestFiles.resource(fixture)).getContacts()[1];

        assertInstanceOf(EmergencyContact.class, loaded);
        assertFalse(loaded instanceof Editable);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void corporate_contact_keeps_position_and_corp_phone(Serializer<ContactBookData> serializer, String fixture)
            throws IOException {
        Contact loaded = serializer.load(TestFiles.resource(fixture)).getContacts()[2];

        CorporateContact corporate = assertInstanceOf(CorporateContact.class, loaded);
        assertEquals("Директор", corporate.getPosition());
        assertEquals("1042", corporate.getCorp_phone());
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void save_then_load_returns_same_contacts(Serializer<ContactBookData> serializer, String fixture,
                                              @TempDir Path dir) throws IOException {
        ContactBookData original = serializer.load(TestFiles.resource(fixture));
        Path file = dir.resolve("out." + serializer.format());

        serializer.save(original, file);

        assertArrayEquals(original.getContacts(), serializer.load(file).getContacts());
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void tree_survives_export_and_import(Serializer<ContactBookData> serializer, String fixture,
                                         @TempDir Path dir) throws IOException {
        Tree source = new Tree();
        serializer.load(TestFiles.resource(fixture)).fillBook(source);
        Path file = dir.resolve("tree." + serializer.format());

        serializer.save(ContactBookData.fromBook(source), file);
        Tree target = new Tree();
        serializer.load(file).fillBook(target);

        assertEquals(source.size(), target.size());
        assertArrayEquals(source.autocomplete(""), target.autocomplete(""));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void load_throws_on_garbage_file(Serializer<ContactBookData> serializer, String fixture,
                                     @TempDir Path dir) throws IOException {
        Path file = dir.resolve("broken." + serializer.format());
        Files.writeString(file, "это не справочник");

        assertThrows(IOException.class, () -> serializer.load(file));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void load_throws_on_empty_file(Serializer<ContactBookData> serializer, String fixture,
                                   @TempDir Path dir) throws IOException {
        Path file = dir.resolve("empty." + serializer.format());
        Files.write(file, new byte[0]);

        assertThrows(IOException.class, () -> serializer.load(file));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("formats")
    void load_throws_on_missing_file(Serializer<ContactBookData> serializer, String fixture,
                                     @TempDir Path dir) {
        Path file = dir.resolve("nope." + serializer.format());

        assertThrows(IOException.class, () -> serializer.load(file));
    }

    @Test
    void binary_load_wraps_foreign_object_into_io_exception(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("foreign.bin");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("строка вместо справочника");
        }

        assertThrows(IOException.class, () -> new BinaryContactSerializer().load(file));
    }

    @Test
    void forFile_picks_serializer_by_extension() throws IOException {
        assertEquals("json", Serializers.forFile(Path.of("data.JSON")).format());
        assertEquals("bin", Serializers.forFile(Path.of("dir", "data.bin")).format());
    }

    @Test
    void forFile_rejects_unknown_extension() {
        assertThrows(IOException.class, () -> Serializers.forFile(Path.of("contacts.xml")));
    }
}