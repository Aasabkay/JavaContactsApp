package org.example.client.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * Контакт в том виде, в котором он ходит по сети. Логики здесь нет.
 *
 * @param type      regular | corporate | emergency
 * @param position  только для corporate, иначе пусто
 * @param corpPhone только для corporate, иначе пусто
 * @param modified  время последнего изменения в миллисекундах, 0 если неизвестно
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ContactDto(String type,
                         String name,
                         String phone,
                         String email,
                         String organization,
                         String position,
                         String corpPhone,
                         String note,
                         long modified) implements Serializable {
}