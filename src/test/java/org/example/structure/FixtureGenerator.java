package org.example.structure;

import org.example.io.BinaryContactSerializer;
import org.example.io.JsonContactSerializer;
import org.example.model.ContactBookData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FixtureGenerator {

    public static void main(String[] args) throws IOException {
        Path dir = Path.of("src", "test", "resources");
        Files.createDirectories(dir);

        ContactBookData data = new ContactBookData(TestData.sample());
        new JsonContactSerializer().save(data, dir.resolve("contacts-sample.json"));
        new BinaryContactSerializer().save(data, dir.resolve("contacts-sample.bin"));

        System.out.println("Фикстуры записаны в " + dir.toAbsolutePath());
    }
}