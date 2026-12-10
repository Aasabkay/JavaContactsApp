package org.example.io;

import org.example.model.ContactBookData;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public final class Serializers {

    private static final Serializer<ContactBookData> JSON = new JsonContactSerializer();
    private static final Serializer<ContactBookData> BINARY = new BinaryContactSerializer();

    private Serializers() {
    }

    public static Serializer<ContactBookData> forFile(Path file) throws IOException {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith("." + JSON.format())) {
            return JSON;
        }
        if (name.endsWith("." + BINARY.format())) {
            return BINARY;
        }
        throw new IOException("Неподдерживаемый формат файла: " + file.getFileName()
                + " (поддерживаются .json и .bin)");
    }
}