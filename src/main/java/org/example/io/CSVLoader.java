package org.example.io;

import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.model.EmergencyContact;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CSVLoader {
    private int skippedCount = 0;

    public int getSkippedCount() {
        return skippedCount;
    }

    public List<Contact> load(Path file) throws IOException {
        List<Contact> result = new ArrayList<>();

        skippedCount = 0;

        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();

            if (header == null) {
                return result;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Contact parsed = parseLine(line);
                if (parsed == null) {
                    skippedCount++;
                }
                else {
                    result.add(parsed);
                }

            }
        }
        return result;
    }

    public Contact parseLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length < 5) {
            return null;
        }

        try {
            String type = parts[0].trim().toLowerCase();
            String name = parts[1].trim();
            String phone = parts[2].trim();
            String email = parts[3].trim();
            String organization = parts[4].trim();

            if (name.isEmpty()) {
                return null;
            }

            switch (type) {
                case "contact":
                    return new Contact(name, phone, email, organization);

                case "emergency":
                    return new EmergencyContact(name, phone, email, organization);

                case "corporate":
                    if (parts.length < 7) {
                        return null;
                    }
                    String position = parts[5].trim();
                    String corp_phone = parts[6].trim();
                    return new CorporateContact(name, phone, email, organization, position, corp_phone);
                default:
                    return null;

            }

        }
        catch (RuntimeException e) {
            return null;
        }
    }

}
