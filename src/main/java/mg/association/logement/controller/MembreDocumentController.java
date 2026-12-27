package mg.association.logement.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import mg.association.logement.service.MembreDocumentService;

@RestController
@RequestMapping("/api/membres/{id}/documents")
public class MembreDocumentController {
    private final MembreDocumentService service;

    public MembreDocumentController(MembreDocumentService service) {
        this.service = service;
    }

    @PostMapping(value = "/signature", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> envoyerSignature(@PathVariable Long id, @RequestParam("fichier") MultipartFile fichier) {
        service.enregistrerSignature(id, fichier);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @GetMapping("/signature")
    public ResponseEntity<Resource> lireSignature(@PathVariable Long id) throws IOException {
        return reponse(service.signature(id));
    }

    private ResponseEntity<Resource> reponse(Path path) throws IOException {
        String type = Files.probeContentType(path);
        MediaType media = type == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(type);
        return ResponseEntity.ok()
            .contentType(media)
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.PRAGMA, "no-cache")
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + path.getFileName() + "\"")
            .body(new FileSystemResource(path));
    }
}
