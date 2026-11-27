package org.example.api;

import org.example.model.Contact;
import org.example.service.ContactService;
import org.example.service.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    public record CountResponse(String prefix, int count) {
    }

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @GetMapping
    public ContactDto[] list(@RequestParam(name = "type", required = false) String type,
                                 @RequestParam(name = "organization", required = false) String organization,
                                 @RequestParam(name = "name", required = false) String name) {
        return toDtos(service.findAll(type, organization, name));
    }

    @GetMapping("/search")
    public ContactDto[] search(@RequestParam(name = "prefix", defaultValue = "") String prefix) {
        return toDtos(service.search(prefix));
    }

    @GetMapping("/count")
    public CountResponse count(@RequestParam(name = "prefix", defaultValue = "") String prefix) {
        return new CountResponse(prefix, service.count(prefix));
    }

    @GetMapping("/{name}")
    public ContactDto get(@PathVariable("name") String name) {
        return ContactMapper.toDto(service.get(name));
    }

    @PostMapping
    public ResponseEntity<ContactDto> create(@RequestBody ContactDto dto) {
        Contact created = service.create(ContactMapper.toContact(dto));
        URI location = URI.create("/api/contacts/"
                + UriUtils.encodePathSegment(created.getName(), StandardCharsets.UTF_8));
        return ResponseEntity.created(location).body(ContactMapper.toDto(created));
    }

    @PutMapping("/{name}")
    public ContactDto update(@PathVariable("name") String name, @RequestBody ContactDto dto) {
        if (dto.name() == null || !dto.name().trim().equalsIgnoreCase(name.trim())) {
            throw new ValidationException("Имя в теле запроса должно совпадать с именем в адресе.");
        }
        return ContactMapper.toDto(service.update(name, ContactMapper.toContact(dto)));
    }

    @DeleteMapping("/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("name") String name) {
        service.delete(name);
    }

    private static ContactDto[] toDtos(Contact[] contacts) {
        ContactDto[] result = new ContactDto[contacts.length];
        for (int i = 0; i < contacts.length; i++) {
            result[i] = ContactMapper.toDto(contacts[i]);
        }
        return result;
    }
}