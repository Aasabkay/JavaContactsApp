package org.example.api;
import org.example.service.ContactService;
import org.example.service.ImportResult;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

@RestController
@RequestMapping("/api")
public class FileController {

    private final ContactService service;

    public FileController(ContactService service) {
        this.service = service;
    }

    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam("format") String format) throws IOException {
        byte[] content = service.export(format);

        String extension = format.trim().toLowerCase(Locale.ROOT);
        MediaType type = "json".equals(extension)
                ? MediaType.APPLICATION_JSON
                : MediaType.APPLICATION_OCTET_STREAM;
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("contacts." + extension)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(type)
                .body(content);
    }

    @PostMapping("/import")
    public ImportResult importFile(@RequestParam("file") MultipartFile file) throws IOException {
        return service.importData(file.getOriginalFilename(), file.getBytes());
    }
}