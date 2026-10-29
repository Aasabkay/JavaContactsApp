package org.example.gui;

import javafx.concurrent.Task;
import org.example.io.Serializer;
import org.example.io.Serializers;
import org.example.model.ContactBookData;
import org.example.structure.Tree;

import java.io.IOException;
import java.nio.file.Path;

public class ExportTask extends Task<Integer> {

    private final Path file;
    private final Tree tree;

    public ExportTask(Path file, Tree tree) {
        this.file = file;
        this.tree = tree;
    }

    @Override
    protected Integer call() throws IOException {
        updateMessage("Экспорт в " + file.getFileName() + "...");
        Serializer<ContactBookData> serializer = Serializers.forFile(file);
        ContactBookData data = ContactBookData.fromBook(tree);
        serializer.save(data, file);
        return data.getContacts().length;
    }
}