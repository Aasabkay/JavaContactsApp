package org.example.structure;

import org.example.io.BinaryContactSerializer;
import org.example.io.JsonContactSerializer;
import org.example.migration.FormatVersions;
import org.example.model.ContactBookData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FixtureGenerator {

    public static void main(String[] args) throws IOException {
        Path dir = Path.of("src", "test", "resources");
        Files.createDirectories(dir);

        write(dir, "contacts-sample", new ContactBookData(TestData.sample()), FormatVersions.CURRENT);

        ContactBookData full = new ContactBookData(TestData.sampleV3());
        for (int version = FormatVersions.MIN; version <= FormatVersions.CURRENT; version++) {
            write(dir, "contacts-v" + version, full, version);
        }

        System.out.println("Фикстуры вэ " + dir.toAbsolutePath());
    }

    private static void write(Path dir, String name, ContactBookData data, int version) throws IOException {
        new JsonContactSerializer().save(data, dir.resolve(name + ".json"), version);
        new BinaryContactSerializer().save(data, dir.resolve(name + ".bin"), version);
    }
}