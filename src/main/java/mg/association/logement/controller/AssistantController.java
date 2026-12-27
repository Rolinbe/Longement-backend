package mg.association.logement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.RapportActiviteResponse;
import mg.association.logement.dto.AssistantQuestionRequest;
import mg.association.logement.service.RapportActiviteService;
import mg.association.logement.service.AgentDiagnosticService;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {
    private final RapportActiviteService service;
    private final AgentDiagnosticService diagnostic;

    public AssistantController(RapportActiviteService service, AgentDiagnosticService diagnostic) {
        this.service = service;
        this.diagnostic = diagnostic;
    }

    @PostMapping("/question")
    public Map<String,Object> question(Authentication auth, @RequestBody AssistantQuestionRequest request) {
        if (auth == null || !auth.isAuthenticated()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion requise.");
        return diagnostic.repondre(request.question());
    }

    @GetMapping("/diagnostic")
    public Map<String,Object> diagnostic(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion requise.");
        return diagnostic.analyser();
    }

    @GetMapping("/rapport")
    public RapportActiviteResponse rapport(Authentication auth,
            @RequestParam(defaultValue = "14") int jours) {
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion requise.");
        }

        String identifiant = auth.getPrincipal() instanceof OidcUser user
                ? user.getEmail()
                : auth.getName();

        if (identifiant == null || identifiant.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Identifiant du responsable indisponible.");
        }

        return service.generer(identifiant, jours);
    }
}
