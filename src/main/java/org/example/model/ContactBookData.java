package org.example.model;

import org.example.structure.ContactBook;

import java.io.Serializable;

public class ContactBookData implements Serializable{
    private static final long serialVersionUID = 1L;

    private Contact[] contacts;

    public ContactBookData() {
        this.contacts = new Contact[0];
    }

    public ContactBookData(Contact[] contacts) {
        this.contacts = contacts;
    }

    public Contact[] getContacts() {
        return contacts;
    }

    public void setContacts(Contact[] contacts) {
        this.contacts = contacts;
    }

    public static ContactBookData fromBook(ContactBook book) {
        return new ContactBookData(book.autocomplete(""));
    }

    public void fillBook(ContactBook book) {
        book.clear();
        for (Contact contact : contacts) {
            book.add(contact);
        }
    }
}
