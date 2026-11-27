package org.example.service;

import org.example.io.CorruptedFileException;
import org.example.io.Serializers;
import org.example.model.Contact;
import org.example.model.ContactBookData;
import org.example.model.Editable;
import org.example.structure.Tree;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ContactService {

    private static final String FORMAT_JSON = "json";
    private static final String FORMAT_BIN = "bin";
    private static final Set<String> FORMATS = Set.of(FORMAT_JSON, FORMAT_BIN);

    private final Tree tree;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public ContactService(Tree tree) {
        this.tree = tree;
    }

    // ---------- чтение ----------

    /** Пустой фильтр не применяется. type: regular | corporate | emergency. */
    public List<Contact> findAll(String type, String organization, String name) {
        ContactType wantedType = isBlank(type) ? null : ContactType.parse(type);
        String wantedOrganization = Tree.normalize(organization);
        String wantedName = Tree.normalize(name);

        List<Contact> result = new ArrayList<>();
        for (Contact contact : tree.autocomplete("")) {
            if (wantedType != null && ContactType.of(contact) != wantedType) {
                continue;
            }
            if (!wantedOrganization.isEmpty()
                    && !wantedOrganization.equals(Tree.normalize(contact.getOrganization()))) {
                continue;
            }
            if (!wantedName.isEmpty() && !Tree.normalize(contact.getName()).contains(wantedName)) {
                continue;
            }
            result.add(contact);
        }
        return result;
    }

    /** @throws NotFoundException если контакта нет */
    public Contact get(String name) {
        Contact contact = tree.findByName(name);
        if (contact == null) {
            throw new NotFoundException(name);
        }
        return contact;
    }

    public List<Contact> search(String prefix) {
        return Arrays.asList(tree.autocomplete(prefix));
    }

    public int count(String prefix) {
        return tree.countByPrefix(prefix);
    }

    public int size() {
        return tree.size();
    }

    // ---------- изменение ----------

    /**
     * @throws ValidationException неверные данные
     * @throws DuplicateException  контакт с таким именем уже есть
     */
    public synchronized Contact create(Contact contact) {
        validate(contact);
        if (tree.findByName(contact.getName()) != null) {
            throw new DuplicateException(contact.getName());
        }
        contact.setModified(System.currentTimeMillis());
        tree.add(contact);
        fireChanged();
        return contact;
    }

    /**
     * Заменяет контакт. Порядок проверок: 404, 422, 400.
     * Сервис допускает смену имени (нужно GUI), REST-контроллер её запрещает сам.
     *
     * @throws NotFoundException   контакта нет
     * @throws ReadOnlyException   существующий контакт не Editable
     * @throws ValidationException неверные данные или попытка сменить тип контакта
     * @throws DuplicateException  при смене имени новое имя уже занято
     */
    public synchronized Contact update(String name, Contact contact) {
        Contact existing = get(name);
        if (!(existing instanceof Editable)) {
            throw new ReadOnlyException(existing.getName());
        }
        validate(contact);
        if (existing.getClass() != contact.getClass()) {
            throw new ValidationException("Тип контакта изменить нельзя");
        }

        boolean renamed = !Tree.normalize(name).equals(Tree.normalize(contact.getName()));
        if (renamed) {
            if (tree.findByName(contact.getName()) != null) {
                throw new DuplicateException(contact.getName());
            }
            tree.removeByName(name);
        }
        contact.setModified(System.currentTimeMillis());
        tree.add(contact);
        fireChanged();
        return contact;
    }

    /** @throws NotFoundException контакта нет */
    public synchronized void delete(String name) {
        if (!tree.removeByName(name)) {
            throw new NotFoundException(name);
        }
        fireChanged();
    }

    /** Очищает справочник и кладёт контакты. Данные не валидируются: так загружаются файлы. */
    public synchronized void replaceAll(Contact[] contacts) {
        tree.clear();
        addAllInternal(contacts);
        fireChanged();
    }

    /** Добавляет контакты (одноимённые перезаписываются), без валидации. */
    public synchronized void addAll(Contact[] contacts) {
        addAllInternal(contacts);
        fireChanged();
    }

    public synchronized void clear() {
        tree.clear();
        fireChanged();
    }

    // ---------- файлы ----------

    /** Копия всех контактов для сохранения в файл. */
    public ContactBookData snapshot() {
        return ContactBookData.fromBook(tree);
    }

    /**
     * Сериализует справочник в текущей версии формата.
     *
     * @param format json или bin
     * @throws ValidationException неизвестный формат
     */
    public byte[] export(String format) throws IOException {
        String extension = format == null ? "" : format.trim().toLowerCase(Locale.ROOT);
        if (!FORMATS.contains(extension)) {
            throw new ValidationException("Формат должен быть json или bin");
        }
        Path file = Files.createTempFile("contacts-export", "." + extension);
        try {
            Serializers.forFile(file).save(snapshot(), file);
            return Files.readAllBytes(file);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    /**
     * Загружает справочник из содержимого файла. Файлы старых версий мигрируются автоматически.
     *
     * @throws ValidationException                           пустой файл или неподдерживаемое расширение
     * @throws org.example.io.UnsupportedVersionException    файл новее, чем умеет программа
     * @throws org.example.io.CorruptedFileException         файл повреждён
     */
    public ImportResult importData(String fileName, byte[] content) throws IOException {
        if (content == null || content.length == 0) {
            throw new ValidationException("Файл не передан или пуст");
        }
        String extension = extensionOf(fileName);
        if (!FORMATS.contains(extension)) {
            throw new ValidationException("Поддерживаются только файлы .json и .bin");
        }

        Path file = Files.createTempFile("contacts-import", "." + extension);
        try {
            Files.write(file, content);
            ContactBookData data = Serializers.forFile(file).load(file);
            if (data.getContacts() == null) {
                throw new CorruptedFileException("Файл не содержит списка контактов.");
            }
            replaceAll(data.getContacts());
            return new ImportResult(data.getContacts().length, data.loadedFromVersion());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    // ---------- подписка на изменения ----------

    /** Слушатель вызывается в том потоке, где произошло изменение. */
    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    public void removeChangeListener(Runnable listener) {
        listeners.remove(listener);
    }

    // ---------- внутреннее ----------

    private void addAllInternal(Contact[] contacts) {
        for (Contact contact : contacts) {
            tree.add(contact);
        }
    }

    private void fireChanged() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    private void validate(Contact contact) {
        if (contact == null) {
            throw new ValidationException("Контакт не задан");
        }
        List<String> errors = new ArrayList<>();
        if (isBlank(contact.getName())) {
            errors.add("Имя не может быть пустым");
        }
        String email = contact.getEmail();
        if (!isBlank(email) && !email.contains("@")) {
            errors.add("E-mail должен содержать «@»");
        }
        if (contact instanceof Editable editable) {
            for (String error : editable.validate()) {
                if (!errors.contains(error)) {
                    errors.add(error);
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static String extensionOf(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
    }
}