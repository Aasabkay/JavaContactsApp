package org.example.structure;

import org.example.model.Contact;

import java.util.List;

public interface ContactBook {
    void insertion(String word, Contact contact);
    Contact Search(String word);
    boolean Delete(String word);
    void autocomplete(String pref);
    int size();
}
