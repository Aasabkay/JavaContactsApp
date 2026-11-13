package org.example.structure;

import org.example.io.BinaryContactSerializer;
import org.example.io.CorruptedFileException;
import org.example.io.JsonContactSerializer;
import org.example.io.Serializer;
import org.example.io.UnsupportedVersionException;
import org.example.migration.FormatVersions;
import org.example.model.Contact;
import org.example.model.ContactBookData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class VersionedFilesTest {

    static Stream<Serializer<ContactBookData>> serializers() {
        return Stream.of(new JsonContactSerializer(), new BinaryContactSerializer());
    }

    static Stream<Arguments> oldFiles() {
        return Stream.of(
                Arguments.of(new JsonContactSerializer(), "/contacts-sample.json"),
                Arguments.of(new BinaryContactSerializer(), "/contacts-sample.bin"));
    }

    @ParameterizedTest
    @MethodSource("serializers")
    void save_as_current_version_keeps_all_fields(Serializer<ContactBookData> serializer, @TempDir Path dir)
            throws IOException {
        Path file = dir.resolve("current." + serializer.format());

        serializer.save(new ContactBookData(TestData.sampleV3()), file, FormatVersions.CURRENT);

        ContactBookData loaded = serializer.load(file);
        assertArrayEquals(TestData.sampleV3(), loaded.getContacts());
        assertFalse(loaded.wasMigrated());
    }

    @ParameterizedTest
    @MethodSource("serializers")
    void save_as_v2_keeps_note_and_drops_modified(Serializer<ContactBookData> serializer, @TempDir Path dir)
            throws IOException {
        Path file = dir.resolve("v2." + serializer.format());

        serializer.save(new ContactBookData(TestData.sampleV3()), file, FormatVersions.V2);

        ContactBookData loaded = serializer.load(file);
        assertEquals(FormatVersions.V2, loaded.loadedFromVersion());
        assertEquals("Звонить после 18:00", loaded.getContacts()[0].getNote());
        assertEquals(Contact.UNKNOWN_MODIFIED, loaded.getContacts()[0].getModified());
    }

    @ParameterizedTest
    @MethodSource("serializers")
    void save_as_v1_drops_note_and_modified(Serializer<ContactBookData> serializer, @TempDir Path dir)
            throws IOException {
        Path file = dir.resolve("v1." + serializer.format());

        serializer.save(new ContactBookData(TestData.sampleV3()), file, FormatVersions.V1);

        ContactBookData loaded = serializer.load(file);
        assertEquals(FormatVersions.V1, loaded.loadedFromVersion());
        assertEquals(Contact.DEFAULT_NOTE, loaded.getContacts()[0].getNote());
        assertEquals(Contact.UNKNOWN_MODIFIED, loaded.getContacts()[0].getModified());
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("oldFiles")
    void old_file_keeps_all_records_and_gets_defaults(Serializer<ContactBookData> serializer, String fixture)
            throws IOException {
        ContactBookData data = serializer.load(TestFiles.resource(fixture));

        assertEquals(FormatVersions.V1, data.loadedFromVersion());
        assertTrue(data.wasMigrated());
        assertArrayEquals(TestData.sample(), data.getContacts());
    }

    @Test
    void json_from_future_version_is_rejected(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("future.json");
        Files.writeString(file, "{\"schema_version\": 99, \"contacts\": []}");

        UnsupportedVersionException error = assertThrows(UnsupportedVersionException.class,
                () -> new JsonContactSerializer().load(file));
        assertEquals(99, error.getVersion());
    }

    @Test
    void json_with_wrong_structure_throws_corrupted_file(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("wrong.json");
        Files.writeString(file, "{\"schema_version\": 3, \"contacts\": \"не массив\"}");

        assertThrows(CorruptedFileException.class, () -> new JsonContactSerializer().load(file));
    }

    @Test
    void save_to_unknown_version_is_rejected(@TempDir Path dir) {
        Path file = dir.resolve("bad." + "json");

        assertThrows(IllegalArgumentException.class,
                () -> new JsonContactSerializer().save(new ContactBookData(TestData.sample()), file, 42));
    }
}