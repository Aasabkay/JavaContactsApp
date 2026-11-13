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

        ContactBookData data = new ContactBookData(TestData.sampleV3());
        JsonContactSerializer json = new JsonContactSerializer();
        json.save(data, dir.resolve("contacts-v1.json"), 1);
        json.save(data, dir.resolve("contacts-v2.json"), 2);
        json.save(data, dir.resolve("contacts-v3.json"), 3);
        new BinaryContactSerializer().save(data, dir.resolve("contacts-v3.bin"), 3);

        System.out.println("Фикстуры записаны в " + dir.toAbsolutePath());
    }

    private static void write(Path dir, String name, ContactBookData data, int version) throws IOException {
        new JsonContactSerializer().save(data, dir.resolve(name + ".json"), version);
        new BinaryContactSerializer().save(data, dir.resolve(name + ".bin"), version);
    }
}