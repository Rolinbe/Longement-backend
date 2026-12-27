package mg.association.logement.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import mg.association.logement.dto.CampagneRequest;
import mg.association.logement.dto.CampagneResponse;
import mg.association.logement.enums.StatutCampagne;
import mg.association.logement.service.CampagneService;

@RestController
@RequestMapping("/api/campagnes")
public class CampagneController {
    private final CampagneService service;
    public CampagneController(CampagneService service) { this.service = service; }

    @GetMapping public List<CampagneResponse> lister() { return service.lister(); }
    @GetMapping("/{id}") public CampagneResponse obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampagneResponse creer(@Valid @RequestBody CampagneRequest request) { return service.creer(request); }

    @PutMapping("/{id}")
    public CampagneResponse modifier(@PathVariable Long id, @Valid @RequestBody CampagneRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/statut")
    public CampagneResponse changerStatut(@PathVariable Long id, @RequestParam StatutCampagne statut) {
        return service.changerStatut(id, statut);
    }
}
