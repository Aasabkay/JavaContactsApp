package org.example.gui;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;

public final class SerializationDialogs {

    private static final FileChooser.ExtensionFilter JSON =
            new FileChooser.ExtensionFilter("JSON (*.json)", "*.json");
    private static final FileChooser.ExtensionFilter BIN =
            new FileChooser.ExtensionFilter("Binary (*.bin)", "*.bin");

    private SerializationDialogs() {
    }

    /** @return файл или null, если пользователь закрыл диалог */
    public static Path chooseExportFile(Window owner) {
        FileChooser chooser = chooser("Экспорт контактов");
        File chosen = chooser.showSaveDialog(owner);
        if (chosen == null) {
            return null;
        }
        return withExtension(chosen.toPath(), chooser.getSelectedExtensionFilter());
    }

    /** @return файл или null, если пользователь закрыл диалог */
    public static Path chooseImportFile(Window owner) {
        File chosen = chooser("Импорт контактов").showOpenDialog(owner);
        return chosen == null ? null : chosen.toPath();
    }

    public static String messageOf(Throwable error) {
        return error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
    }

    private static FileChooser chooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().addAll(JSON, BIN);
        return chooser;
    }

    /** Диалог не на всех ОС сам дописывает расширение. */
    private static Path withExtension(Path path, FileChooser.ExtensionFilter filter) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".json") || name.endsWith(".bin")) {
            return path;
        }
        return path.resolveSibling(path.getFileName() + (filter == BIN ? ".bin" : ".json"));
    }
}