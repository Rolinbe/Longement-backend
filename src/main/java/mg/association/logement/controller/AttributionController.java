package mg.association.logement.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import mg.association.logement.dto.AttributionRequest;
import mg.association.logement.dto.AnnulationAttributionRequest;
import mg.association.logement.dto.AttributionResponse;
import mg.association.logement.service.AttributionService;

@RestController
@RequestMapping("/api/attributions")
public class AttributionController {
    private final AttributionService service;
    public AttributionController(AttributionService service) { this.service = service; }
    @GetMapping public List<AttributionResponse> lister() { return service.lister(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AttributionResponse creer(@Valid @RequestBody AttributionRequest request) { return service.creer(request); }
    @PutMapping("/{id}") public AttributionResponse modifier(@PathVariable Long id, @Valid @RequestBody AttributionRequest request) { return service.modifier(id, request); }
    @PatchMapping("/{id}/annuler") public AttributionResponse annuler(@PathVariable Long id, @Valid @RequestBody AnnulationAttributionRequest request) { return service.annuler(id, request.membreDejaHeberge()); }
    @PatchMapping("/{id}/reactiver") public AttributionResponse reactiver(@PathVariable Long id) { return service.reactiver(id); }
    @PatchMapping("/{id}/terminer") public AttributionResponse terminer(@PathVariable Long id) { return service.terminer(id); }
}
