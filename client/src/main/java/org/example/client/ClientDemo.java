package org.example.client;

import java.nio.file.Files;
import java.nio.file.Path;

public class ClientDemo {
    public static void main(String[] args) throws Exception {
        ApiClient api = new HttpApiClient("http://localhost:8080");

        api.create(new ContactDto("regular", "Тест Клиент", "+79990000000",
                "test@example.com", "Acme", null, null, "", 0));
        System.out.println(api.get("Тест Клиент"));
        System.out.println("Поиск: " + api.search("Тес").length);
        System.out.println("Подсчёт: " + api.count("Тес"));

        Path file = Path.of("demo.json");
        Files.write(file, api.exportData("json"));
        System.out.println(api.importData(file));

        api.delete("Тест Клиент");
        System.out.println("Осталось: " + api.findAll(null, null, null).length);
        Files.delete(file);
    }
}