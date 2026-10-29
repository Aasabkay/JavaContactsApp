package org.example.io;

import org.example.model.ContactBookData;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Files;


public final class BinaryContactSerializer implements Serializer<ContactBookData> {

    @Override
    public String format() {
        return "bin";
    }

    @Override
    public void save(ContactBookData data, Path file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeObject(data);
        }
    }

    @Override
    public ContactBookData load(Path file) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            return (ContactBookData) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Файл не содержит данных справочника: " + e.getMessage(), e);
        }
    }
}
