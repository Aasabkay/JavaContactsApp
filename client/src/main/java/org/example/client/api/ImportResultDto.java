package org.example.client.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Ответ сервера на импорт файла.
 *
 * @param loaded      сколько записей было в файле
 * @param fileVersion версия формата, в которой записан файл
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ImportResultDto(int loaded, int fileVersion) {
}