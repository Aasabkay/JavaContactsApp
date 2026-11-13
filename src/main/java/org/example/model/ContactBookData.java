package org.example.model;

import org.example.io.BinaryFormat;
import org.example.migration.FormatVersions;
import org.example.structure.ContactBook;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.OptionalDataException;
import java.io.EOFException;


public class ContactBookData implements Serializable{
    private static final long serialVersionUID = 1L;

    private transient int formatVersion = FormatVersions.CURRENT;
    private transient int sourceVersion = FormatVersions.CURRENT;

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

    public int loadedFromVersion() {
        return sourceVersion;
    }

    public boolean wasMigrated() {
        return sourceVersion < FormatVersions.CURRENT;
    }

    public void markLoadedFrom(int version) {
        this.sourceVersion = version;
    }

    public ContactBookData forVersion(int version) {
        ContactBookData copy = new ContactBookData(contacts);
        copy.formatVersion = version;
        return copy;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        BinaryFormat.write(out, this, formatVersion);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        try {
            ContactBookData loaded = BinaryFormat.read(in);
            this.contacts = loaded.contacts;
            this.sourceVersion = loaded.sourceVersion;
        } catch (OptionalDataException | EOFException e) {
            this.sourceVersion = FormatVersions.V1;
            if (contacts != null) {
                for (Contact contact : contacts) {
                    contact.setNote(contact.getNote());
                }
            }
        }
        this.formatVersion = FormatVersions.CURRENT;
    }

    public void fillBook(ContactBook book) {
        book.clear();
        for (Contact contact : contacts) {
            book.add(contact);
        }
    }
}
