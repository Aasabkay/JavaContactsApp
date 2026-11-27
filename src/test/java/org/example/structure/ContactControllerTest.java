package org.example.structure;

import org.example.api.ApiExceptionHandler;
import org.example.api.ContactController;
import org.example.api.FileController;
import org.example.io.UnsupportedVersionException;
import org.example.model.Contact;
import org.example.model.CorporateContact;
import org.example.service.ContactService;
import org.example.service.DuplicateException;
import org.example.service.ImportResult;
import org.example.service.NotFoundException;
import org.example.service.ReadOnlyException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ContactControllerTest {

    private static final Contact IVAN =
            new Contact("Иванов Иван", "+7 900 111-22-33", "ivanov@mail.ru", "ООО Ромашка");
    private static final Contact PETROV =
            new CorporateContact("Петров Пётр", "+7 900 444-55-66", "petrov@corp.ru",
                    "ООО Ромашка", "Директор", "1042");

    private final ContactService service = mock(ContactService.class);

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new ContactController(service), new FileController(service))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    void list_returns_contacts_as_dto() throws Exception {
        when(service.findAll(null, null, null)).thenReturn(new Contact[]{IVAN, PETROV});

        mvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("regular"))
                .andExpect(jsonPath("$[1].type").value("corporate"))
                .andExpect(jsonPath("$[1].position").value("Директор"));
    }

    @Test
    void list_passes_filters_to_service() throws Exception {
        when(service.findAll("corporate", "ООО Ромашка", "пет")).thenReturn(new Contact[]{PETROV});

        mvc.perform(get("/api/contacts")
                        .param("type", "corporate")
                        .param("organization", "ООО Ромашка")
                        .param("name", "пет"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(service).findAll("corporate", "ООО Ромашка", "пет");
    }

    @Test
    void get_returns_contact_by_name() throws Exception {
        when(service.get("Иванов Иван")).thenReturn(IVAN);

        mvc.perform(get("/api/contacts/{name}", "Иванов Иван"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Иванов Иван"))
                .andExpect(jsonPath("$.email").value("ivanov@mail.ru"));
    }

    @Test
    void get_unknown_contact_returns_404() throws Exception {
        when(service.get("Никто")).thenThrow(new NotFoundException("Никто"));

        mvc.perform(get("/api/contacts/{name}", "Никто"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void post_returns_201_with_location() throws Exception {
        when(service.create(any(Contact.class))).thenAnswer(call -> call.getArgument(0));

        mvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"regular","name":"Иванов Иван","phone":"1",
                                 "email":"i@b.c","organization":"X"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        allOf(startsWith("/api/contacts/"), containsString("%20"))))
                .andExpect(jsonPath("$.name").value("Иванов Иван"));
    }

    @Test
    void post_duplicate_returns_409() throws Exception {
        when(service.create(any(Contact.class))).thenThrow(new DuplicateException("Иванов Иван"));

        mvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"regular\",\"name\":\"Иванов Иван\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE"));
    }

    @Test
    void put_with_other_name_in_body_returns_400() throws Exception {
        mvc.perform(put("/api/contacts/{name}", "Петров Пётр")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"corporate\",\"name\":\"Сидоров\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(service);
    }

    @Test
    void put_on_read_only_contact_returns_422() throws Exception {
        when(service.update(eq("Скорая помощь"), any(Contact.class)))
                .thenThrow(new ReadOnlyException("Скорая помощь"));

        mvc.perform(put("/api/contacts/{name}", "Скорая помощь")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"emergency\",\"name\":\"Скорая помощь\",\"phone\":\"103\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("READ_ONLY"));
    }

    @Test
    void delete_returns_204() throws Exception {
        mvc.perform(delete("/api/contacts/{name}", "Иванов Иван"))
                .andExpect(status().isNoContent());

        verify(service).delete("Иванов Иван");
    }

    @Test
    void count_returns_prefix_and_number() throws Exception {
        when(service.count("ан")).thenReturn(2);

        mvc.perform(get("/api/contacts/count").param("prefix", "ан"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prefix").value("ан"))
                .andExpect(jsonPath("$.count").value(2));
    }

    @Test
    void export_json_returns_attachment() throws Exception {
        when(service.export("json")).thenReturn("[]".getBytes(StandardCharsets.UTF_8));

        mvc.perform(post("/api/export").param("format", "json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("contacts.json")))
                .andExpect(content().string("[]"));
    }

    @Test
    void import_returns_loaded_and_file_version() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "old.json", "application/json",
                "{}".getBytes(StandardCharsets.UTF_8));
        when(service.importData(eq("old.json"), any(byte[].class))).thenReturn(new ImportResult(3, 1));

        mvc.perform(multipart("/api/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loaded").value(3))
                .andExpect(jsonPath("$.fileVersion").value(1));
    }

    @Test
    void import_of_too_new_file_returns_422() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "future.json", "application/json",
                "{}".getBytes(StandardCharsets.UTF_8));
        when(service.importData(eq("future.json"), any(byte[].class)))
                .thenThrow(new UnsupportedVersionException(99));

        mvc.perform(multipart("/api/import").file(file))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VERSION_TOO_NEW"));
    }
}