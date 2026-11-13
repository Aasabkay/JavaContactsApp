package org.example.migration;

import com.fasterxml.jackson.databind.node.ObjectNode;
import org.example.model.Contact;

public final class MigrationV2toV3 implements MigrationStep{
    private static final String MODIFIED = "modified";

    @Override
    public int from() {
        return FormatVersions.V2;
    }

    @Override
    public void upgrade(ObjectNode document) {
        for (ObjectNode contact : MigrationStep.contactsOf(document)) {
            if (!contact.hasNonNull(MODIFIED)) {
                contact.put(MODIFIED, Contact.UNKNOWN_MODIFIED);
            }
        }
    }

    @Override
    public void downgrade(ObjectNode document) {
        for (ObjectNode contact : MigrationStep.contactsOf(document)) {
            contact.remove(MODIFIED);
        }
    }
}
