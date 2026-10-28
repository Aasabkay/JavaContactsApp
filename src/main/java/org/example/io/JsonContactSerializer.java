package org.example.io;

import com.fasterxml.jackson.databind.ObjectMapper;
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
    public void save(ContactBookData data, Path file) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), data);
    }

    @Override
    public ContactBookData load(Path file) throws IOException {
        return mapper.readValue(file.toFile(), ContactBookData.class);
    }
}
