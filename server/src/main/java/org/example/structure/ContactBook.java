package org.example.structure;

import org.example.model.Contact;

public interface ContactBook {
    void add(Contact contact);
    Contact findByName(String name);
    boolean removeByName(String name);
    int size();

    Contact[] autocomplete(String prefix);

    int countByPrefix(String prefix);

    void clear();
}
