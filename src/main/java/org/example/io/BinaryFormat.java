package org.example.io;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.example.migration.FormatVersions;
import org.example.migration.MigrationStep;
import org.example.model.Contact;
import org.example.model.ContactBookData;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class BinaryFormat {
    private static final String CORPORATE = "corporate";

    private BinaryFormat() {
    }

    public static void write(DataOutput out, ContactBookData data, int version) throws IOException {
        ObjectNode document = ContactDocuments.toDocument(data, version);
        ObjectNode[] contacts = MigrationStep.contactsOf(document);

        out.writeInt(version);
        out.writeInt(contacts.length);

        for (ObjectNode contact : contacts) {
            String kind = text(contact, "kind");
            out.writeUTF(kind);
            out.writeUTF(text(contact, "name"));
            out.writeUTF(text(contact, "phone"));
            out.writeUTF(text(contact, "email"));
            out.writeUTF(text(contact, "organization"));

            if (CORPORATE.equals(kind)) {
                out.writeUTF(text(contact, "position"));
                out.writeUTF(text(contact, "corp_phone"));
            }
            if (version >= FormatVersions.V2) {
                out.writeUTF(text(contact, "note"));
            }
            if (version >= FormatVersions.V3) {
                out.writeLong(contact.path("modified").asLong(Contact.UNKNOWN_MODIFIED));
            }
        }
    }

    public static ContactBookData read(DataInput in) throws IOException {
        int version = in.readInt();
        if (!FormatVersions.isSupported(version)) {
            throw new UnsupportedVersionException(version);
        }
        int count = in.readInt();
        if (count < 0) {
            throw new CorruptedFileException("Файл повреждён: отрицательное число записей.");
        }

        ObjectNode document = JsonNodeFactory.instance.objectNode();
        document.put(FormatVersions.VERSION_FIELD, version);
        ArrayNode contacts = document.putArray(FormatVersions.CONTACTS_FIELD);

        for (int i = 0; i < count; i++) {
            ObjectNode contact = contacts.addObject();
            String kind = in.readUTF();
            contact.put("kind", kind);
            contact.put("name", in.readUTF());
            contact.put("phone", in.readUTF());
            contact.put("email", in.readUTF());
            contact.put("organization", in.readUTF());

            if (CORPORATE.equals(kind)) {
                contact.put("position", in.readUTF());
                contact.put("corp_phone", in.readUTF());
            }
            if (version >= FormatVersions.V2) {
                contact.put("note", in.readUTF());
            }
            if (version >= FormatVersions.V3) {
                contact.put("modified", in.readLong());
            }
        }
        return ContactDocuments.fromDocument(document);
    }

    private static String text(ObjectNode node, String field) {
        return node.path(field).asText("");
    }
}
