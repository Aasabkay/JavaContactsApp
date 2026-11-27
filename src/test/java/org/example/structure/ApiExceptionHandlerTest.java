package org.example.structure;

import org.example.api.ApiExceptionHandler;
import org.example.io.CorruptedFileException;
import org.example.io.UnsupportedVersionException;
import org.example.service.DuplicateException;
import org.example.service.NotFoundException;
import org.example.service.ReadOnlyException;
import org.example.service.ValidationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import org.springframework.web.bind.annotation.RequestMapping;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiExceptionHandlerTest {

    @RequestMapping
    static class ThrowingController {
        @GetMapping("/not-found")
        void notFound() { throw new NotFoundException("Контакт «Анна» не найден"); }

        @GetMapping("/duplicate")
        void duplicate() { throw new DuplicateException("Контакт «Анна» уже есть"); }

        @GetMapping("/validation")
        void validation() { throw new ValidationException("Имя не может быть пустым"); }

        @GetMapping("/read-only")
        void readOnly() { throw new ReadOnlyException("Аварийный контакт нельзя менять"); }

        @GetMapping("/too-new")
        void tooNew() throws IOException { throw new UnsupportedVersionException(99); }

        @GetMapping("/corrupted")
        void corrupted() throws IOException { throw new CorruptedFileException("Файл повреждён"); }

        @GetMapping("/needs-param")
        void needsParam(@RequestParam("prefix") String prefix) { }
    }

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @ParameterizedTest(name = "{0} → {1} {2}")
    @CsvSource({
            "/not-found,   404, NOT_FOUND",
            "/duplicate,   409, DUPLICATE",
            "/validation,  400, VALIDATION_ERROR",
            "/read-only,   422, READ_ONLY",
            "/too-new,     422, VERSION_TOO_NEW",
            "/corrupted,   400, CORRUPTED_FILE",
            "/needs-param, 400, VALIDATION_ERROR"
    })
    void exception_is_mapped_to_status_and_code(String path, int status, String code) throws Exception {
        mvc.perform(get(path))
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.code").value(code));
    }
}
