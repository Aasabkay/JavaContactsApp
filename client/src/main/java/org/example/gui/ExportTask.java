package org.example.gui;

import javafx.concurrent.Task;
import org.example.io.Serializer;
import org.example.io.Serializers;
import org.example.model.ContactBookData;
import org.example.service.ContactService;

import java.io.IOException;
import java.nio.file.Path;

public class ExportTask extends Task<Integer> {

    private final Path file;
    private final ContactService service;
    private final int targetVersion;

    public ExportTask(Path file, ContactService service, int targetVersion) {
        this.file = file;
        this.service = service;
        this.targetVersion = targetVersion;
    }

    @Override
    protected Integer call() throws IOException {
        updateMessage("Экспорт в " + file.getFileName() + "...");
        Serializer<ContactBookData> serializer = Serializers.forFile(file);
        ContactBookData data = service.snapshot();
        serializer.save(data, file, targetVersion);
        return data.getContacts().length;
    }
}