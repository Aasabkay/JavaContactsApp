package org.example.io;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.example.model.ContactBookData;

import java.io.IOException;
import java.nio.file.Path;

public final class JsonContactSerializer implements Serializer<ContactBookData>{

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String format() {
        return "json";
    }

    @Override
    public void save(ContactBookData data, Path file, int targetVersion) throws IOException {
        ObjectNode document = ContactDocuments.toDocument(data, targetVersion);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), document);
    }

    @Override
    public ContactBookData load(Path file) throws IOException {
        JsonNode root;
        try {
            root = mapper.readTree(file.toFile());
        } catch (JsonProcessingException e) {
            throw new CorruptedFileException("Файл повреждён: это не корректный JSON.", e);
        }
        if (!(root instanceof ObjectNode document)) {
            throw new CorruptedFileException("Неверный формат: ожидался JSON-объект.");
        }
        return ContactDocuments.fromDocument(document);
    }
}
