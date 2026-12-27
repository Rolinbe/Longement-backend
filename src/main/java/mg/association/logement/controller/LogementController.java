package mg.association.logement.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import mg.association.logement.dto.LogementRequest;
import mg.association.logement.dto.LogementResponse;
import mg.association.logement.dto.LogementCodeResponse;
import mg.association.logement.enums.StatutLogement;
import mg.association.logement.service.LogementService;

@RestController
@RequestMapping("/api/logements")
public class LogementController {
    private final LogementService service;
    public LogementController(LogementService service) { this.service = service; }

    @GetMapping public List<LogementResponse> lister() { return service.lister(); }

    @GetMapping("/codes")
    public List<LogementCodeResponse> codes(@RequestParam String type) { return service.codesParType(type); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LogementResponse creer(@Valid @RequestBody LogementRequest request) { return service.creer(request); }

    @PutMapping("/{id}")
    public LogementResponse modifier(@PathVariable Long id, @Valid @RequestBody LogementRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/statut")
    public LogementResponse changerStatut(@PathVariable Long id, @RequestParam StatutLogement statut) {
        return service.changerStatut(id, statut);
    }
}
