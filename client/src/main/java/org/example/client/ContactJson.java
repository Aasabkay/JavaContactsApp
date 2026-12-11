package org.example.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class ContactJson {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private ContactJson() {
    }

    public static String write(ContactDto dto) {
        try {
            return MAPPER.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            throw new ApiException("Не удалось сформировать JSON", e);
        }
    }

    public static <T> T read(String json, Class<T> type) {
        T result;
        try {
            result = MAPPER.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new ApiException("Сервер прислал некорректный ответ", e);
        }
        if (result == null) {
            throw new ApiException("Сервер прислал пустой ответ");
        }
        return result;
    }
}
