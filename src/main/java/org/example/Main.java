package org.example;

import org.example.io.CSVLoader;
import org.example.io.CSVWriter;
import org.example.model.Contact;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception{
        CSVLoader loader = new CSVLoader();

        List<Contact> contacts = loader.load(Path.of("sample.csv"));

        System.out.println("Loaded: " + contacts.size());
        System.out.println("Skipped rows: " + loader.getSkippedCount());

        CSVWriter writer = new CSVWriter();
        writer.save(contacts, Path.of("contacts-copy.csv"));
        System.out.println("Saved in contacts-copy.csv");

        List<Contact> reloaded = loader.load(Path.of("contacts-copy.csv"));
        System.out.println("Loaded from copy: " + reloaded.size());

        for (Contact c : reloaded) {
            System.out.println(" - " + c);
        }


    }
}
