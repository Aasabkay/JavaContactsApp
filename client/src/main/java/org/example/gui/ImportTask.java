package org.example.gui;

import javafx.application.Platform;
import javafx.concurrent.Task;
import org.example.io.CorruptedFileException;
import org.example.io.Serializers;
import org.example.migration.FormatVersions;
import org.example.model.ContactBookData;
import org.example.service.ContactService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class ImportTask extends Task<ImportTask.Result> {

    /** @param applied false, если пользователь отказался от миграции и справочник не менялся */
    public record Result(int loaded, int fileVersion, boolean applied) {
    }

    @FunctionalInterface
    public interface MigrationPrompt {
        boolean confirm(int fileVersion, int currentVersion);
    }

    private final Path file;
    private final ContactService service;
    private final MigrationPrompt prompt;

    public ImportTask(Path file, ContactService service, MigrationPrompt prompt) {
        this.file = file;
        this.service = service;
        this.prompt = prompt;
    }

    @Override
    protected Result call() throws IOException {
        updateMessage("Чтение " + file.getFileName() + "...");
        ContactBookData data = Serializers.forFile(file).load(file);
        if (data.getContacts() == null) {
            throw new CorruptedFileException("Файл не содержит списка контактов.");
        }

        int fileVersion = data.loadedFromVersion();
        if (data.wasMigrated() && !askOnFxThread(fileVersion)) {
            return new Result(0, fileVersion, false);
        }
        if (isCancelled()) {
            return new Result(0, fileVersion, false);
        }

        updateMessage("Заполнение справочника...");
        service.replaceAll(data.getContacts());
        return new Result(data.getContacts().length, fileVersion, true);
    }

    private boolean askOnFxThread(int fileVersion) {
        CompletableFuture<Boolean> answer = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                answer.complete(prompt.confirm(fileVersion, FormatVersions.CURRENT));
            } catch (RuntimeException e) {
                answer.completeExceptionally(e);
            }
        });
        try {
            return answer.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException e) {
            throw new IllegalStateException("Не удалось показать диалог миграции", e.getCause());
        }
    }
}