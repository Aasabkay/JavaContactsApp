package org.example.config;

import org.example.gui.ContactStorage;
import org.example.structure.Tree;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StoreConfig {

    @Bean
    public Tree tree() {
        return ContactStorage.contacts();
    }
}