package org.example.bench;

import org.example.generator.ContactGenerator;
import org.example.io.BinaryContactSerializer;
import org.example.io.JsonContactSerializer;
import org.example.io.Serializer;
import org.example.model.Contact;
import org.example.model.ContactBookData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public final class SerializationBenchmark {

    private static final int RECORDS = 10_000;
    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 5;
    private static final long SEED = 42;
    private static final Path OUTPUT_DIR = Path.of("ser-bench-output");

    private SerializationBenchmark() {}

    public static void main(String[] args) throws IOException {
        ContactBookData data = new ContactBookData(generate(RECORDS));
        Files.createDirectories(OUTPUT_DIR);

        System.out.printf("%-7s | %12s | %10s | %18s | %18s%n",
                "Format", "Size, byte", "Size, KB", "Saving, ms", "Load, ms");

        measure(new BinaryContactSerializer(), data);
        measure(new JsonContactSerializer(), data);
        System.out.println("Files to check: " + OUTPUT_DIR.toAbsolutePath());
    }

    private static void measure(Serializer<ContactBookData> serializer, ContactBookData data) throws IOException {
        Path file = OUTPUT_DIR.resolve("contacts." + serializer.format());
        double saveTotal = 0;
        double loadTotal = 0;

        for (int run = 0; run < WARMUP_RUNS + MEASURED_RUNS; run++) {
            long start = System.nanoTime();
            serializer.save(data, file);
            double saveMS = (System.nanoTime() - start) / 1_000_000.0;

            start = System.nanoTime();
            ContactBookData loaded = serializer.load(file);
            double loadMS = (System.nanoTime() - start) / 1_000_000.0;

            if (loaded.getContacts().length != RECORDS) {
                throw new IllegalStateException("Loaded and saved contacts numbers are not same");
            }
            if (run >= WARMUP_RUNS) {
                saveTotal += saveMS;
                loadTotal += loadMS;
            }
        }
        long bytes = Files.size(file);
        System.out.printf("%-7s | %12d | %10.1f | %18.2f | %18.2f%n",
                serializer.format(), bytes, bytes / 1024.0,
                saveTotal / MEASURED_RUNS, loadTotal / MEASURED_RUNS);
    }

    private static Contact[] generate(int count) {
        ContactGenerator generator = new ContactGenerator(new Random(SEED));
        Contact[] contacts = new Contact[count];
        for (int i = 0; i < count; i++) {
            contacts[i] = generator.next();
        }
        return contacts;
    }
}
