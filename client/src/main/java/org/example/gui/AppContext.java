package org.example.gui;

import org.example.client.api.ApiClient;
import org.example.service.ContactService;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Objects;

public final class AppContext {

    private static ConfigurableApplicationContext context;


    private static ApiClient api;
    private static String description = "";

    private AppContext() {
    }

    static void set(ConfigurableApplicationContext context) {
        AppContext.context = context;
    }

    public static ContactService service() {
        Objects.requireNonNull(context, "Spring ещё не запущен");
        return context.getBean(ContactService.class);
    }
    public static void set(ApiClient client, String text) {
        api = client;
        description = text;
    }

    public static ApiClient api() {
        return Objects.requireNonNull(api, "ApiClient ещё не создан");
    }

    public static String description() {
        return description;
    }
    static void close() {
        if (context != null) {
            context.close();
        }
    }
}