package org.example.gui;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import org.example.io.CorruptedFileException;
import org.example.io.UnsupportedVersionException;
import org.example.migration.FormatVersions;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SerializationDialogs {

    private static final FileChooser.ExtensionFilter JSON =
            new FileChooser.ExtensionFilter("JSON (*.json)", "*.json");
    private static final FileChooser.ExtensionFilter BIN =
            new FileChooser.ExtensionFilter("Binary (*.bin)", "*.bin");

    private SerializationDialogs() {
    }

    public static Path chooseExportFile(Window owner) {
        FileChooser chooser = chooser("Экспорт контактов");
        File chosen = chooser.showSaveDialog(owner);
        if (chosen == null) {
            return null;
        }
        return withExtension(chosen.toPath(), chooser.getSelectedExtensionFilter());
    }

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

    private static Path withExtension(Path path, FileChooser.ExtensionFilter filter) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".json") || name.endsWith(".bin")) {
            return path;
        }
        return path.resolveSibling(path.getFileName() + (filter == BIN ? ".bin" : ".json"));
    }
    public static final int CANCELLED = -1;

    private record VersionOption(int version) {
        @Override
        public String toString() {
            return version == FormatVersions.CURRENT ? "Версия " + version + " (текущая)" : "Версия " + version;
        }
    }

    /** @return выбранная версия или CANCELLED, если пользователь отказался */
    public static int chooseExportVersion(Window owner) {
        List<VersionOption> options = new ArrayList<>();
        for (int version = FormatVersions.CURRENT; version >= FormatVersions.MIN; version--) {
            options.add(new VersionOption(version));
        }
        ChoiceDialog<VersionOption> dialog = new ChoiceDialog<>(options.get(0), options);
        dialog.initOwner(owner);
        dialog.setTitle("Версия формата");
        dialog.setHeaderText("Сохранить файл в версии:");
        dialog.setContentText("Версия:");

        Optional<VersionOption> chosen = dialog.showAndWait();
        if (chosen.isEmpty()) {
            return CANCELLED;
        }
        int version = chosen.get().version();
        if (version < FormatVersions.CURRENT && !confirmDataLoss(owner, version)) {
            return CANCELLED;
        }
        return version;
    }

    private static boolean confirmDataLoss(Window owner, int version) {
        Alert alert = new Alert(Alert.AlertType.WARNING, "", ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle("Потеря данных");
        alert.setHeaderText("Сохранение в версию " + version + " приведёт к потере данных");
        alert.setContentText("Поля, которых нет в этой версии (" + lostFields(version)
                + "), в файл не попадут. Продолжить?");
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private static String lostFields(int version) {
        return version < FormatVersions.V2 ? "заметка и дата изменения" : "дата изменения";
    }

    public static boolean confirmMigration(int fileVersion, int currentVersion) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Файл старой версии");
        alert.setHeaderText("Файл версии " + fileVersion + ". Мигрировать до " + currentVersion + "?");
        alert.setContentText("Новые поля получат значения по умолчанию. Сам файл не изменится, "
                + "пока вы не сохраните данные заново.");
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    public static void showImportError(Throwable error) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        if (error instanceof UnsupportedVersionException) {
            alert.setTitle("Файл из будущего");
            alert.setHeaderText("Файл создан более новой версией программы");
        } else if (error instanceof CorruptedFileException) {
            alert.setTitle("Файл повреждён");
            alert.setHeaderText("Не удалось прочитать файл");
        } else {
            alert.setTitle("Ошибка импорта");
            alert.setHeaderText(null);
        }
        alert.setContentText(messageOf(error));
        alert.showAndWait();
    }
}