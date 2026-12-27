package mg.association.logement.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import mg.association.logement.dto.MembreRequest;
import mg.association.logement.dto.MembreResponse;
import mg.association.logement.service.MembreService;

@RestController
@RequestMapping("/api/membres")
public class MembreController {
    private final MembreService service;

    public MembreController(MembreService service) {
        this.service = service;
    }

    @GetMapping
    public List<MembreResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public MembreResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembreResponse creer(@Valid @RequestBody MembreRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    public MembreResponse modifier(@PathVariable Long id, @Valid @RequestBody MembreRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/archiver")
    public MembreResponse archiver(@PathVariable Long id) {
        return service.archiver(id);
    }

    @PatchMapping("/{id}/desarchiver")
    public MembreResponse desarchiver(@PathVariable Long id) {
        return service.desarchiver(id);
    }
}
