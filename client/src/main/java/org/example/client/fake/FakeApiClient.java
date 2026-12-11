package org.example.client.fake;

import org.example.client.api.ApiClient;
import org.example.client.api.ApiException;
import org.example.client.api.ConflictApiException;
import org.example.client.api.ContactDto;
import org.example.client.api.ContactTypes;
import org.example.client.api.ImportResultDto;
import org.example.client.api.NotFoundApiException;
import org.example.client.api.ReadOnlyApiException;
import org.example.client.api.ServerUnavailableException;
import org.example.client.api.ValidationApiException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Имитация сервера в памяти. Нужна, чтобы разрабатывать и тестировать GUI без сети.
 * Повторяет правила настоящего сервера: 404, 409, 422 и 400 возникают в тех же случаях.
 * Файлы экспорта и импорта здесь не JSON и не bin, а внутренний формат этой заглушки.
 */
public final class FakeApiClient implements ApiClient {

    private static final int FILE_VERSION = 3;

    private final TreeMap<String, ContactDto> data = new TreeMap<>();
    private final long delayMillis;
    private volatile boolean unavailable;

    public FakeApiClient(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    public static FakeApiClient withSampleData(long delayMillis) {
        FakeApiClient client = new FakeApiClient(delayMillis);
        long now = System.currentTimeMillis();
        client.put(new ContactDto(ContactTypes.CORPORATE, "Петров Пётр", "+7 900 111-22-33",
                "petrov@corp.ru", "НГТУ", "Директор", "1042", "Звонить после 18:00", now));
        client.put(new ContactDto(ContactTypes.CORPORATE, "Иванова Анна", "+7 900 444-55-66",
                "ivanova@corp.ru", "ООО Вектор", "Инженер", "205", "", now));
        client.put(new ContactDto(ContactTypes.REGULAR, "Иванов Иван", "+7 900 777-88-99",
                "ivanov@mail.ru", "НГТУ", "", "", "", 0));
        client.put(new ContactDto(ContactTypes.REGULAR, "Сидоров Сидор", "+7 900 000-00-01",
                "sidorov@mail.ru", "АО Альфа", "", "", "друг", 0));
        client.put(new ContactDto(ContactTypes.EMERGENCY, "Скорая помощь", "103",
                "", "Служба 03", "", "", "", 0));
        return client;
    }

    /** Имитация недоступного сервера: все вызовы будут падать с ServerUnavailableException. */
    public void setUnavailable(boolean unavailable) {
        this.unavailable = unavailable;
    }

    @Override
    public synchronized List<ContactDto> findAll(String type, String organization, String name) {
        enter();
        String wantedType = blank(type) ? null : checkType(type);
        String wantedOrganization = normalize(organization);
        String wantedName = normalize(name);

        List<ContactDto> result = new ArrayList<>();
        for (ContactDto contact : data.values()) {
            if (wantedType != null && !wantedType.equals(contact.type())) {
                continue;
            }
            if (!wantedOrganization.isEmpty() && !wantedOrganization.equals(normalize(contact.organization()))) {
                continue;
            }
            if (!wantedName.isEmpty() && !normalize(contact.name()).contains(wantedName)) {
                continue;
            }
            result.add(contact);
        }
        return result;
    }

    @Override
    public synchronized Optional<ContactDto> findByName(String name) {
        enter();
        return Optional.ofNullable(data.get(normalize(name)));
    }

    @Override
    public synchronized ContactDto create(ContactDto contact) {
        enter();
        validate(contact);
        if (data.containsKey(normalize(contact.name()))) {
            throw new ConflictApiException("Контакт «" + contact.name() + "» уже существует");
        }
        ContactDto stored = withModified(contact, System.currentTimeMillis());
        put(stored);
        return stored;
    }

    @Override
    public synchronized ContactDto update(String name, ContactDto contact) {
        enter();
        ContactDto existing = data.get(normalize(name));
        if (existing == null) {
            throw new NotFoundApiException("Контакт «" + name + "» не найден");
        }
        if (!ContactTypes.isEditable(existing)) {
            throw new ReadOnlyApiException("Контакт «" + name + "» доступен только для чтения");
        }
        validate(contact);
        if (!normalize(name).equals(normalize(contact.name()))) {
            throw new ValidationApiException("Имя в теле запроса должно совпадать с именем в адресе");
        }
        ContactDto stored = withModified(contact, System.currentTimeMillis());
        put(stored);
        return stored;
    }

    @Override
    public synchronized void delete(String name) {
        enter();
        if (data.remove(normalize(name)) == null) {
            throw new NotFoundApiException("Контакт «" + name + "» не найден");
        }
    }

    @Override
    public synchronized List<ContactDto> search(String prefix) {
        enter();
        String wanted = normalize(prefix);
        List<ContactDto> result = new ArrayList<>();
        for (ContactDto contact : data.values()) {
            if (normalize(contact.name()).startsWith(wanted)) {
                result.add(contact);
            }
        }
        return result;
    }

    @Override
    public synchronized int count(String prefix) {
        return search(prefix).size();
    }

    @Override
    public synchronized byte[] export(String format) {
        enter();
        String extension = format == null ? "" : format.trim().toLowerCase(Locale.ROOT);
        if (!extension.equals("json") && !extension.equals("bin")) {
            throw new ValidationApiException("Формат должен быть json или bin");
        }
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(new ArrayList<>(data.values()));
            out.flush();
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new ApiException("Не удалось подготовить файл: " + e.getMessage(), 500, "INTERNAL", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized ImportResultDto importFile(String fileName, byte[] content) {
        enter();
        if (content == null || content.length == 0) {
            throw new ValidationApiException("Файл не передан или пуст");
        }
        List<ContactDto> loaded;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(content))) {
            loaded = (List<ContactDto>) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new ApiException("Файл повреждён или записан в неизвестном формате", 400, "CORRUPTED_FILE", e);
        }
        data.clear();
        for (ContactDto contact : loaded) {
            put(contact);
        }
        return new ImportResultDto(loaded.size(), FILE_VERSION);
    }

    // ---------- внутреннее ----------

    private void enter() {
        if (delayMillis > 0) {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (unavailable) {
            throw new ServerUnavailableException("Сервер недоступен (имитация)", null);
        }
    }

    private void put(ContactDto contact) {
        data.put(normalize(contact.name()), contact);
    }

    private static ContactDto withModified(ContactDto c, long modified) {
        return new ContactDto(c.type(), c.name(), c.phone(), c.email(), c.organization(),
                c.position(), c.corpPhone(), c.note(), modified);
    }

    private static String checkType(String type) {
        String normalized = type.trim().toLowerCase(Locale.ROOT);
        if (!normalized.equals(ContactTypes.REGULAR) && !normalized.equals(ContactTypes.CORPORATE)
                && !normalized.equals(ContactTypes.EMERGENCY)) {
            throw new ValidationApiException("Неизвестный тип контакта: " + type
                    + " (допустимо: regular, corporate, emergency)");
        }
        return normalized;
    }

    private static void validate(ContactDto contact) {
        if (contact == null) {
            throw new ValidationApiException("Контакт не задан");
        }
        List<String> errors = new ArrayList<>();
        String type = blank(contact.type()) ? "" : checkType(contact.type());
        if (type.isEmpty()) {
            errors.add("Не указан тип контакта");
        }
        if (blank(contact.name())) {
            errors.add("Имя не может быть пустым");
        }
        if (!blank(contact.email()) && !contact.email().contains("@")) {
            errors.add("E-mail должен содержать «@»");
        }
        if (type.equals(ContactTypes.CORPORATE)) {
            if (blank(contact.position())) {
                errors.add("Должность не может быть пустой");
            }
            if (!blank(contact.corpPhone()) && !contact.corpPhone().chars().allMatch(Character::isDigit)) {
                errors.add("Внутренний номер должен содержать только цифры");
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationApiException(String.join("; ", errors));
        }
    }

    private static boolean blank(String text) {
        return text == null || text.isBlank();
    }

    private static String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }
}