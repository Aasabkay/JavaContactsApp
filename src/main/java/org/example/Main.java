package org.example;


import org.example.io.BinaryContactSerializer;

import org.example.io.JsonContactSerializer;

import org.example.model.ContactBookData;

import java.nio.file.Path;

// тут временно прогоны крч на посмотреть работает нет
public class Main {
    public static void main(String[] args) throws Exception{
        BinaryContactSerializer bin = new BinaryContactSerializer();
        JsonContactSerializer json = new JsonContactSerializer();
        ContactBookData a = json.load(Path.of("v1.json"));
        System.out.println(a.loadedFromVersion() + " " + a.wasMigrated());   // 1 true

        ContactBookData b = bin.load(Path.of("v2.bin"));
        System.out.println(b.loadedFromVersion() + " " + b.wasMigrated());   // 2 true

        ContactBookData c = json.load(Path.of("v3.json"));
        System.out.println(c.loadedFromVersion() + " " + c.wasMigrated());   // 3 false

    }
}
