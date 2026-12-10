package org.example.io;

import org.example.migration.FormatVersions;

import java.io.IOException;

public class UnsupportedVersionException extends IOException {
    private final int version;

    public UnsupportedVersionException(int version) {
        super("Файл версии " + version + " не поддерживается (приложение работает с версиями "
                + FormatVersions.MIN + "–" + FormatVersions.CURRENT + ").");
        this.version = version;
    }

    public int getVersion() {
        return version;
    }
}
