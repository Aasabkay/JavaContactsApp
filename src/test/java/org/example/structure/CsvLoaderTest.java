package org.example.structure;

import org.example.io.CSVLoader;
import org.example.io.CSVWriter;
import org.example.model.Contact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvLoaderTest {

    @Test
    void loads_valid_rows_from_file() throws IOException {
        List<Contact> loaded = new CSVLoader().load(TestFiles.resource("/contacts-sample.csv"));

        assertEquals(Arrays.asList(TestData.sample()), loaded);
    }

    @Test
    void counts_skipped_rows() throws IOException {
        CSVLoader loader = new CSVLoader();

        loader.load(TestFiles.resource("/contacts-sample.csv"));

        assertEquals(2, loader.getSkippedCount());
    }

    @Test
    void writer_output_can_be_loaded_back(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("copy.csv");

        new CSVWriter().save(Arrays.asList(TestData.sample()), file);

        assertEquals(Arrays.asList(TestData.sample()), new CSVLoader().load(file));
    }
}