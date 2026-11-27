package org.example.gui;

import org.example.service.ContactService;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Objects;

public final class AppContext {

    private static ConfigurableApplicationContext context;

    private AppContext() {
    }

    static void set(ConfigurableApplicationContext context) {
        AppContext.context = context;
    }

    public static ContactService service() {
        Objects.requireNonNull(context, "Spring ещё не запущен");
        return context.getBean(ContactService.class);
    }

    static void close() {
        if (context != null) {
            context.close();
        }
    }
}