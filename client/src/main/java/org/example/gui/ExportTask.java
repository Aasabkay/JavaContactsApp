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
    private final int targetVersion;

    public ExportTask(Path file, Tree tree, int targetVersion) {
        this.file = file;
        this.tree = tree;
        this.targetVersion = targetVersion;
    }

    public ExportTask(Path file, Tree tree) {
        this(file, tree, 1);
    }

    @Override
    protected Integer call() throws IOException {
        updateMessage("Экспорт в " + file.getFileName() + "...");
        Serializer<ContactBookData> serializer = Serializers.forFile(file);
        ContactBookData data = ContactBookData.fromBook(tree);
        serializer.save(data, file, targetVersion);
        return data.getContacts().length;
    }
}