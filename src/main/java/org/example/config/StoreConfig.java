package org.example.config;

import org.example.gui.ContactStorage;
import org.example.structure.Tree;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StoreConfig {

    @Bean
    public Tree tree() {
        // Временный мост: пока GUI берёт дерево из статического ContactStorage,
        // сервис должен работать с тем же объектом.
        return ContactStorage.contacts();
    }
}