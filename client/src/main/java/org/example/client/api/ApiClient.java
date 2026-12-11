package org.example.client.api;

import java.util.List;
import java.util.Optional;

/**
 * Всё, что клиент умеет делать с сервером. GUI зависит только от этого интерфейса.
 * Ошибки сообщаются непроверяемыми исключениями {@link ApiException} и её наследниками.
 */
public interface ApiClient {

    /** GET /api/contacts. Пустые (null или "") фильтры не применяются; type: regular | corporate | emergency. */
    List<ContactDto> findAll(String type, String organization, String name);

    /** GET /api/contacts/{name}. Ответ 404 превращается в пустой Optional. */
    Optional<ContactDto> findByName(String name);

    /**
     * POST /api/contacts.
     *
     * @throws ConflictApiException   контакт с таким именем уже есть (409)
     * @throws ValidationApiException неверные данные (400)
     */
    ContactDto create(ContactDto contact);

    /**
     * PUT /api/contacts/{name}. Имя менять нельзя.
     *
     * @throws NotFoundApiException   контакта нет (404)
     * @throws ReadOnlyApiException   контакт только для чтения (422)
     * @throws ValidationApiException неверные данные (400)
     */
    ContactDto update(String name, ContactDto contact);

    /**
     * DELETE /api/contacts/{name}.
     *
     * @throws NotFoundApiException контакта нет (404)
     */
    void delete(String name);

    /** GET /api/contacts/search?prefix= : контакты, имя которых начинается с префикса. */
    List<ContactDto> search(String prefix);

    /** GET /api/contacts/count?prefix= : сколько контактов в поддереве префикса. */
    int count(String prefix);

    /**
     * POST /api/export?format=json|bin.
     *
     * @return содержимое файла
     */
    byte[] export(String format);

    /** POST /api/import (multipart, поле file). Старые версии файла сервер мигрирует сам. */
    ImportResultDto importFile(String fileName, byte[] content);
}