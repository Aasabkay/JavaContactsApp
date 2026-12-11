package org.example.gui;

import javafx.concurrent.Task;
import org.example.io.CSVLoader;
import org.example.model.Contact;
import org.example.service.ContactService;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvLoadTask extends Task<CsvLoadTask.Result> {

    public record Result(int loaded, int skipped) {
    }

    private static final int PROGRESS_STEP = 500;

    private final Path file;
    private final ContactService service;

    public CsvLoadTask(Path file, ContactService service) {
        this.file = file;
        this.service = service;
    }

    @Override
    protected Result call() throws IOException {
        updateMessage("Подсчёт строк...");
        long total = Math.max(1, countLines() - 1);

        CSVLoader parser = new CSVLoader();
        List<Contact> parsed = new ArrayList<>();
        int skipped = 0;
        long processed = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null && !isCancelled()) {
                processed++;
                if (!line.isBlank()) {
                    Contact contact = parser.parseLine(line);
                    if (contact == null) {
                        skipped++;
                    } else {
                        parsed.add(contact);
                    }
                }
                if (processed % PROGRESS_STEP == 0 || processed == total) {
                    updateProgress(processed, total);
                    updateMessage("Обработано строк: " + processed + " из " + total);
                }
            }
        }

        if (!isCancelled()) {
            updateMessage("Заполнение справочника...");
            service.replaceAll(parsed.toArray(new Contact[0]));
        }
        return new Result(parsed.size(), skipped);
    }

    private long countLines() throws IOException {
        long lines = 0;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            while (reader.readLine() != null) {
                lines++;
            }
        }
        return lines;
    }
}