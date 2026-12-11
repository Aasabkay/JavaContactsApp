package org.example.client;

import java.io.IOException;
import java.nio.file.Path;

public interface ApiClient {
    ContactDto[] findAll(String type, String organization, String name);
    ContactDto get(String name);
    ContactDto create(ContactDto contact);
    ContactDto update(String name, ContactDto contact);

    void delete(String name);

    ContactDto[] search(String prefix);

    int count(String prefix);

    byte[] exportData(String format);
    ImportResult importData(Path file) throws IOException;
}
