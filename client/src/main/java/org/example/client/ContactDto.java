package org.example.client;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ContactDto(
        String type,
        String name,
        String phone,
        String email,
        String organization,
        String position,
        String corpPhone,
        String note,
        long modified
) {
}
