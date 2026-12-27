package mg.association.logement.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import mg.association.logement.dto.PropositionResponse;
import mg.association.logement.service.PropositionService;

@RestController
@RequestMapping("/api/propositions")
public class PropositionController {
    private final PropositionService service;
    public PropositionController(PropositionService service) { this.service = service; }

    @GetMapping("/attente")
    public List<PropositionResponse> listerEnAttente() { return service.listerEnAttente(); }

    @PostMapping("/generer")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PropositionResponse> generer() { return service.generer(); }

    @PostMapping("/{id}/accepter")
    public PropositionResponse accepter(@PathVariable Long id) { return service.accepter(id); }

    @PostMapping("/{id}/refuser")
    public PropositionResponse refuser(@PathVariable Long id, @RequestBody(required = false) DecisionPropositionRequest request) {
        return service.refuser(id, request == null ? null : request.motif());
    }

    public record DecisionPropositionRequest(String motif) {}
}
