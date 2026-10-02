package org.example.gui;

import org.example.structure.Tree;

public final class ContactStorage {

    private static final Tree CONTACTS = new Tree();

    private ContactStorage() {
    }

    public static Tree contacts() {
        return CONTACTS;
    }
}
