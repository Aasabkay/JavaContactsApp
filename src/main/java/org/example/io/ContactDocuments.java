package org.example.io;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.example.migration.FormatVersions;
import org.example.migration.Migrator;
import org.example.model.ContactBookData;

import java.io.IOException;

final class ContactDocuments {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ContactDocuments() {
    }

    static ObjectNode toDocument(ContactBookData data, int targetVersion) {
        if (!FormatVersions.isSupported(targetVersion)) {
            throw new IllegalArgumentException("Неизвестная версия формата: " + targetVersion);
        }
        ObjectNode content = MAPPER.valueToTree(data);

        ObjectNode document = MAPPER.createObjectNode();
        document.put(FormatVersions.VERSION_FIELD, FormatVersions.CURRENT);
        document.setAll(content);

        return Migrator.downgradeTo(document, targetVersion);
    }

    static ContactBookData fromDocument(ObjectNode document) throws IOException {
        int version = Migrator.versionOf(document);
        if (!FormatVersions.isSupported(version)) {
            throw new UnsupportedVersionException(version);
        }

        Migrator.upgradeToCurrent(document);
        document.remove(FormatVersions.VERSION_FIELD);

        try {
            ContactBookData data = MAPPER.treeToValue(document, ContactBookData.class);
            data.markLoadedFrom(version);
            return data;
        } catch (JsonProcessingException e) {
            throw new CorruptedFileException("Файл повреждён: неверная структура данных.", e);
        }
    }
}
