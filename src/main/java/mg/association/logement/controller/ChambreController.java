package mg.association.logement.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import mg.association.logement.dto.ChambreRequest;
import mg.association.logement.dto.ChambreResponse;
import mg.association.logement.service.ChambreService;

@RestController
@RequestMapping("/api/chambres")
public class ChambreController {
    private final ChambreService service;
    public ChambreController(ChambreService service) { this.service = service; }

    @GetMapping public List<ChambreResponse> lister(@RequestParam(required = false) Long logementId) {
        return service.lister(logementId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChambreResponse creer(@Valid @RequestBody ChambreRequest request) { return service.creer(request); }

    @PutMapping("/{id}")
    public ChambreResponse modifier(@PathVariable Long id, @Valid @RequestBody ChambreRequest request) {
        return service.modifier(id, request);
    }
}
