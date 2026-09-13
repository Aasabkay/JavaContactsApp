package org.example.io;

import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CSVWriter {

    public void save(List<Contact> contacts, Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("type;name;phone;email;organization;position;corp_phone");
            writer.newLine();

            for (Contact c: contacts) {
                String type;
                String position = "";
                String corp_phone = "";

                if (c instanceof CorporateContact cc) {
                    type = "corporate";
                    position = cc.getPosition();
                    corp_phone = cc.getCorp_phone();
                } else if (c instanceof EmergencyContact) {
                    type = "emergency";
                } else {
                    type = "contact";
                }

                writer.write(
                        String.join(";",
                                type,
                                nullSafe(c.getName()),
                                nullSafe(c.getPhone()),
                                nullSafe(c.getEmail()),
                                nullSafe(c.getOrganization()),
                                nullSafe(position),
                                nullSafe(corp_phone)
                        )
                );

                writer.newLine();
            }
        }
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
