package org.example.service;

import org.example.model.Contact;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class ContactService {

    public Contact[] findAll(String type, String organization, String name) {
        throw todo();
    }

    /** @throws NotFoundException нет такого контакта */
    public Contact get(String name) {
        throw todo();
    }

    /** @throws DuplicateException имя уже есть; @throws ValidationException пустое имя и т.п. */
    public Contact create(Contact contact) {
        throw todo();
    }

    /** @throws NotFoundException, ReadOnlyException (не Editable), ValidationException */
    public Contact update(String name, Contact contact) {
        throw todo();
    }

    /** @throws NotFoundException нет такого контакта */
    public void delete(String name) {
        throw todo();
    }

    public Contact[] search(String prefix) {
        throw todo();
    }

    public int count(String prefix) {
        throw todo();
    }

    /** @param format json или bin; @throws ValidationException неизвестный формат */
    public byte[] export(String format) throws IOException {
        throw todo();
    }

    /** @throws UnsupportedVersionException файл новее программы; @throws CorruptedFileException битый файл */
    public ImportResult importData(String fileName, byte[] content) throws IOException {
        throw todo();
    }

    private static UnsupportedOperationException todo() {
        return new UnsupportedOperationException("Будет реализовано на шаге 3");
    }

}
