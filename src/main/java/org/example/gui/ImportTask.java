package org.example.gui;

import javafx.concurrent.Task;
import org.example.io.Serializers;
import org.example.model.ContactBookData;
import org.example.structure.Tree;

import java.io.IOException;
import java.nio.file.Path;

public class ImportTask extends Task<Integer> {

    private final Path file;
    private final Tree tree;

    public ImportTask(Path file, Tree tree) {
        this.file = file;
        this.tree = tree;
    }

    @Override
    protected Integer call() throws IOException {
        updateMessage("Чтение " + file.getFileName() + "...");
        ContactBookData data = Serializers.forFile(file).load(file);
        if (data == null || data.getContacts() == null) {
            throw new IOException("Файл не содержит списка контактов.");
        }
        if (isCancelled()) {
            return 0;
        }
        updateMessage("Заполнение справочника...");
        data.fillBook(tree);
        return data.getContacts().length;
    }
}