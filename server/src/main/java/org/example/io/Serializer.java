package org.example.io;

import java.io.IOException;
import java.nio.file.Path;

import org.example.migration.FormatVersions;

public interface Serializer<T> {
    String format();

    void save(T data, Path file, int targetVersion) throws IOException;

    default void save(T data, Path file) throws IOException {
        save(data, file, FormatVersions.CURRENT);
    }

    T load(Path file) throws IOException;
}
