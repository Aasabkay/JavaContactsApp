package org.example.migration;

import com.fasterxml.jackson.databind.node.ObjectNode;
import org.example.model.Contact;

public final class MigrationV1toV2 implements MigrationStep{
    private static final String NOTE = "note";

    @Override
    public int from() {
        return FormatVersions.V1;
    }

    @Override
    public void upgrade(ObjectNode document) {
        for (ObjectNode contact : MigrationStep.contactsOf(document)) {
            if (!contact.hasNonNull(NOTE)) {
                contact.put(NOTE, Contact.DEFAULT_NOTE);
            }
        }
    }

    @Override
    public void downgrade(ObjectNode document) {
        for (ObjectNode contact : MigrationStep.contactsOf(document)) {
            contact.remove(NOTE);
        }
    }

}
