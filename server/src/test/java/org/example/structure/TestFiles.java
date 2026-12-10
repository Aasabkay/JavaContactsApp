package org.example.structure;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;

final class TestFiles {

    private TestFiles() {
    }

    static Path resource(String name) {
        try {
            return Path.of(Objects.requireNonNull(TestFiles.class.getResource(name),
                    "Нет файла в test/resources: " + name).toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}