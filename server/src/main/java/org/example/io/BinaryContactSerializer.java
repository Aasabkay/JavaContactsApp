package org.example.io;

import org.example.migration.FormatVersions;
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
    public void save(ContactBookData data, Path file, int targetVersion) throws IOException {
        if (!FormatVersions.isSupported(targetVersion)) {
            throw new IllegalArgumentException("Неизвестная версия формата: " + targetVersion);
        }
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeObject(data.forVersion(targetVersion));
        }
    }

    @Override
    public ContactBookData load(Path file) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file))))
        {
            return (ContactBookData) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new CorruptedFileException("Файл не содержит данных справочника.", e);
        } catch (ObjectStreamException | EOFException e) {
            throw new CorruptedFileException("Файл повреждён или записан в неизвестном формате.", e);
        }
    }
}
