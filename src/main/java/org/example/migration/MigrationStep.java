package org.example.migration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public interface MigrationStep {
    int from();

    default int to() {
        return from() + 1;
    }

    void upgrade(ObjectNode document);

    void downgrade(ObjectNode document);

    static ObjectNode[] contactsOf(ObjectNode document) {
        JsonNode array = document.path(FormatVersions.CONTACTS_FIELD);

        int count = 0;
        for (JsonNode node : array) {
            if (node instanceof ObjectNode) {
                count++;
            }
        }

        ObjectNode[] result = new ObjectNode[count];
        int index = 0;
        for (JsonNode node : array) {
            if (node instanceof ObjectNode contact) {
                result[index++] = contact;
            }
        }
        return result;
    }

}
