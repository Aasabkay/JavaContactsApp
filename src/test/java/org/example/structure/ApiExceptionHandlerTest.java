package org.example.structure;

import org.example.api.ApiExceptionHandler;
import org.example.io.CorruptedFileException;
import org.example.io.UnsupportedVersionException;
import org.example.service.DuplicateException;
import org.example.service.NotFoundException;
import org.example.service.ReadOnlyException;
import org.example.service.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    private static void check(ProblemDetail problem, int status, String code) {
        assertEquals(status, problem.getStatus());
        assertEquals(code, problem.getProperties().get("code"));
    }

    @Test
    void not_found_is_404() {
        check(handler.notFound(new NotFoundException("Анна")), 404, "NOT_FOUND");
    }

    @Test
    void duplicate_is_409() {
        check(handler.duplicate(new DuplicateException("Анна")), 409, "DUPLICATE");
    }

    @Test
    void validation_is_400() {
        check(handler.validation(new ValidationException("Имя не может быть пустым")), 400, "VALIDATION_ERROR");
    }

    @Test
    void read_only_is_422() {
        check(handler.readOnly(new ReadOnlyException("Скорая помощь")), 422, "READ_ONLY");
    }

    @Test
    void too_new_version_is_422() {
        check(handler.versionTooNew(new UnsupportedVersionException(99)), 422, "VERSION_TOO_NEW");
    }

    @Test
    void corrupted_file_is_400() {
        check(handler.corrupted(new CorruptedFileException("битый файл")), 400, "CORRUPTED_FILE");
    }

    @Test
    void validation_returns_all_errors() {
        ProblemDetail problem = handler.validation(new ValidationException(List.of("ошибка 1", "ошибка 2")));

        assertEquals(List.of("ошибка 1", "ошибка 2"), problem.getProperties().get("errors"));
    }
}